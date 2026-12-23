package com.xhzb.nursing.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xhzb.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 设备对象 device
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "设备对象")
@TableName("device")
public class Device extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @Schema(title = "主键")
    private Long id;

    /** 物联网设备ID */
    @Schema(title = "物联网设备ID")
    private String iotId;

    /** 设备秘钥 */
    @Schema(title = "设备秘钥")
    private String secret;

    /** 绑定位置 */
    @Schema(title = "绑定位置")
    private String bindingLocation;

    /** 位置类型 0：随身设备 1：固定设备 */
    @Schema(title = "位置类型 0：随身设备 1：固定设备")
    private Integer locationType;

    /** 物理位置类型 0楼层 1房间 2床位 */
    @Schema(title = "物理位置类型 0楼层 1房间 2床位")
    private Integer physicalLocationType;

    /** 设备名称 */
    @Schema(title = "设备名称")
    private String deviceName;

    /** 产品key */
    @Schema(title = "产品key")
    private String productKey;

    /** 产品名称 */
    @Schema(title = "产品名称")
    private String productName;

    /** 位置备注 */
    @Schema(title = "位置备注")
    private String deviceDescription;

    /** 产品是否包含门禁，0：否，1：是 */
    @Schema(title = "产品是否包含门禁，0：否，1：是")
    private Integer haveEntranceGuard;

    /** 节点id */
    @Schema(title = "节点id")
    private String nodeId;
}
