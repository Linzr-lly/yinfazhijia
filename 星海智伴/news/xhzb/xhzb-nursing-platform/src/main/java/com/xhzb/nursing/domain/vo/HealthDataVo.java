package com.xhzb.nursing.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 健康数据VO
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "健康数据VO")
public class HealthDataVo
{
    /** 功能标识符 */
    @Schema(title = "功能标识符")
    private String functionId;

    /** 数据上报时间 */
    @Schema(title = "数据上报时间")
    private String eventTime;

    /** 数据值 */
    @Schema(title = "数据值")
    private Object value;
}
