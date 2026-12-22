package com.xhzb.nursing.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 知识库切片对象 knowledge_chunk
 * <p>
 * 用于关键词召回（MySQL FULLTEXT ngram），切片 id 与向量库 Document id 一致。
 *
 * @author xhzb
 */
@Data
public class KnowledgeChunk implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 切片ID（与向量库文档ID一致） */
    private String id;

    /** 所属知识库ID */
    private Long knowledgeId;

    /** 切片在文档内的序号（从0开始） */
    private Integer chunkIndex;

    /** 知识标题 */
    private String title;

    /** 知识分类 */
    private Integer category;

    /** 文档来源URL */
    private String source;

    /** 切片文本 */
    private String content;

    /** 创建时间 */
    private Date createTime;

    /** 全文检索相关度（仅查询时返回，非表字段） */
    private Double score;
}
