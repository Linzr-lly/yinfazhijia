package com.xhzb.nursing.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 设备指标统计数据VO
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "设备指标统计数据VO")
public class DeviceDataPointVo
{
    /** 时间点 */
    @Schema(title = "时间点")
    private String dateTime;

    /** 数据值 */
    @Schema(title = "数据值")
    private Double dataValue;
}
