package com.xhzb.nursing.domain.dto;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 执行护理任务请求参数
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "执行护理任务请求参数")
public class NursingTaskDoDto
{
    /** 护理任务ID */
    @Schema(title = "护理任务ID")
    @NotNull(message = "护理任务ID不能为空")
    private Long taskId;

    /** 执行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "执行时间")
    private Date estimatedServerTime;

    /** 执行记录 */
    @Schema(title = "执行记录")
    private String mark;

    /** 任务图片 */
    @Schema(title = "任务图片")
    private String taskImage;
}
