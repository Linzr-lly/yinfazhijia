package com.xhzb.nursing.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xhzb.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 家属老人关联对象 family_member_elder
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "家属老人关联对象")
@TableName("family_member_elder")
public class FamilyMemberElder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @Schema(title = "主键")
    private Long id;

    /** 家属id */
    @Schema(title = "家属id")
    private Long familyMemberId;

    /** 老人id */
    @Schema(title = "老人id")
    private Long elderId;
}
