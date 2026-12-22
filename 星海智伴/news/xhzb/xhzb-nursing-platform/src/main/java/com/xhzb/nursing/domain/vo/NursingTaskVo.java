package com.xhzb.nursing.domain.vo;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 护理任务列表VO
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Data
@Schema(description = "护理任务列表VO")
public class NursingTaskVo
{
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "创建时间")
    private Date createTime;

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

    /** 状态 1待执行 2已执行 3已关闭 */
    @Schema(title = "状态 1待执行 2已执行 3已关闭")
    private Integer status;

    /** 护理员姓名列表 */
    @Schema(title = "护理员姓名列表")
    private List<String> nursingName;
}
