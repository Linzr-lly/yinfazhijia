package com.xhzb.nursing.domain;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xhzb.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 护理任务对象 nursing_task
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "护理任务对象")
@TableName("nursing_task")
public class NursingTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @Schema(title = "主键")
    private Long id;

    /** 护理员id（多个用逗号分隔） */
    @Schema(title = "护理员id（多个用逗号分隔）")
    private String nursingId;

    /** 护理项目id */
    @Schema(title = "护理项目id")
    private Long projectId;

    /** 护理项目名称 */
    @Schema(title = "护理项目名称")
    private String projectName;

    /** 老人id */
    @Schema(title = "老人id")
    private Long elderId;

    /** 老人姓名 */
    @Schema(title = "老人姓名")
    private String elderName;

    /** 床位编号 */
    @Schema(title = "床位编号")
    private String bedNumber;

    /** 预计服务时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "预计服务时间")
    private Date estimatedServerTime;

    /** 实际服务时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "实际服务时间")
    private Date realServerTime;

    /** 执行记录 */
    @Schema(title = "执行记录")
    private String mark;

    /** 取消原因 */
    @Schema(title = "取消原因")
    private String cancelReason;

    /** 状态 1待执行 2已执行 3已关闭 */
    @Schema(title = "状态 1待执行 2已执行 3已关闭")
    private Integer status;

    /** 执行图片 */
    @Schema(title = "执行图片")
    private String taskImage;
}
