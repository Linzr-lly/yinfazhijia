package com.xhzb.nursing.domain.dto;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 处理设备报警数据请求参数
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "处理设备报警数据请求参数")
public class HandleAlertDataDto
{
    /** 报警数据id */
    @Schema(title = "报警数据id")
    @NotNull(message = "报警数据id不能为空")
    private Long id;

    /** 处理结果 */
    @Schema(title = "处理结果")
    private String processingResult;

    /** 处理时间 */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    @Schema(title = "处理时间")
    private Date processingTime;
}
