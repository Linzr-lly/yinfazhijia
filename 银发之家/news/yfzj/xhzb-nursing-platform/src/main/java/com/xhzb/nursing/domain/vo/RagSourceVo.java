package com.xhzb.nursing.domain.vo;

import cn.hutool.core.collection.CollUtil;
import com.xhzb.nursing.constants.KnowledgeBaseConstants;
import lombok.Data;
import org.springframework.ai.document.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * RAG 检索来源（引用溯源）
 *
 * @author xhzb
 */
@Data
public class RagSourceVo {

    /** 引用编号，从 1 开始，对应回答中的 [1][2] */
    private Integer index;

    /** 切片ID */
    private String id;

    /** 所属知识库ID */
    private String knowledgeId;

    /** 知识标题 */
    private String title;

    /** 知识分类 */
    private String category;

    /** 文档来源URL */
    private String source;

    /** 切片序号 */
    private Integer chunkIndex;

    /** 切片文本 */
    private String content;

    /** 向量召回排名（-1 表示未命中） */
    private Integer vectorRank;

    /** 关键词召回排名（-1 表示未命中） */
    private Integer keywordRank;

    /** RRF 融合得分 */
    private Double rrfScore;

    /** 重排最终得分 */
    private Double rerankScore;

    /** 命中来源：vector / keyword / hybrid */
    private String retrievalSource;

    public static List<RagSourceVo> fromDocuments(List<Document> documents) {
        List<RagSourceVo> sources = new ArrayList<>();
        if (CollUtil.isEmpty(documents)) {
            return sources;
        }
        int index = 1;
        for (Document document : documents) {
            Map<String, Object> metadata = document.getMetadata();
            RagSourceVo vo = new RagSourceVo();
            vo.setIndex(index++);
            vo.setId(document.getId());
            vo.setKnowledgeId(str(metadata.get(KnowledgeBaseConstants.META_KNOWLEDGE_ID)));
            vo.setTitle(str(metadata.get(KnowledgeBaseConstants.META_TITLE)));
            vo.setCategory(str(metadata.get(KnowledgeBaseConstants.META_CATEGORY)));
            vo.setSource(str(metadata.get(KnowledgeBaseConstants.META_SOURCE)));
            vo.setChunkIndex(intValue(metadata.get(KnowledgeBaseConstants.META_CHUNK_INDEX), 0));
            vo.setContent(document.getText());
            vo.setVectorRank(intValue(metadata.get("vectorRank"), -1));
            vo.setKeywordRank(intValue(metadata.get("keywordRank"), -1));
            vo.setRrfScore(doubleValue(metadata.get("rrfScore")));
            vo.setRerankScore(doubleValue(metadata.get("rerankScore")));
            vo.setRetrievalSource(str(metadata.get("retrievalSource")));
            sources.add(vo);
        }
        return sources;
    }

    private static String str(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static Integer intValue(Object value, int defaultValue) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(value.toString());
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private static Double doubleValue(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value != null) {
            try {
                return Double.parseDouble(value.toString());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}
