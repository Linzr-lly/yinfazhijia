package com.xhzb.nursing.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.Device;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备Mapper接口
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Mapper
public interface DeviceMapper extends BaseMapper<Device>
{
    /**
     * 查询设备列表
     *
     * @param device 设备查询条件
     * @return 设备集合
     */
    List<Device> selectDeviceList(Device device);
}
