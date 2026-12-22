package com.xhzb.nursing.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 小程序家人列表（分页）VO
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "小程序家人列表（分页）VO")
public class FamilyElderDetailVo
{
    /** 关联主键 */
    @Schema(title = "关联主键")
    private Long mid;

    /** 称呼 */
    @Schema(title = "称呼")
    private String mremark;

    /** 老人id */
    @Schema(title = "老人id")
    private Long elderId;

    /** 老人姓名 */
    @Schema(title = "老人姓名")
    private String name;

    /** 老人头像 */
    @Schema(title = "老人头像")
    private String image;

    /** 床位编号 */
    @Schema(title = "床位编号")
    private String bedNumber;

    /** 房型名称 */
    @Schema(title = "房型名称")
    private String typeName;

    /** 物联网设备id */
    @Schema(title = "物联网设备id")
    private String iotId;

    /** 设备名称 */
    @Schema(title = "设备名称")
    private String deviceName;

    /** 产品key */
    @Schema(title = "产品key")
    private String productKey;
}
