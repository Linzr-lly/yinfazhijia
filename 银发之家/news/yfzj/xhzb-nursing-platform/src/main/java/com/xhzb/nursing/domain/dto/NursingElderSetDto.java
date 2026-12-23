package com.xhzb.nursing.domain.dto;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 设置负责老人护理员请求参数
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "设置负责老人护理员请求参数")
public class NursingElderSetDto
{
    /** 老人id */
    @Schema(title = "老人id")
    @NotNull(message = "老人id不能为空")
    private Long elderId;

    /** 护理员id列表 */
    @Schema(title = "护理员id列表")
    private List<Long> nursingIds;
}
