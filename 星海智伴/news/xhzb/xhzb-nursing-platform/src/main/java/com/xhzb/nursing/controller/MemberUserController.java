package com.xhzb.nursing.controller;

import java.util.List;
import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.utils.UserThreadLocal;
import com.xhzb.nursing.domain.dto.BindFamilyMemberDto;
import com.xhzb.nursing.domain.vo.DeviceDataPointVo;
import com.xhzb.nursing.domain.vo.FamilyElderDetailVo;
import com.xhzb.nursing.domain.vo.FamilyElderVo;
import com.xhzb.nursing.domain.vo.HealthDataVo;
import com.xhzb.nursing.service.IMemberUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序家属端Controller
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@RestController
@RequestMapping("/member/user")
@Tag(name = "小程序家属端相关接口")
public class MemberUserController extends BaseController
{
    @Autowired
    private IMemberUserService memberUserService;

    /**
     * 绑定家人
     */
    @PostMapping("/add")
    @Operation(summary = "绑定家人")
    public AjaxResult add(@Valid @RequestBody BindFamilyMemberDto dto)
    {
        return toAjax(memberUserService.bindFamilyMember(UserThreadLocal.getUserId(), dto));
    }

    /**
     * 查询家人列表
     */
    @GetMapping("/my")
    @Operation(summary = "查询家人列表")
    public AjaxResult my()
    {
        List<FamilyElderVo> list = memberUserService.selectMyElderList(UserThreadLocal.getUserId());
        return success(list);
    }

    /**
     * 查看家人列表（分页查询）
     */
    @GetMapping("/list-by-page")
    @Operation(summary = "查看家人列表（分页查询）")
    public AjaxResult listByPage()
    {
        startPage();
        List<FamilyElderDetailVo> list = memberUserService.selectFamilyElderPage(UserThreadLocal.getUserId());
        return success(list);
    }

    /**
     * 查询健康数据
     */
    @GetMapping("/queryServiceProperties/{iotId}")
    @Operation(summary = "查询健康数据")
    public AjaxResult queryServiceProperties(@PathVariable("iotId") String iotId)
    {
        List<HealthDataVo> list = memberUserService.queryServiceProperties(iotId);
        return success(list);
    }

    /**
     * 按天统计查询指标数据
     */
    @GetMapping("/queryDeviceDataListByDay")
    @Operation(summary = "按天统计查询指标数据")
    public AjaxResult queryDeviceDataListByDay(String iotId, String functionId, String date)
    {
        List<DeviceDataPointVo> list = memberUserService.queryDeviceDataListByDay(iotId, functionId, date);
        return success(list);
    }

    /**
     * 按周统计查询指标数据
     */
    @GetMapping("/queryDeviceDataListByWeek")
    @Operation(summary = "按周统计查询指标数据")
    public AjaxResult queryDeviceDataListByWeek(String iotId, String functionId, String date)
    {
        List<DeviceDataPointVo> list = memberUserService.queryDeviceDataListByWeek(iotId, functionId, date);
        return success(list);
    }
}
