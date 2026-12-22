package com.xhzb.nursing.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xhzb.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 护理员老人关联对象 nursing_elder
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "护理员老人关联对象")
@TableName("nursing_elder")
public class NursingElder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @Schema(title = "主键")
    private Long id;

    /** 护理员id */
    @Schema(title = "护理员id")
    private Long nursingId;

    /** 老人id */
    @Schema(title = "老人id")
    private Long elderId;
}
