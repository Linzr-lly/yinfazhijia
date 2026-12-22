package com.xhzb.nursing.controller;

import java.util.List;
import com.xhzb.common.annotation.Log;
import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.core.page.TableDataInfo;
import com.xhzb.common.enums.BusinessType;
import com.xhzb.nursing.domain.AlertData;
import com.xhzb.nursing.domain.dto.AlertDataQueryDto;
import com.xhzb.nursing.domain.dto.HandleAlertDataDto;
import com.xhzb.nursing.service.IAlertDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 报警数据Controller
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@RestController
@RequestMapping("/nursing/alertData")
@Tag(name = "报警数据相关接口")
public class AlertDataController extends BaseController
{
    @Autowired
    private IAlertDataService alertDataService;

    /**
     * 分页查询报警数据
     */
    @PreAuthorize("@ss.hasPermi('nursing:alertData:list')")
    @GetMapping("/list")
    @Operation(summary = "分页查询报警数据")
    public TableDataInfo list(AlertDataQueryDto query)
    {
        startPage();
        List<AlertData> list = alertDataService.selectAlertDataList(query);
        return getDataTable(list);
    }

    /**
     * 处理设备报警数据
     */
    @PreAuthorize("@ss.hasPermi('nursing:alertData:edit')")
    @Log(title = "报警数据", businessType = BusinessType.UPDATE)
    @PutMapping("/handleAlertData")
    @Operation(summary = "处理设备报警数据")
    public AjaxResult handleAlertData(@Valid @RequestBody HandleAlertDataDto dto)
    {
        return toAjax(alertDataService.handleAlertData(dto));
    }
}
