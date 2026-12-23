package com.xhzb.nursing.domain;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xhzb.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报警数据对象 alert_data
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "报警数据对象")
@TableName("alert_data")
public class AlertData extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @Schema(title = "主键")
    private Long id;

    /** 物联网设备id */
    @Schema(title = "物联网设备id")
    private String iotId;

    /** 设备名称 */
    @Schema(title = "设备名称")
    private String deviceName;

    /** 所属产品key */
    @Schema(title = "所属产品key")
    private String productKey;

    /** 产品名称 */
    @Schema(title = "产品名称")
    private String productName;

    /** 功能标识符 */
    @Schema(title = "功能标识符")
    private String functionId;

    /** 接入位置 */
    @Schema(title = "接入位置")
    private String accessLocation;

    /** 位置类型 0：随身设备 1：固定设备 */
    @Schema(title = "位置类型 0：随身设备 1：固定设备")
    private Integer locationType;

    /** 物理位置类型 0楼层 1房间 2床位 */
    @Schema(title = "物理位置类型 0楼层 1房间 2床位")
    private Integer physicalLocationType;

    /** 位置备注 */
    @Schema(title = "位置备注")
    private String deviceDescription;

    /** 数据值 */
    @Schema(title = "数据值")
    private String dataValue;

    /** 报警规则id */
    @Schema(title = "报警规则id")
    private Long alertRuleId;

    /** 报警原因 */
    @Schema(title = "报警原因")
    private String alertReason;

    /** 处理结果 */
    @Schema(title = "处理结果")
    private String processingResult;

    /** 处理人id */
    @Schema(title = "处理人id")
    private Long processorId;

    /** 处理人名称 */
    @Schema(title = "处理人名称")
    private String processorName;

    /** 处理时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "处理时间")
    private Date processingTime;

    /** 报警数据类型，0：老人异常数据，1：设备异常数据 */
    @Schema(title = "报警数据类型，0：老人异常数据，1：设备异常数据")
    private Integer type;

    /** 状态，0：待处理，1：已处理 */
    @Schema(title = "状态，0：待处理，1：已处理")
    private Integer status;

    /** 接收人id */
    @Schema(title = "接收人id")
    private Long userId;
}
