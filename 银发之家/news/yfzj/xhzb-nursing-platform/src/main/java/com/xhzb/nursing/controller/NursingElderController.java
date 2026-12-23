package com.xhzb.nursing.controller;

import java.util.List;
import com.xhzb.common.annotation.Log;
import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.enums.BusinessType;
import com.xhzb.nursing.domain.dto.NursingElderSetDto;
import com.xhzb.nursing.service.INursingElderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 负责老人Controller
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@RestController
@RequestMapping("/elder/nursingElder")
@Tag(name = "负责老人相关接口")
public class NursingElderController extends BaseController
{
    @Autowired
    private INursingElderService nursingElderService;

    /**
     * 设置护理员
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingElder:edit')")
    @Log(title = "负责老人", businessType = BusinessType.UPDATE)
    @PostMapping("/setNursing")
    @Operation(summary = "设置护理员")
    public AjaxResult setNursing(@Valid @RequestBody List<NursingElderSetDto> list)
    {
        return success(nursingElderService.setNursing(list));
    }
}
