package com.xhzb.nursing.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xhzb.common.constant.CacheConstants;
import com.xhzb.nursing.domain.Device;
import com.xhzb.nursing.domain.DeviceData;
import com.xhzb.nursing.mapper.DeviceDataMapper;
import com.xhzb.nursing.mapper.DeviceMapper;
import com.xhzb.nursing.service.IDeviceDataService;
import com.xhzb.nursing.util.DateTimeZoneConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 设备数据Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-11-16
 */
@Service
public class DeviceDataServiceImpl extends ServiceImpl<DeviceDataMapper, DeviceData> implements IDeviceDataService
{
    @Autowired
    private DeviceDataMapper deviceDataMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate ;

    /**
     * 查询设备数据
     * 
     * @param id 设备数据主键
     * @return 设备数据
     */
    @Override
    public DeviceData selectDeviceDataById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询设备数据列表
     * 
     * @param deviceData 设备数据
     * @return 设备数据
     */
    @Override
    public List<DeviceData> selectDeviceDataList(DeviceData deviceData)
    {
        return deviceDataMapper.selectDeviceDataList(deviceData);
    }

    /**
     * 新增设备数据
     * 
     * @param deviceData 设备数据
     * @return 结果
     */
    @Override
    public int insertDeviceData(DeviceData deviceData)
    {
        return save(deviceData)? 1 : 0;
    }

    /**
     * 修改设备数据
     * 
     * @param deviceData 设备数据
     * @return 结果
     */
    @Override
    public int updateDeviceData(DeviceData deviceData)
    {
        return updateById(deviceData)? 1 : 0;
    }

    /**
     * 批量删除设备数据
     * 
     * @param ids 需要删除的设备数据主键
     * @return 结果
     */
    @Override
    public int deleteDeviceDataByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))? 1 : 0;
    }

    /**
     * 删除设备数据信息
     * 
     * @param id 设备数据主键
     * @return 结果
     */
    @Override
    public int deleteDeviceDataById(Long id)
    {
        return removeById(id)? 1 : 0;
    }
    @Autowired
    private DeviceMapper deviceMapper;

    /**
     * 批量保存设备数据
     * @param contentStr
     */
    @Override
    public void batchSaveDataFromContentStr(String contentStr){
        // 从contentStr中解析出设备id 去查询设备
        JSONObject jsonObject = JSONUtil.parseObj(contentStr);
        String deviceId = jsonObject.getByPath("notify_data.header.device_id", String.class);
        LambdaQueryWrapper<Device> queryWrapper = new LambdaQueryWrapper<Device>()
                .eq(Device::getIotId, deviceId);
        Device device = deviceMapper.selectOne(queryWrapper);
        if (device == null) {
            throw new RuntimeException("设备不存在");
        }

        // 解析数据的上报时间
        String eventTimeStr = jsonObject.get("event_time", String.class);
        // 转成日期----北京时间
        LocalDateTime activeTime = LocalDateTimeUtil.parse(eventTimeStr, "yyyyMMdd'T'HHmmss'Z'");
        //日期时区转换
        LocalDateTime alarmTime = DateTimeZoneConverter.utcToShanghai(activeTime);


        // 获取设备上报数据
        JSONObject properties = jsonObject.getByPath("notify_data.body.services[0].properties", JSONObject.class);

        List<DeviceData> deviceDataList = new ArrayList<>();
        for (String key : properties.keySet()) {
            DeviceData deviceData = BeanUtil.toBean(device, DeviceData.class);
            deviceData.setId(null); //如果不为空 会使用Device中的id
            deviceData.setAccessLocation(device.getBindingLocation());
            deviceData.setFunctionId(key);
            deviceData.setDataValue(properties.get(key).toString());
            deviceData.setAlarmTime(alarmTime);
            deviceDataList.add(deviceData);
        }

        //MyBatisplus自带的批量保存
        saveBatch(deviceDataList);
        stringRedisTemplate.opsForHash().put(CacheConstants.IOT_DEVICE_LAST_DATA,device.getIotId(), JSONUtil.toJsonStr(deviceDataList));

    }
}
