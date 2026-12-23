package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.dto.BindFamilyMemberDto;
import com.xhzb.nursing.domain.vo.DeviceDataPointVo;
import com.xhzb.nursing.domain.vo.FamilyElderDetailVo;
import com.xhzb.nursing.domain.vo.FamilyElderVo;
import com.xhzb.nursing.domain.vo.HealthDataVo;

/**
 * 小程序家属端Service接口
 *
 * @author ruoyi
 * @date 2026-11-13
 */
public interface IMemberUserService
{
    /**
     * 绑定家人
     *
     * @param memberId 当前家属id
     * @param dto      绑定参数
     * @return 结果
     */
    boolean bindFamilyMember(Long memberId, BindFamilyMemberDto dto);

    /**
     * 查询当前家属绑定的家人列表
     *
     * @param memberId 家属id
     * @return 家人列表
     */
    List<FamilyElderVo> selectMyElderList(Long memberId);

    /**
     * 分页查询当前家属绑定的家人详情
     *
     * @param memberId 家属id
     * @return 家人详情列表
     */
    List<FamilyElderDetailVo> selectFamilyElderPage(Long memberId);

    /**
     * 查询设备的实时健康数据
     *
     * @param iotId 设备id
     * @return 健康数据
     */
    List<HealthDataVo> queryServiceProperties(String iotId);

    /**
     * 按天统计查询指标数据
     *
     * @param iotId      设备id
     * @param functionId 功能标识符
     * @param date       日期（yyyy-MM-dd，为空默认今天）
     * @return 统计数据
     */
    List<DeviceDataPointVo> queryDeviceDataListByDay(String iotId, String functionId, String date);

    /**
     * 按周统计查询指标数据
     *
     * @param iotId      设备id
     * @param functionId 功能标识符
     * @param date       日期（yyyy-MM-dd，为空默认今天）
     * @return 统计数据
     */
    List<DeviceDataPointVo> queryDeviceDataListByWeek(String iotId, String functionId, String date);
}
