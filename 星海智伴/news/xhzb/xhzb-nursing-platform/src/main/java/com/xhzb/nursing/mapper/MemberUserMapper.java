package com.xhzb.nursing.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.FamilyMemberElder;
import com.xhzb.nursing.domain.vo.DeviceDataPointVo;
import com.xhzb.nursing.domain.vo.FamilyElderDetailVo;
import com.xhzb.nursing.domain.vo.FamilyElderVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 小程序家属端Mapper接口
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Mapper
public interface MemberUserMapper extends BaseMapper<FamilyMemberElder>
{
    /**
     * 查询当前家属绑定的老人列表
     *
     * @param memberId 家属id
     * @return 家人列表
     */
    List<FamilyElderVo> selectMyElderList(@Param("memberId") Long memberId);

    /**
     * 分页查询当前家属绑定的老人详情
     *
     * @param memberId 家属id
     * @return 家人详情列表
     */
    List<FamilyElderDetailVo> selectFamilyElderPage(@Param("memberId") Long memberId);

    /**
     * 按小时统计某天的设备指标数据
     *
     * @param iotId      设备id
     * @param functionId 功能标识符
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @return 统计数据
     */
    List<DeviceDataPointVo> selectDeviceDataListByDay(@Param("iotId") String iotId,
                                                      @Param("functionId") String functionId,
                                                      @Param("startTime") String startTime,
                                                      @Param("endTime") String endTime);

    /**
     * 按天统计一周的设备指标数据
     *
     * @param iotId      设备id
     * @param functionId 功能标识符
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @return 统计数据
     */
    List<DeviceDataPointVo> selectDeviceDataListByWeek(@Param("iotId") String iotId,
                                                       @Param("functionId") String functionId,
                                                       @Param("startTime") String startTime,
                                                       @Param("endTime") String endTime);
}
