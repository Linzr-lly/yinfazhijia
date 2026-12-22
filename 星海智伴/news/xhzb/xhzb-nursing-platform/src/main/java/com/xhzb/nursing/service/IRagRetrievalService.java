package com.xhzb.nursing.service;

import org.springframework.ai.document.Document;

import java.util.List;

/**
 * RAG 检索服务接口
 * <p>
 * 提供向量召回、关键词召回、RRF 融合与规则重排（混合检索）。
 *
 * @author xhzb
 */
public interface IRagRetrievalService {

    /**
     * 混合检索（向量 + 关键词 + RRF + 重排），返回最终 topK 片段
     */
    List<Document> search(String query);

    /**
     * 混合检索，指定最终返回条数
     */
    List<Document> search(String query, int topK);

    /**
     * 仅向量召回（用于基线对比 / 评测）
     */
    List<Document> vectorSearch(String query, int topK);

    /**
     * 仅关键词召回（MySQL FULLTEXT ngram）
     */
    List<Document> keywordSearch(String query, int topK);

    /**
     * 混合召回（向量 + 关键词 + RRF 融合，不重排）
     */
    List<Document> hybridSearch(String query, int topK);
}
