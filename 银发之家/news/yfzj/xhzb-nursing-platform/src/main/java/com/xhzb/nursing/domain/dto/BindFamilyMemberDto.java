package com.xhzb.nursing.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 小程序绑定家人请求参数
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "小程序绑定家人请求参数")
public class BindFamilyMemberDto
{
    /** 身份证号 */
    @Schema(title = "身份证号")
    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    /** 老人姓名 */
    @Schema(title = "老人姓名")
    @NotBlank(message = "老人姓名不能为空")
    private String name;

    /** 称呼 */
    @Schema(title = "称呼")
    private String remark;
}
