package com.xhzb.nursing.domain.vo;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 护理任务详情VO
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "护理任务详情VO")
public class NursingTaskDetailVo
{
    /** 年龄 */
    @Schema(title = "年龄")
    private Integer age;

    /** 床位号 */
    @Schema(title = "床位号")
    private String bedNumber;

    /** 取消原因 */
    @Schema(title = "取消原因")
    private String cancelReason;

    /** 创建者 */
    @Schema(title = "创建者")
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "创建时间")
    private Date createTime;

    /** 老人id */
    @Schema(title = "老人id")
    private Long elderId;

    /** 老人姓名 */
    @Schema(title = "老人姓名")
    private String elderName;

    /** 预计服务时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "预计服务时间")
    private Date estimatedServerTime;

    /** 主键 */
    @Schema(title = "主键")
    private Long id;

    /** 执行记录 */
    @Schema(title = "执行记录")
    private String mark;

    /** 护理员id（多个用逗号分隔） */
    @Schema(title = "护理员id（多个用逗号分隔）")
    private String nursingId;

    /** 护理等级名称 */
    @Schema(title = "护理等级名称")
    private String nursingLevelName;

    /** 护理员姓名列表 */
    @Schema(title = "护理员姓名列表")
    private List<String> nursingName;

    /** 护理项目id */
    @Schema(title = "护理项目id")
    private Long projectId;

    /** 护理项目名称 */
    @Schema(title = "护理项目名称")
    private String projectName;

    /** 实际服务时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "实际服务时间")
    private Date realServerTime;

    /** 备注 */
    @Schema(title = "备注")
    private String remark;

    /** 性别 */
    @Schema(title = "性别")
    private String sex;

    /** 状态 1待执行 2已执行 3已关闭 */
    @Schema(title = "状态 1待执行 2已执行 3已关闭")
    private Integer status;

    /** 执行图片 */
    @Schema(title = "执行图片")
    private String taskImage;

    /** 更新者 */
    @Schema(title = "更新者")
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "更新时间")
    private Date updateTime;

    /** 执行人 */
    @Schema(title = "执行人")
    private String updater;
}
