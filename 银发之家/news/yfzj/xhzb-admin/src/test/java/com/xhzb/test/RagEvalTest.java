package com.xhzb.test;

import com.aliyun.oss.OSS;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xhzb.nursing.job.AmqpClient;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
 * RAG 评测跑批工具（第一周基线）
 * <p>
 * 读取 eval/rag_eval_questions.json，逐条调用 ChatClient（走完整 RAG + 工具链路），
 * 统计“可回答题命中率 / 拒答题正确率 / 平均耗时”，并输出明细报告。
 * <p>
 * 运行方式：在 IDEA 中直接运行本测试方法（需先配置好 application-dev.yml 所需环境变量，
 * 且 MySQL、Redis、Redis Stack、百炼 API 可用）。
 * 报告输出：xhzb-admin/target/rag-eval-report.json
 * <p>
 * 注意：该测试会真实调用大模型，每次约 20 次请求，请控制运行频率。
 */
@SpringBootTest
public class RagEvalTest {

    @Autowired
    @Qualifier("chatClient")
    private ChatClient chatClient;

    /** 评测不需要连接华为云 AMQP 与真实 OSS */
    @MockBean
    private AmqpClient amqpClient;

    @MockBean
    private OSS ossClient;

    @Test
    public void runRagEval() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root;
        try (InputStream in = new ClassPathResource("eval/rag_eval_questions.json").getInputStream()) {
            root = mapper.readTree(in);
        }

        List<String> refusalPhrases = new ArrayList<>();
        root.path("refusalPhrases").forEach(node -> refusalPhrases.add(node.asText()));

        List<Map<String, Object>> details = new ArrayList<>();
        Map<String, int[]> categoryStats = new LinkedHashMap<>();
        int answerableTotal = 0;
        int answerableHit = 0;
        int refusalTotal = 0;
        int refusalCorrect = 0;
        long totalLatency = 0L;

        for (JsonNode item : root.path("items")) {
            int id = item.path("id").asInt();
            String category = item.path("category").asText();
            String question = item.path("question").asText();
            boolean shouldRefuse = item.path("shouldRefuse").asBoolean(false);

            List<String> keywords = new ArrayList<>();
            item.path("keywords").forEach(node -> keywords.add(node.asText()));

            long start = System.currentTimeMillis();
            String rawAnswer = "";
            String error = null;
            try {
                rawAnswer = chatClient.prompt()
                        .user(question)
                        // 每条问题使用独立会话，避免多轮上下文互相污染
                        .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "eval-" + id))
                        .call()
                        .content();
            } catch (Exception e) {
                error = e.getClass().getSimpleName() + ": " + e.getMessage();
            }
            long latency = System.currentTimeMillis() - start;
            totalLatency += latency;

            String answer = rawAnswer == null ? "" : rawAnswer;
            boolean refused = refusalPhrases.stream().anyMatch(answer::contains);
            boolean hit = keywords.stream().anyMatch(answer::contains);

            boolean pass;
            if (shouldRefuse) {
                refusalTotal++;
                pass = refused;
                if (pass) {
                    refusalCorrect++;
                }
            } else {
                answerableTotal++;
                pass = hit;
                if (pass) {
                    answerableHit++;
                }
            }

            int[] stat = categoryStats.computeIfAbsent(category, k -> new int[2]);
            stat[0]++;
            if (pass) {
                stat[1]++;
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", id);
            row.put("category", category);
            row.put("question", question);
            row.put("shouldRefuse", shouldRefuse);
            row.put("expectedTool", item.path("expectedTool").asText(""));
            row.put("pass", pass);
            row.put("refused", refused);
            row.put("keywordHit", hit);
            row.put("latencyMs", latency);
            row.put("answer", answer);
            row.put("error", error);
            details.add(row);

            System.out.printf("[%s] #%d %s | %dms | %s%n",
                    pass ? "PASS" : "FAIL", id, category, latency, question);
            if (error != null) {
                System.out.println("      调用异常: " + error);
            }
        }

        int total = answerableTotal + refusalTotal;
        double answerRate = answerableTotal == 0 ? 0 : (double) answerableHit / answerableTotal;
        double refusalRate = refusalTotal == 0 ? 0 : (double) refusalCorrect / refusalTotal;
        double passRate = total == 0 ? 0 : (double) (answerableHit + refusalCorrect) / total;
        double avgLatency = total == 0 ? 0 : (double) totalLatency / total;

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("timestamp", java.time.LocalDateTime.now().toString());
        report.put("total", total);
        report.put("answerableTotal", answerableTotal);
        report.put("answerableHit", answerableHit);
        report.put("answerRate", round4(answerRate));
        report.put("refusalTotal", refusalTotal);
        report.put("refusalCorrect", refusalCorrect);
        report.put("refusalRate", round4(refusalRate));
        report.put("passRate", round4(passRate));
        report.put("avgLatencyMs", round4(avgLatency));

        Map<String, Object> categoryReport = new LinkedHashMap<>();
        for (Map.Entry<String, int[]> entry : categoryStats.entrySet()) {
            Map<String, Object> stat = new LinkedHashMap<>();
            stat.put("total", entry.getValue()[0]);
            stat.put("pass", entry.getValue()[1]);
            stat.put("passRate", round4(entry.getValue()[0] == 0 ? 0 : (double) entry.getValue()[1] / entry.getValue()[0]));
            categoryReport.put(entry.getKey(), stat);
        }
        report.put("categoryStats", categoryReport);
        report.put("details", details);

        Path out = Path.of("target", "rag-eval-report.json");
        Files.createDirectories(out.getParent());
        Files.writeString(out, mapper.writerWithDefaultPrettyPrinter().writeValueAsString(report));

        System.out.println("===== RAG 评测汇总 =====");
        System.out.printf("题目总数: %d%n", total);
        System.out.printf("可回答题命中率: %d/%d = %.2f%%%n", answerableHit, answerableTotal, answerRate * 100);
        System.out.printf("拒答题正确率: %d/%d = %.2f%%%n", refusalCorrect, refusalTotal, refusalRate * 100);
        System.out.printf("总体通过率: %d/%d = %.2f%%%n", answerableHit + refusalCorrect, total, passRate * 100);
        System.out.printf("平均耗时: %.0f ms%n", avgLatency);
        for (Map.Entry<String, Object> entry : categoryReport.entrySet()) {
            System.out.println("分类统计: " + entry.getKey() + " -> " + entry.getValue());
        }
        System.out.println("报告文件: " + out.toAbsolutePath());
    }

    private double round4(double value) {
        return Math.round(value * 10000.0) / 10000.0;
    }
}
