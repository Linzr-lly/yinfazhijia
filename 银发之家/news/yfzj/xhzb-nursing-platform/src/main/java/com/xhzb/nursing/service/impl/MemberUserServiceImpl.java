package com.xhzb.nursing.service.impl;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huaweicloud.sdk.iotda.v5.IoTDAClient;
import com.huaweicloud.sdk.iotda.v5.model.DeviceShadowData;
import com.huaweicloud.sdk.iotda.v5.model.ShowDeviceShadowRequest;
import com.huaweicloud.sdk.iotda.v5.model.ShowDeviceShadowResponse;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.nursing.domain.Elder;
import com.xhzb.nursing.domain.FamilyMemberElder;
import com.xhzb.nursing.domain.dto.BindFamilyMemberDto;
import com.xhzb.nursing.domain.vo.DeviceDataPointVo;
import com.xhzb.nursing.domain.vo.FamilyElderDetailVo;
import com.xhzb.nursing.domain.vo.FamilyElderVo;
import com.xhzb.nursing.domain.vo.HealthDataVo;
import com.xhzb.nursing.mapper.ElderMapper;
import com.xhzb.nursing.mapper.MemberUserMapper;
import com.xhzb.nursing.service.IMemberUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 小程序家属端Service业务层处理
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Service
public class MemberUserServiceImpl implements IMemberUserService
{
    /** 设备影子中的上报时间字段 */
    private static final String EVENT_TIME = "event_time";

    /** 健康数据上报时间格式 */
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /** 华为云设备上报时间格式 */
    private static final DateTimeFormatter COMPACT_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

    @Autowired
    private MemberUserMapper memberUserMapper;

    @Autowired
    private ElderMapper elderMapper;

    @Autowired
    private IoTDAClient iotDAClient;

    /**
     * 绑定家人：根据姓名和身份证号匹配老人，再写入家属老人关联表
     *
     * @param memberId 当前家属id
     * @param dto      绑定参数
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bindFamilyMember(Long memberId, BindFamilyMemberDto dto)
    {
        if (memberId == null)
        {
            throw new ServiceException("登录已失效，请重新登录");
        }

        // 1. 根据姓名和身份证号查询老人
        Elder elder = elderMapper.selectOne(new LambdaQueryWrapper<Elder>()
                .eq(Elder::getName, dto.getName().trim())
                .eq(Elder::getIdCardNo, dto.getIdCard().trim()));
        if (elder == null)
        {
            throw new ServiceException("未找到该老人，请核对姓名和身份证号");
        }

        // 2. 判断是否已经绑定，避免重复绑定
        Long count = memberUserMapper.selectCount(new LambdaQueryWrapper<FamilyMemberElder>()
                .eq(FamilyMemberElder::getFamilyMemberId, memberId)
                .eq(FamilyMemberElder::getElderId, elder.getId()));
        if (count != null && count > 0)
        {
            throw new ServiceException("该老人已绑定，请勿重复绑定");
        }

        // 3. 写入家属老人关联表，remark 保存称呼
        FamilyMemberElder relation = new FamilyMemberElder();
        relation.setFamilyMemberId(memberId);
        relation.setElderId(elder.getId());
        relation.setRemark(dto.getRemark());
        relation.setCreateTime(DateUtils.getNowDate());
        return memberUserMapper.insert(relation) > 0;
    }

    /**
     * 查询当前家属绑定的家人列表
     *
     * @param memberId 家属id
     * @return 家人列表
     */
    @Override
    public List<FamilyElderVo> selectMyElderList(Long memberId)
    {
        return memberUserMapper.selectMyElderList(memberId);
    }

    /**
     * 分页查询当前家属绑定的家人详情
     *
     * @param memberId 家属id
     * @return 家人详情列表
     */
    @Override
    public List<FamilyElderDetailVo> selectFamilyElderPage(Long memberId)
    {
        return memberUserMapper.selectFamilyElderPage(memberId);
    }

    /**
     * 查询设备的实时健康数据：读取华为云设备影子中最近一次上报的属性
     *
     * @param iotId 设备id
     * @return 健康数据
     */
    @Override
    public List<HealthDataVo> queryServiceProperties(String iotId)
    {
        if (StringUtils.isEmpty(iotId))
        {
            throw new ServiceException("设备id不能为空");
        }

        List<HealthDataVo> result = new ArrayList<>();
        try
        {
            ShowDeviceShadowResponse response = iotDAClient.showDeviceShadow(
                    new ShowDeviceShadowRequest().withDeviceId(iotId));
            List<DeviceShadowData> shadowList = response.getShadow();
            if (shadowList == null)
            {
                return result;
            }

            // 遍历设备影子中的服务，把上报属性转换为健康数据
            for (DeviceShadowData shadow : shadowList)
            {
                if (shadow.getReported() == null || !(shadow.getReported().getProperties() instanceof Map))
                {
                    continue;
                }
                Map<?, ?> properties = (Map<?, ?>) shadow.getReported().getProperties();
                String eventTime = this.parseEventTime(properties.get(EVENT_TIME));
                for (Map.Entry<?, ?> entry : properties.entrySet())
                {
                    String functionId = String.valueOf(entry.getKey());
                    // 上报时间字段本身不作为健康指标返回
                    if (EVENT_TIME.equals(functionId) || entry.getValue() == null)
                    {
                        continue;
                    }
                    HealthDataVo vo = new HealthDataVo();
                    vo.setFunctionId(functionId);
                    vo.setEventTime(eventTime);
                    vo.setValue(entry.getValue());
                    result.add(vo);
                }
            }
        }
        catch (Exception e)
        {
            throw new ServiceException("查询设备健康数据失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 按天统计查询指标数据，缺少数据的时间点补 0
     *
     * @param iotId      设备id
     * @param functionId 功能标识符
     * @param date       日期
     * @return 24 小时统计数据
     */
    @Override
    public List<DeviceDataPointVo> queryDeviceDataListByDay(String iotId, String functionId, String date)
    {
        this.checkQueryParams(iotId, functionId);
        LocalDate queryDate = this.parseQueryDate(date);
        String startTime = queryDate + " 00:00:00";
        String endTime = queryDate.plusDays(1) + " 00:00:00";

        List<DeviceDataPointVo> dataList = memberUserMapper.selectDeviceDataListByDay(iotId, functionId, startTime, endTime);
        Map<String, Double> dataMap = this.toDataMap(dataList);

        // 按 00:00 ~ 23:00 组装完整数据，没有数据的时间点补 0
        List<DeviceDataPointVo> result = new ArrayList<>(24);
        for (int hour = 0; hour < 24; hour++)
        {
            String dateTime = String.format("%02d:00", hour);
            result.add(this.buildDataPoint(dateTime, dataMap.get(dateTime)));
        }
        return result;
    }

    /**
     * 按周统计查询指标数据（周一至周日），缺少数据的日期补 0
     *
     * @param iotId      设备id
     * @param functionId 功能标识符
     * @param date       日期
     * @return 7 天统计数据
     */
    @Override
    public List<DeviceDataPointVo> queryDeviceDataListByWeek(String iotId, String functionId, String date)
    {
        this.checkQueryParams(iotId, functionId);
        LocalDate queryDate = this.parseQueryDate(date);
        LocalDate monday = queryDate.with(DayOfWeek.MONDAY);
        String startTime = monday + " 00:00:00";
        String endTime = monday.plusDays(7) + " 00:00:00";

        List<DeviceDataPointVo> dataList = memberUserMapper.selectDeviceDataListByWeek(iotId, functionId, startTime, endTime);
        Map<String, Double> dataMap = this.toDataMap(dataList);

        // 按周一至周日组装完整数据，没有数据的日期补 0
        List<DeviceDataPointVo> result = new ArrayList<>(7);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM.dd");
        for (int day = 0; day < 7; day++)
        {
            String dateTime = monday.plusDays(day).format(formatter);
            result.add(this.buildDataPoint(dateTime, dataMap.get(dateTime)));
        }
        return result;
    }

    /**
     * 校验统计查询参数
     *
     * @param iotId      设备id
     * @param functionId 功能标识符
     */
    private void checkQueryParams(String iotId, String functionId)
    {
        if (StringUtils.isEmpty(iotId))
        {
            throw new ServiceException("设备id不能为空");
        }
        if (StringUtils.isEmpty(functionId))
        {
            throw new ServiceException("指标标识不能为空");
        }
    }

    /**
     * 解析统计查询日期，为空时默认今天
     *
     * @param date 日期字符串
     * @return 查询日期
     */
    private LocalDate parseQueryDate(String date)
    {
        if (StringUtils.isEmpty(date))
        {
            return LocalDate.now();
        }
        try
        {
            return LocalDate.parse(date);
        }
        catch (Exception e)
        {
            throw new ServiceException("日期格式不正确，应为 yyyy-MM-dd");
        }
    }

    /**
     * 把统计结果转换为 时间点 -> 数据值 的 Map
     *
     * @param dataList 统计结果
     * @return 数据 Map
     */
    private Map<String, Double> toDataMap(List<DeviceDataPointVo> dataList)
    {
        Map<String, Double> dataMap = new LinkedHashMap<>();
        if (dataList != null)
        {
            for (DeviceDataPointVo data : dataList)
            {
                dataMap.put(data.getDateTime(), data.getDataValue());
            }
        }
        return dataMap;
    }

    /**
     * 构建统计数据，数据值为空时补 0
     *
     * @param dateTime 时间点
     * @param value    数据值
     * @return 统计数据
     */
    private DeviceDataPointVo buildDataPoint(String dateTime, Double value)
    {
        DeviceDataPointVo vo = new DeviceDataPointVo();
        vo.setDateTime(dateTime);
        vo.setDataValue(value == null ? 0.0 : value);
        return vo;
    }

    /**
     * 解析设备上报时间，统一返回 yyyy-MM-dd'T'HH:mm:ss 格式
     *
     * @param eventTime 设备上报的原始时间
     * @return 格式化后的时间
     */
    private String parseEventTime(Object eventTime)
    {
        if (eventTime == null)
        {
            return null;
        }

        // 数字类型按时间戳处理（兼容秒和毫秒）
        if (eventTime instanceof Number)
        {
            long timestamp = ((Number) eventTime).longValue();
            if (timestamp < 100000000000L)
            {
                timestamp = timestamp * 1000;
            }
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault()).format(DATE_TIME_FORMATTER);
        }

        String time = String.valueOf(eventTime);
        try
        {
            // 华为云紧凑格式：yyyyMMdd'T'HHmmss'Z'
            if (time.matches("\\d{8}T\\d{6}Z"))
            {
                return LocalDateTime.parse(time, COMPACT_DATE_TIME_FORMATTER).format(DATE_TIME_FORMATTER);
            }
            // ISO 格式：yyyy-MM-dd'T'HH:mm:ss（可能带 Z 或毫秒）
            String normalized = time.replace("Z", "").replace(" ", "T");
            if (normalized.contains("."))
            {
                normalized = normalized.substring(0, normalized.indexOf('.'));
            }
            return LocalDateTime.parse(normalized).format(DATE_TIME_FORMATTER);
        }
        catch (Exception e)
        {
            // 无法识别的时间格式直接返回原值
            return time;
        }
    }
}
