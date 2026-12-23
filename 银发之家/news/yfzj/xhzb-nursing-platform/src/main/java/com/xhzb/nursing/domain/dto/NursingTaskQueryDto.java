package com.xhzb.nursing.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 护理任务查询参数
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "护理任务查询参数")
public class NursingTaskQueryDto
{
    /** 老人姓名 */
    @Schema(title = "老人姓名")
    private String elderName;

    /** 开始时间 */
    @Schema(title = "开始时间")
    private String startTime;

    /** 结束时间 */
    @Schema(title = "结束时间")
    private String endTime;

    /** 护理员ID */
    @Schema(title = "护理员ID")
    private Long nurseId;

    /** 护理项目ID */
    @Schema(title = "护理项目ID")
    private Long projectId;

    /** 状态 (1待执行 2已执行 3已关闭) */
    @Schema(title = "状态 (1待执行 2已执行 3已关闭)")
    private Integer status;
}
