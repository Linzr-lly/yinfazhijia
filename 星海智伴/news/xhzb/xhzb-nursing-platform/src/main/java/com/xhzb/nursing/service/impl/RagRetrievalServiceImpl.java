package com.xhzb.nursing.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.xhzb.nursing.constants.KnowledgeBaseConstants;
import com.xhzb.nursing.domain.KnowledgeChunk;
import com.xhzb.nursing.mapper.KnowledgeChunkMapper;
import com.xhzb.nursing.service.IRagRetrievalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RAG 混合检索实现
 * <p>
 * 检索链路：
 * 1. 向量召回：Redis Stack 向量库 similaritySearch（topK=20，阈值 0.5）；
 * 2. 关键词召回：MySQL knowledge_chunk 表的 FULLTEXT ngram 全文索引（topK=20）；
 * 3. RRF 融合：score = Σ 1/(k + rank)，k 默认 60；
 * 4. 规则重排：0.5 * 归一化RRF + 0.35 * 查询词覆盖率 + 0.15 * 向量相似度，取最终 topK=3。
 * <p>
 * 说明：重排先采用可离线运行的规则打分器，后续可替换为 DashScope gte-rerank 等模型。
 *
 * @author xhzb
 */
@Slf4j
@Service
public class RagRetrievalServiceImpl implements IRagRetrievalService {

    /** 查询中的疑问词/停用二元组，计算覆盖率时忽略 */
    private static final Set<String> STOP_BIGRAMS = Set.of(
            "什么", "怎么", "如何", "哪些", "哪个", "需要", "应该", "可以", "是否",
            "多少", "多久", "请问", "一下", "我们", "你们", "以及", "或者", "这个", "那个");

    private static final Pattern ASCII_WORD = Pattern.compile("[A-Za-z0-9]{2,}");
    private static final Pattern CHINESE_SEGMENT = Pattern.compile("[\\u4e00-\\u9fa5]+");

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private KnowledgeChunkMapper knowledgeChunkMapper;

    @Value("${xhzb.rag.vector-top-k:20}")
    private int vectorTopK;

    @Value("${xhzb.rag.keyword-top-k:20}")
    private int keywordTopK;

    @Value("${xhzb.rag.final-top-k:3}")
    private int finalTopK;

    @Value("${xhzb.rag.similarity-threshold:0.5}")
    private double similarityThreshold;

    @Value("${xhzb.rag.rrf-k:60}")
    private int rrfK;

    @Override
    public List<Document> search(String query) {
        return search(query, finalTopK);
    }

    @Override
    public List<Document> search(String query, int topK) {
        if (StrUtil.isBlank(query)) {
            return List.of();
        }
        List<Document> vectorHits = vectorSearch(query, vectorTopK);
        List<Document> keywordHits = keywordSearch(query, keywordTopK);

        // 融合候选池适当放大，交给重排挑选最终 topK
        int candidateLimit = Math.max(topK * 4, 10);
        List<Document> fused = rrfFuse(vectorHits, keywordHits, candidateLimit);
        List<Document> reranked = rerank(query, fused, topK);

        log.info("RAG混合检索 query=[{}] 向量召回={} 关键词召回={} 融合={} 重排后={}",
                query, vectorHits.size(), keywordHits.size(), fused.size(), reranked.size());
        return reranked;
    }

    @Override
    public List<Document> vectorSearch(String query, int topK) {
        if (StrUtil.isBlank(query)) {
            return List.of();
        }
        try {
            SearchRequest request = SearchRequest.builder()
                    .query(query)
                    .topK(topK)
                    .similarityThreshold(similarityThreshold)
                    .build();
            List<Document> documents = vectorStore.similaritySearch(request);
            return documents == null ? List.of() : documents;
        } catch (Exception e) {
            // 向量检索失败时降级为空，后续仍可依赖关键词召回
            log.error("向量召回失败：{}", e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<Document> keywordSearch(String query, int topK) {
        if (StrUtil.isBlank(query)) {
            return List.of();
        }
        try {
            List<KnowledgeChunk> chunks = knowledgeChunkMapper.searchByKeywords(query, topK);
            if (CollUtil.isEmpty(chunks)) {
                return List.of();
            }
            List<Document> documents = new ArrayList<>(chunks.size());
            for (KnowledgeChunk chunk : chunks) {
                Map<String, Object> metadata = new HashMap<>();
                metadata.put(KnowledgeBaseConstants.META_KNOWLEDGE_ID, String.valueOf(chunk.getKnowledgeId()));
                metadata.put(KnowledgeBaseConstants.META_CHUNK_INDEX,
                        chunk.getChunkIndex() == null ? 0 : chunk.getChunkIndex());
                if (StrUtil.isNotBlank(chunk.getTitle())) {
                    metadata.put(KnowledgeBaseConstants.META_TITLE, chunk.getTitle());
                }
                if (chunk.getCategory() != null) {
                    metadata.put(KnowledgeBaseConstants.META_CATEGORY, String.valueOf(chunk.getCategory()));
                }
                if (StrUtil.isNotBlank(chunk.getSource())) {
                    metadata.put(KnowledgeBaseConstants.META_SOURCE, chunk.getSource());
                }
                metadata.put("keywordScore", chunk.getScore() == null ? 0D : chunk.getScore());

                documents.add(Document.builder()
                        .id(chunk.getId())
                        .text(chunk.getContent())
                        .metadata(metadata)
                        .build());
            }
            return documents;
        } catch (Exception e) {
            // 常见原因：未执行 sql/knowledge_chunk.sql 建表
            log.error("关键词召回失败（请确认已执行 sql/knowledge_chunk.sql）：{}", e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<Document> hybridSearch(String query, int topK) {
        if (StrUtil.isBlank(query)) {
            return List.of();
        }
        return rrfFuse(vectorSearch(query, vectorTopK), keywordSearch(query, keywordTopK), topK);
    }

    /**
     * RRF（Reciprocal Rank Fusion）融合两路召回结果
     */
    private List<Document> rrfFuse(List<Document> vectorHits, List<Document> keywordHits, int limit) {
        Map<String, Document> docMap = new LinkedHashMap<>();
        Map<String, Double> scores = new LinkedHashMap<>();
        Map<String, Integer> vectorRanks = new HashMap<>();
        Map<String, Integer> keywordRanks = new HashMap<>();

        for (int i = 0; i < vectorHits.size(); i++) {
            Document doc = vectorHits.get(i);
            if (doc.getId() == null) {
                continue;
            }
            docMap.putIfAbsent(doc.getId(), doc);
            scores.merge(doc.getId(), 1.0 / (rrfK + i + 1), Double::sum);
            vectorRanks.put(doc.getId(), i + 1);
        }
        for (int i = 0; i < keywordHits.size(); i++) {
            Document doc = keywordHits.get(i);
            if (doc.getId() == null) {
                continue;
            }
            docMap.putIfAbsent(doc.getId(), doc);
            scores.merge(doc.getId(), 1.0 / (rrfK + i + 1), Double::sum);
            keywordRanks.put(doc.getId(), i + 1);
        }

        List<Document> fused = new ArrayList<>(scores.size());
        for (Map.Entry<String, Double> entry : scores.entrySet()) {
            String id = entry.getKey();
            Document base = docMap.get(id);
            Map<String, Object> metadata = new HashMap<>(base.getMetadata());
            metadata.put("rrfScore", entry.getValue());
            metadata.put("vectorRank", vectorRanks.getOrDefault(id, -1));
            metadata.put("keywordRank", keywordRanks.getOrDefault(id, -1));
            metadata.put("retrievalSource", sourceOf(vectorRanks.containsKey(id), keywordRanks.containsKey(id)));
            fused.add(Document.builder()
                    .id(base.getId())
                    .text(base.getText())
                    .metadata(metadata)
                    .score(base.getScore())
                    .build());
        }

        fused.sort((a, b) -> Double.compare(metaDouble(b, "rrfScore"), metaDouble(a, "rrfScore")));
        return fused.size() > limit ? new ArrayList<>(fused.subList(0, limit)) : fused;
    }

    /**
     * 规则重排：RRF 归一化得分 + 查询词覆盖率 + 向量相似度加权
     */
    private List<Document> rerank(String query, List<Document> candidates, int topK) {
        if (CollUtil.isEmpty(candidates)) {
            return List.of();
        }
        List<String> terms = extractTerms(query);
        double maxRrf = candidates.stream().mapToDouble(doc -> metaDouble(doc, "rrfScore")).max().orElse(1.0D);

        List<Document> reranked = new ArrayList<>(candidates.size());
        for (Document doc : candidates) {
            double rrf = metaDouble(doc, "rrfScore");
            double normalizedRrf = maxRrf > 0 ? rrf / maxRrf : 0D;
            double coverage = coverage(terms, doc.getText());
            double vectorScore = doc.getScore() == null ? 0D : Math.max(0D, Math.min(1D, doc.getScore()));
            double finalScore = 0.5D * normalizedRrf + 0.35D * coverage + 0.15D * vectorScore;

            Map<String, Object> metadata = new HashMap<>(doc.getMetadata());
            metadata.put("keywordCoverage", coverage);
            metadata.put("vectorScore", vectorScore);
            metadata.put("rerankScore", finalScore);
            reranked.add(Document.builder()
                    .id(doc.getId())
                    .text(doc.getText())
                    .metadata(metadata)
                    .score(finalScore)
                    .build());
        }

        reranked.sort((a, b) -> Double.compare(metaDouble(b, "rerankScore"), metaDouble(a, "rerankScore")));
        return reranked.size() > topK ? new ArrayList<>(reranked.subList(0, topK)) : reranked;
    }

    /**
     * 提取查询词：英文/数字按词切分，中文按二元组切分并过滤疑问停用词
     */
    private List<String> extractTerms(String query) {
        Set<String> terms = new LinkedHashSet<>();
        Matcher asciiMatcher = ASCII_WORD.matcher(query);
        while (asciiMatcher.find()) {
            terms.add(asciiMatcher.group().toLowerCase());
        }
        Matcher chineseMatcher = CHINESE_SEGMENT.matcher(query);
        while (chineseMatcher.find()) {
            String segment = chineseMatcher.group();
            for (int i = 0; i + 1 < segment.length(); i++) {
                String bigram = segment.substring(i, i + 2);
                if (!STOP_BIGRAMS.contains(bigram)) {
                    terms.add(bigram);
                }
            }
        }
        return new ArrayList<>(terms);
    }

    /**
     * 查询词覆盖率：命中词数 / 总词数
     */
    private double coverage(List<String> terms, String text) {
        if (CollUtil.isEmpty(terms) || StrUtil.isBlank(text)) {
            return 0D;
        }
        int hit = 0;
        for (String term : terms) {
            if (text.contains(term)) {
                hit++;
            }
        }
        return (double) hit / terms.size();
    }

    private String sourceOf(boolean inVector, boolean inKeyword) {
        if (inVector && inKeyword) {
            return "hybrid";
        }
        return inVector ? "vector" : "keyword";
    }

    private double metaDouble(Document doc, String key) {
        Object value = doc.getMetadata().get(key);
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value != null) {
            try {
                return Double.parseDouble(value.toString());
            } catch (NumberFormatException ignored) {
                return 0D;
            }
        }
        return 0D;
    }
}
