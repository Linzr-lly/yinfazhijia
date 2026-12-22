package com.xhzb.nursing.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xhzb.common.constant.CacheConstants;
import com.xhzb.nursing.domain.AlertData;
import com.xhzb.nursing.domain.AlertRule;
import com.xhzb.nursing.domain.DeviceData;
import com.xhzb.nursing.mapper.AlertRuleMapper;
import com.xhzb.nursing.service.IAlertDataService;
import com.xhzb.nursing.service.IAlertRuleService;
import com.xhzb.system.mapper.SysUserRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 报警规则名Service业务层处理
 *
 * @author ruoyi
 * @date 2026-11-17
 */
@Slf4j
@Service
public class AlertRuleServiceImpl extends ServiceImpl<AlertRuleMapper, AlertRule> implements IAlertRuleService {
    @Autowired
    private AlertRuleMapper alertRuleMapper;

    /**
     * 查询报警规则名
     *
     * @param id 报警规则名主键
     * @return 报警规则名
     */
    @Override
    public AlertRule selectAlertRuleById(Long id) {
        return getById(id);
    }

    /**
     * 查询报警规则名列表
     *
     * @param alertRule 报警规则名
     * @return 报警规则名
     */
    @Override
    public List<AlertRule> selectAlertRuleList(AlertRule alertRule) {
        return alertRuleMapper.selectAlertRuleList(alertRule);
    }

    /**
     * 新增报警规则名
     *
     * @param alertRule 报警规则名
     * @return 结果
     */
    @Override
    public int insertAlertRule(AlertRule alertRule) {
        return save(alertRule) ? 1 : 0;
    }

    /**
     * 修改报警规则名
     *
     * @param alertRule 报警规则名
     * @return 结果
     */
    @Override
    public int updateAlertRule(AlertRule alertRule) {
        return updateById(alertRule) ? 1 : 0;
    }

    /**
     * 批量删除报警规则名
     *
     * @param ids 需要删除的报警规则名主键
     * @return 结果
     */
    @Override
    public int deleteAlertRuleByIds(Long[] ids) {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }


    /**
     * 删除报警规则名信息
     *
     * @param id 报警规则名主键
     * @return 结果
     */
    @Override
    public int deleteAlertRuleById(Long id) {
        return removeById(id) ? 1 : 0;
    }

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void alertFilter() {
        //1.查询所有规则
        List<AlertRule> alertRuleList = this.list();
        if (CollUtil.isEmpty(alertRuleList)){
            return;
        }
        //2.查询所有设备上的数据
        List<Object> values = stringRedisTemplate.opsForHash().values(CacheConstants.IOT_DEVICE_LAST_DATA);
        if (CollUtil.isEmpty(values)) {
            return;
        }
            //3.数据格式的标准化处理
        List<DeviceData> bigDeviceDataList = new ArrayList<>();
        values.forEach(value-> {
            List<DeviceData> deviceDataList = JSONUtil.toList((String)value,DeviceData.class);
        });
        // 遍历所有设备上报的数据
        for (DeviceData deviceData : bigDeviceDataList) {
            alertDataFilter(deviceData);
        }

    }

    private void alertDataFilter(DeviceData deviceData) {
        // 1、判断数据是否超过1分钟
         LocalDateTime alarmTime = deviceData.getAlarmTime();
         LocalDateTime now = LocalDateTime.now();
         long between = LocalDateTimeUtil.between(alarmTime, now, ChronoUnit.SECONDS);
         if (between > 60) { // 超过1分钟
             return;
         }

        // 2、查询此数据对应物模型的所有规则
        LambdaQueryWrapper<AlertRule> queryWrapper = new LambdaQueryWrapper<>();
        //   2.1查询针对所有设备的
        queryWrapper.eq(AlertRule::getProductKey, deviceData.getProductKey());
        queryWrapper.eq(AlertRule::getFunctionId, deviceData.getFunctionId());
        queryWrapper.eq(AlertRule::getIotId, "-1");
        List<AlertRule> alertRuleList1 = this.list(queryWrapper);
        //   2.2查询针对指定设备的
        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AlertRule::getProductKey, deviceData.getProductKey());
        queryWrapper.eq(AlertRule::getFunctionId, deviceData.getFunctionId());
        queryWrapper.eq(AlertRule::getIotId, deviceData.getIotId());
        List<AlertRule> alertRuleList2 = this.list(queryWrapper);
        // 2.3 两种规则合并
        List<AlertRule> alertRuleList = CollUtil.addAllIfNotContains(alertRuleList1, alertRuleList2);
        if (CollUtil.isEmpty(alertRuleList)) {
            return;
        }

        // 对每条上报的数据根据当前规则判断
        for (AlertRule alertRule : alertRuleList) {
            deviceDataAlarmHandler(alertRule, deviceData);
        }
    }

    private void deviceDataAlarmHandler(AlertRule alertRule, DeviceData deviceData) {
        System.out.println("开始四层判断................第一层：判断时间范围");
        // 获取规则的生效时段  00:00:00~23:59:59
        String alertEffectivePeriod = alertRule.getAlertEffectivePeriod();
        String startTimeStr = alertEffectivePeriod.split("~")[0];
        String endTimeStr = alertEffectivePeriod.split("~")[1];

        LocalTime startTime = LocalTime.parse(startTimeStr);
        LocalTime endTime = LocalTime.parse(endTimeStr);
        // 当前时间小于开始 ||  当前时间大于结束
        LocalTime now = LocalTime.now();
        if (now.isBefore(startTime) || now.isAfter(endTime)) {
            return;
        }
        System.out.println("第一层校验结束，，开始第二层：判断是否达到阈值");

        //获取IOTID
        String iotId = deviceData.getIotId();
        //统计次数的key
        String aggCountKey = CacheConstants.ALERT_TRIGGER_COUNT_PREFIX + iotId + ":" + deviceData.getFunctionId() + ":" + alertRule.getId();
        //数据对比，上报的数据与规则中的阈值进行对比
        //两个参数x,y(参数有顺序要求，左边是上报的数据，后边是规则的数据)  x==y 返回0  x>y 返回大于0  x<y 返回小于0的数值
        int compare;
        try {
            compare = new BigDecimal(deviceData.getDataValue()).compareTo(alertRule.getValue());
        } catch (NumberFormatException e) {
            log.warn("设备上报数据无法解析为数值，跳过本次告警判断：iotId={}, value={}", iotId, deviceData.getDataValue());
            return;
        }
        if ((alertRule.getOperator().equals(">=") && compare >= 0) || (alertRule.getOperator().equals("<") && compare < 0)) {
            log.info("当前上报的数据符合规则异常");
        } else {
            //正常的数据
            stringRedisTemplate.delete(aggCountKey);
            return;
        }
        System.out.println("第二层校验结束，，开始第三层：判断是否有沉默周期");
        // 1、查询是否有沉默周期
        String alarmSilentKey = CacheConstants.ALERT_SILENT_PREFIX + ":" + deviceData.getIotId() + ":" + alertRule.getId() + ":" + deviceData.getFunctionId();
        if (stringRedisTemplate.hasKey(alarmSilentKey)) {
            // 有沉默周期，不需要后续的判断
            return;
        }

        System.out.println("第三层校验结束，，开始第四层：判断是否达到报警次数");
        // 1、从Redis中查询报警的次数
        String alarmCountKey = CacheConstants.ALERT_TRIGGER_COUNT_PREFIX +":"+ deviceData.getIotId() +":"+ alertRule.getId() +":"+ deviceData.getFunctionId();
        // 2、报警次数+1
        Long count = stringRedisTemplate.opsForValue().increment(alarmCountKey);

        // 3、判断报警次数是否达到持续周期
        if (count < alertRule.getDuration()) {
            return;
        }
        System.out.println("第四层校验结束...校验全部通过..");
        // 删除Redis中的报警数
        stringRedisTemplate.delete(alarmCountKey);
        // 添加沉默周期
        stringRedisTemplate.opsForValue().set(alarmSilentKey,"",alertRule.getAlertSilentPeriod(), TimeUnit.MINUTES);

        // 保存报警数据
        System.out.println("保存报警数据");
        insertAlertData(alertRule,deviceData);

    }
    @Autowired
    private IAlertDataService alertDataService;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Value("${alert.deviceMaintainerRole}")
    private String deviceMaintainerRole;

    @Value("${alert.managerRole}")
    private String managerRole;

    /**
     * 保存报警数据
     * @param alertRule
     * @param deviceData
     */
    private void insertAlertData(AlertRule alertRule, DeviceData deviceData) {

        List<Long> userIds = new ArrayList<>();

        //获取老人异常对应的负责人id
        if(alertRule.getAlertDataType().equals(0)){
            // 老人异常数据
            if(deviceData.getLocationType().equals(0)){
                // 通过老人找到护理员
                String elderId = deviceData.getAccessLocation();
                userIds = alertRuleMapper.selectNursingIdByElderId(elderId);

            }else if(deviceData.getLocationType().equals(1) && deviceData.getPhysicalLocationType().equals(2)){
                //通过床位找到老人，然后找到护理员
                userIds = alertRuleMapper.selectNursingIdByBedId(deviceData.getAccessLocation());
            }
        }else {
            //其他情况，设备异常，找到行政人员
            userIds = userRoleMapper.selectUserIdByRoleName(deviceMaintainerRole);

        }
        // 查询超级管理员
        List<Long> managerIds = userRoleMapper.selectUserIdByRoleName(managerRole);
        //合并多份id
        Collection<Long> allUserIds = CollUtil.addAll(userIds, managerIds);

        //属性拷贝
        AlertData alertData = BeanUtil.toBean(deviceData, AlertData.class);
        alertData.setId(null);
        alertData.setCreateTime(null);
        alertData.setAlertRuleId(alertRule.getId());
        alertData.setStatus(0);
        alertData.setType(alertRule.getAlertDataType());
        String alertReason = CharSequenceUtil.format("{}{}{},持续{}个周期就报警", alertRule.getFunctionName(), alertRule.getOperator(), alertRule.getValue(), alertRule.getDuration());
        alertData.setAlertReason(alertReason);

        List<AlertData> list = allUserIds.stream().map(userId -> {
            //属性拷贝
            AlertData dbAlertData = BeanUtil.toBean(alertData, AlertData.class);
            dbAlertData.setUserId(userId);
            return dbAlertData;

        }).toList();
        alertDataService.saveBatch(list);

    }
}
