package com.xhzb.test;

import com.aliyun.oss.OSS;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xhzb.nursing.job.AmqpClient;
import com.xhzb.nursing.service.IRagRetrievalService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 检索效果评测（不调用大模型，只测检索层）
 * <p>
 * 对比三种召回方式在评测集“可回答题”上的命中率@3：
 * 1. 纯向量召回（vectorSearch）
 * 2. 纯关键词召回（keywordSearch）
 * 3. 混合检索（search：向量 + 关键词 + RRF + 规则重排）
 * <p>
 * 命中判定：返回的前 3 个片段中，任意一个包含该题 keywords 中的任意关键词。
 * 报告输出：xhzb-admin/target/retrieval-eval-report.json
 * <p>
 * 运行前提：已执行 sql/knowledge_chunk.sql，并重新上传过知识文档（向量库与 knowledge_chunk 均有数据）。
 */
@SpringBootTest
public class RetrievalEvalTest {

    @Autowired
    private IRagRetrievalService retrievalService;

    /** 检索评测不需要连接华为云 AMQP 与真实 OSS */
    @MockBean
    private AmqpClient amqpClient;

    @MockBean
    private OSS ossClient;

    @Test
    public void runRetrievalEval() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root;
        try (InputStream in = new ClassPathResource("eval/rag_eval_questions.json").getInputStream()) {
            root = mapper.readTree(in);
        }

        List<Map<String, Object>> details = new ArrayList<>();
        int total = 0;
        int vectorHit = 0;
        int keywordHit = 0;
        int hybridHit = 0;

        for (JsonNode item : root.path("items")) {
            // 检索评测只覆盖“制度问答”（知识库检索）；业务查询走工具调用，拒答题不属于检索命中评估
            if (item.path("shouldRefuse").asBoolean(false)
                    || !"制度问答".equals(item.path("category").asText())) {
                continue;
            }
            int id = item.path("id").asInt();
            String question = item.path("question").asText();
            List<String> keywords = new ArrayList<>();
            item.path("keywords").forEach(node -> keywords.add(node.asText()));

            List<Document> vectorDocs = retrievalService.vectorSearch(question, 3);
            List<Document> keywordDocs = retrievalService.keywordSearch(question, 3);
            List<Document> hybridDocs = retrievalService.search(question, 3);

            boolean vHit = hit(vectorDocs, keywords);
            boolean kHit = hit(keywordDocs, keywords);
            boolean hHit = hit(hybridDocs, keywords);

            total++;
            if (vHit) vectorHit++;
            if (kHit) keywordHit++;
            if (hHit) hybridHit++;

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", id);
            row.put("category", item.path("category").asText());
            row.put("question", question);
            row.put("vectorHit", vHit);
            row.put("keywordHit", kHit);
            row.put("hybridHit", hHit);
            row.put("vectorTop3", idsOf(vectorDocs));
            row.put("keywordTop3", idsOf(keywordDocs));
            row.put("hybridTop3", idsOf(hybridDocs));
            details.add(row);

            System.out.printf("[%s] #%d %s | 向量=%s 关键词=%s 混合=%s%n",
                    hHit ? "PASS" : "FAIL", id, question, vHit, kHit, hHit);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("timestamp", java.time.LocalDateTime.now().toString());
        report.put("answerableTotal", total);
        report.put("vectorHit@3", vectorHit);
        report.put("vectorHitRate@3", rate(vectorHit, total));
        report.put("keywordHit@3", keywordHit);
        report.put("keywordHitRate@3", rate(keywordHit, total));
        report.put("hybridHit@3", hybridHit);
        report.put("hybridHitRate@3", rate(hybridHit, total));
        report.put("details", details);

        Path out = Path.of("target", "retrieval-eval-report.json");
        Files.createDirectories(out.getParent());
        Files.writeString(out, mapper.writerWithDefaultPrettyPrinter().writeValueAsString(report));

        System.out.println("===== 检索评测汇总（可回答题 " + total + " 条） =====");
        System.out.printf("纯向量 命中率@3: %d/%d = %.2f%%%n", vectorHit, total, rate(vectorHit, total) * 100);
        System.out.printf("纯关键词 命中率@3: %d/%d = %.2f%%%n", keywordHit, total, rate(keywordHit, total) * 100);
        System.out.printf("混合检索 命中率@3: %d/%d = %.2f%%%n", hybridHit, total, rate(hybridHit, total) * 100);
        System.out.println("报告文件: " + out.toAbsolutePath());
    }

    private boolean hit(List<Document> documents, List<String> keywords) {
        if (documents == null || documents.isEmpty() || keywords.isEmpty()) {
            return false;
        }
        for (Document document : documents) {
            String text = document.getText();
            if (text == null) {
                continue;
            }
            for (String keyword : keywords) {
                if (text.contains(keyword)) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<String> idsOf(List<Document> documents) {
        List<String> ids = new ArrayList<>();
        if (documents != null) {
            documents.forEach(doc -> ids.add(doc.getId()));
        }
        return ids;
    }

    private double rate(int hit, int total) {
        return total == 0 ? 0 : Math.round((double) hit / total * 10000.0) / 10000.0;
    }
}
