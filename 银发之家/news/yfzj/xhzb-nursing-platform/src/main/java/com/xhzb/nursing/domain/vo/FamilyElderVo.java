package com.xhzb.nursing.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 小程序我的家人VO
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "小程序我的家人VO")
public class FamilyElderVo
{
    /** 关联主键 */
    @Schema(title = "关联主键")
    private Long id;

    /** 家属id */
    @Schema(title = "家属id")
    private Long familyMemberId;

    /** 老人id */
    @Schema(title = "老人id")
    private Long elderId;

    /** 老人姓名 */
    @Schema(title = "老人姓名")
    private String elderName;
}
