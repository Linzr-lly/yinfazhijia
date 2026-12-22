package com.xhzb.nursing.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xhzb.common.constant.CacheConstants;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.nursing.domain.DeviceData;
import com.xhzb.nursing.domain.Room;
import com.xhzb.nursing.domain.vo.BedVo;
import com.xhzb.nursing.domain.vo.RoomVo;
import com.xhzb.nursing.mapper.RoomMapper;
import com.xhzb.nursing.service.IRoomService;
import com.xhzb.nursing.domain.vo.DeviceInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 房间Service业务层处理
 *
 * @author ruoyi
 * @date 2025-03-28
 */
@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements IRoomService {
    @Autowired
    private RoomMapper roomMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 查询房间
     *
     * @param id 房间主键
     * @return 房间
     */
    @Override
    public Room selectRoomById(Long id) {
        return getById(id);
    }

    /**
     * 查询房间列表
     *
     * @param room 房间
     * @return 房间
     */
    @Override
    public List<Room> selectRoomList(Room room) {
        return roomMapper.selectRoomList(room);
    }

    /**
     * 新增房间
     *
     * @param room 房间
     * @return 结果
     */
    @Override
    public int insertRoom(Room room) {
        return save(room) ? 1 : 0;
    }

    /**
     * 修改房间
     *
     * @param room 房间
     * @return 结果
     */
    @Override
    public int updateRoom(Room room) {
        return updateById(room) ? 1 : 0;
    }

    /**
     * 批量删除房间
     *
     * @param ids 需要删除的房间主键
     * @return 结果
     */
    @Override
    public int deleteRoomByIds(Long[] ids) {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 根据楼层 id 获取房间视图对象列表
     *
     * @param floorId
     * @return
     */
    @Override
    public List<RoomVo> getRoomsByFloorId(Long floorId) {
        return roomMapper.selectByFloorId(floorId);
    }


    /**
     * 获取所有房间（负责老人）
     *
     * @param floorId
     * @return
     */
    @Override
    public List<RoomVo> getRoomsWithNurByFloorId(Long floorId) {
        return roomMapper.selectByFloorIdWithNur(floorId);
    }

    /**
     * 查询房间数据(楼层、房间、价格)
     *
     * @param id 房间主键
     * @return 房间数据
     */
    @Override
    public RoomVo getRoomOneById(Long id) {
        return roomMapper.selectRoomOneById(id);
    }
    /**
     * 查询智能楼层的基础数据和设备上报的数据
     *
     * @param floorId
     * @return
     */
    @Override
    public List<RoomVo> getRoomsWithDeviceByFloorId(Long floorId) {
        List<RoomVo> roomVoList = roomMapper.getRoomsWithDeviceByFloorId(floorId);
        // 设备上报的数据从Redis中获取
        // 1、获取房间设备的数据
        for (RoomVo roomVo : roomVoList) {
            List<DeviceInfo> deviceVos = roomVo.getDeviceVos();
            if (StringUtils.isNotNull(deviceVos)) {
                for (DeviceInfo deviceVo : deviceVos) {
                    // 从Redis中获取设备数据
                    String deviceDataStr = (String)stringRedisTemplate.opsForHash().get(CacheConstants.IOT_DEVICE_LAST_DATA, deviceVo.getIotId());
                    if (StringUtils.isNotNull(deviceDataStr)) {
                        deviceVo.setDeviceDataVos(JSONUtil.toList(deviceDataStr, DeviceData.class));
                    }
                }
            }
            // 2、获取房间下床位设备的数据
            List<BedVo> bedVoList = roomVo.getBedVoList();
            if (StringUtils.isNotNull(bedVoList)) {
                for (BedVo bedVo : bedVoList) {
                    List<DeviceInfo> deviceVos1 = bedVo.getDeviceVos();
                    if (StringUtils.isNotNull(deviceVos1)) {
                        for (DeviceInfo deviceInfo : deviceVos1) {
                            String deviceDataStr = (String)stringRedisTemplate.opsForHash().get(CacheConstants.IOT_DEVICE_LAST_DATA, deviceInfo.getIotId());
                            if (StringUtils.isNotNull(deviceDataStr)) {
                                deviceInfo.setDeviceDataVos(JSONUtil.toList(deviceDataStr, DeviceData.class));
                            }
                        }
                    }
                }
            }
        }
        return roomVoList;
    }
}
