package com.xhzb.nursing.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报警数据查询参数
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "报警数据查询参数")
public class AlertDataQueryDto
{
    /** 报警数据id */
    @Schema(title = "报警数据id")
    private Long id;

    /** 设备名称（精确搜索） */
    @Schema(title = "设备名称（精确搜索）")
    private String deviceName;

    /** 开始报警时间 */
    @Schema(title = "开始报警时间")
    private String startTime;

    /** 结束报警时间 */
    @Schema(title = "结束报警时间")
    private String endTime;

    /** 状态，0：待处理，1：已处理 */
    @Schema(title = "状态，0：待处理，1：已处理")
    private Integer status;
}
