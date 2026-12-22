package com.xhzb.nursing.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 取消护理任务请求参数
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "取消护理任务请求参数")
public class NursingTaskCancelDto
{
    /** 护理任务ID */
    @Schema(title = "护理任务ID")
    @NotNull(message = "护理任务ID不能为空")
    private Long taskId;

    /** 取消原因 */
    @Schema(title = "取消原因")
    private String reason;
}
