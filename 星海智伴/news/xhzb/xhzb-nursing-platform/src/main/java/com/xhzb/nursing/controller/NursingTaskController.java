package com.xhzb.nursing.controller;

import java.util.List;
import com.xhzb.common.annotation.Log;
import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.core.page.TableDataInfo;
import com.xhzb.common.enums.BusinessType;
import com.xhzb.nursing.domain.dto.NursingTaskCancelDto;
import com.xhzb.nursing.domain.dto.NursingTaskDoDto;
import com.xhzb.nursing.domain.dto.NursingTaskQueryDto;
import com.xhzb.nursing.domain.dto.NursingTaskUpdateTimeDto;
import com.xhzb.nursing.domain.vo.NursingTaskVo;
import com.xhzb.nursing.service.INursingTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 护理任务Controller
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@RestController
@RequestMapping("/nursing/nursingTask")
@Tag(name = "护理任务相关接口")
public class NursingTaskController extends BaseController
{
    @Autowired
    private INursingTaskService nursingTaskService;

    /**
     * 查询护理任务列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingTask:list')")
    @GetMapping("/list")
    @Operation(summary = "查询护理任务列表")
    public TableDataInfo list(NursingTaskQueryDto query)
    {
        startPage();
        List<NursingTaskVo> list = nursingTaskService.selectNursingTaskList(query);
        return getDataTable(list);
    }

    /**
     * 获取护理任务详细信息
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingTask:query')")
    @GetMapping("/{id}")
    @Operation(summary = "获取护理任务详细信息")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(nursingTaskService.selectNursingTaskDetailById(id));
    }

    /**
     * 取消任务
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingTask:edit')")
    @Log(title = "护理任务", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel")
    @Operation(summary = "取消任务")
    public AjaxResult cancel(@Valid @RequestBody NursingTaskCancelDto dto)
    {
        return toAjax(nursingTaskService.cancelTask(dto));
    }

    /**
     * 任务执行
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingTask:edit')")
    @Log(title = "护理任务", businessType = BusinessType.UPDATE)
    @PutMapping("/do")
    @Operation(summary = "任务执行")
    public AjaxResult doTask(@Valid @RequestBody NursingTaskDoDto dto)
    {
        return toAjax(nursingTaskService.doTask(dto));
    }

    /**
     * 任务改期
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingTask:edit')")
    @Log(title = "护理任务", businessType = BusinessType.UPDATE)
    @PutMapping("/updateTime")
    @Operation(summary = "任务改期")
    public AjaxResult updateTime(@Valid @RequestBody NursingTaskUpdateTimeDto dto)
    {
        return toAjax(nursingTaskService.updateTaskTime(dto));
    }
}
