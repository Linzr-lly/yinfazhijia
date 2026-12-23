package com.xhzb.nursing.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 树形结构响应模型（楼层-房间-床位）
 *
 * @author ruoyi
 * @date 2026-11-10
 */
@Schema(description = "树形结构响应模型")
@Data
public class TreeVo
{
    /** 节点值 */
    @Schema(title = "节点值")
    private String value;

    /** 节点名称 */
    @Schema(title = "节点名称")
    private String label;

    /** 子节点 */
    @Schema(title = "子节点")
    private List<TreeVo> children;
}
