package com.xhzb.nursing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xhzb.nursing.domain.Floor;
import com.xhzb.nursing.mapper.FloorMapper;
import com.xhzb.nursing.service.IFloorService;
import com.xhzb.nursing.domain.vo.FloorVo;
import com.xhzb.nursing.domain.vo.FloorRoomBedVo;
import com.xhzb.nursing.domain.vo.TreeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 楼层Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-03-28
 */
@Service
public class FloorServiceImpl extends ServiceImpl<FloorMapper, Floor> implements IFloorService
{
    @Autowired
    private FloorMapper floorMapper;

    /**
     * 查询楼层
     * 
     * @param id 楼层主键
     * @return 楼层
     */
    @Override
    public Floor selectFloorById(Long id)
    {
        return getById(id);
    }

    /**
     * 新增楼层
     * 
     * @param floor 楼层
     * @return 结果
     */
    @Override
    public int insertFloor(Floor floor)
    {
        return save(floor) ? 1 : 0;
    }

    /**
     * 修改楼层
     * 
     * @param floor 楼层
     * @return 结果
     */
    @Override
    public int updateFloor(Floor floor)
    {
        return updateById(floor) ? 1 : 0;
    }

    /**
     * 批量删除楼层
     * 
     * @param ids 需要删除的楼层主键
     * @return 结果
     */
    @Override
    public int deleteFloorByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 删除楼层信息
     * 
     * @param id 楼层主键
     * @return 结果
     */
    @Override
    public int deleteFloorById(Long id)
    {
        return removeById(id) ? 1 : 0;
    }


    /**
     * 查询负责老人楼层
     * @return
     */
    @Override
    public List<Floor> selectAllByNur() {
        return floorMapper.selectAllByNur();
    }

    /**
     * 根据床位状态查询获取所有楼层数据(楼层-房间-床位树形结构)
     *
     * @param status 床位状态，0：未入住，1：已入住
     * @return 楼层树形数据
     */
    @Override
    public List<TreeVo> getRoomAndBedByBedStatus(Integer status)
    {
        // 1. 关联查询楼层、房间、床位，筛选指定状态的床位
        List<FloorRoomBedVo> rows = floorMapper.selectFloorRoomBedByBedStatus(status);

        // 2. 组装楼层-房间-床位三层树形结构，使用 LinkedHashMap 保持楼层、房间顺序
        Map<Long, TreeVo> floorMap = new LinkedHashMap<>();
        Map<Long, TreeVo> roomMap = new LinkedHashMap<>();

        for (FloorRoomBedVo row : rows)
        {
            // 2.1 组装楼层节点
            TreeVo floor = floorMap.get(row.getFloorId());
            if (floor == null)
            {
                floor = new TreeVo();
                floor.setValue(String.valueOf(row.getFloorId()));
                floor.setLabel(row.getFloorName());
                floor.setChildren(new ArrayList<>());
                floorMap.put(row.getFloorId(), floor);
            }

            // 2.2 组装房间节点
            TreeVo room = roomMap.get(row.getRoomId());
            if (room == null)
            {
                room = new TreeVo();
                room.setValue(String.valueOf(row.getRoomId()));
                room.setLabel(row.getRoomCode());
                room.setChildren(new ArrayList<>());
                roomMap.put(row.getRoomId(), room);
                floor.getChildren().add(room);
            }

            // 2.3 组装床位节点
            if (row.getBedId() != null)
            {
                TreeVo bed = new TreeVo();
                bed.setValue(String.valueOf(row.getBedId()));
                bed.setLabel(row.getBedNumber());
                room.getChildren().add(bed);
            }
        }

        return new ArrayList<>(floorMap.values());
    }
    /**
     * 查询智能楼层
     * @return
     */
    @Override
    public List<FloorVo> getAllFloorsWithDevice() {
        return floorMapper.getAllFloorsWithDevice();
    }
}
