package com.xhzb.test;

import com.aliyun.oss.OSS;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xhzb.nursing.job.AmqpClient;
import com.xhzb.nursing.tool.NursingQueryTools;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.ai.vectorstore.VectorStore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 业务工具评测（不调用大模型，直接校验工具返回结果）
 * <p>
 * 校验三个 Function Calling 工具：
 * 1. query_elder_tool：按姓名 / ID 查询老人档案，未命中时返回“未找到”；
 * 2. query_bed_tool：查询空闲床位数量与位置；
 * 3. query_nursing_plan_tool：按护理等级 / 计划名称查询护理计划及项目明细。
 * <p>
 * 运行前提：已执行 sql/xhzb.sql、sql/knowledge_chunk.sql（可选 sql/demo_data.sql 演示数据）。
 * 报告输出：xhzb-admin/target/tool-eval-report.json
 */
@SpringBootTest
public class ToolEvalTest {

    @Autowired
    private NursingQueryTools nursingQueryTools;

    /** 测试环境不连接华为云 IoTDA AMQP，避免启动阻塞 */
    @MockBean
    private AmqpClient amqpClient;

    /** 测试环境不初始化真实 OSS 客户端（避免凭据校验/网络请求） */
    @MockBean
    private OSS ossClient;

    /** 工具评测不涉及向量检索，mock 掉向量库避免启动时调用 embedding 接口 */
    @MockBean
    private VectorStore vectorStore;

    @Test
    public void runToolEval() throws Exception {
        List<Case> cases = List.of(
                new Case("query_elder_tool", "按姓名查询张阿姨", () -> nursingQueryTools.queryElder("张阿姨"),
                        List.of("张阿姨", "二级护理等级", "101-1")),
                new Case("query_elder_tool", "按姓名查询李大爷", () -> nursingQueryTools.queryElder("李大爷"),
                        List.of("李大爷", "三级护理等级")),
                new Case("query_elder_tool", "按ID查询王奶奶", () -> nursingQueryTools.queryElder("9003"),
                        List.of("王奶奶", "四级护理等级")),
                new Case("query_elder_tool", "查询不存在的老人", () -> nursingQueryTools.queryElder("不存在的人"),
                        List.of("未找到")),
                new Case("query_bed_tool", "查询空闲床位", () -> nursingQueryTools.queryFreeBeds(),
                        List.of("当前空闲床位共", "号床")),
                new Case("query_nursing_plan_tool", "按护理等级查询二级护理", () -> nursingQueryTools.queryNursingPlan("二级护理"),
                        List.of("二级护理等级", "护理计划", "包含项目")),
                new Case("query_nursing_plan_tool", "按计划名称查询特级护理计划", () -> nursingQueryTools.queryNursingPlan("特级护理计划"),
                        List.of("特级护理计划", "包含项目")),
                new Case("query_nursing_plan_tool", "查询不存在的护理等级", () -> nursingQueryTools.queryNursingPlan("不存在的等级"),
                        List.of("未找到"))
        );

        ObjectMapper mapper = new ObjectMapper();
        List<Map<String, Object>> details = new ArrayList<>();
        int passCount = 0;

        for (Case c : cases) {
            String result;
            String error = null;
            try {
                result = c.action.get();
            } catch (Exception e) {
                result = "";
                error = e.getClass().getSimpleName() + ": " + e.getMessage();
            }
            String finalResult = result == null ? "" : result;

            List<String> missing = new ArrayList<>();
            for (String keyword : c.expectedKeywords) {
                if (!finalResult.contains(keyword)) {
                    missing.add(keyword);
                }
            }
            boolean pass = error == null && missing.isEmpty();
            if (pass) {
                passCount++;
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("tool", c.tool);
            row.put("scenario", c.scenario);
            row.put("pass", pass);
            row.put("missingKeywords", missing);
            row.put("output", finalResult);
            row.put("error", error);
            details.add(row);

            System.out.printf("[%s] %s - %s%n", pass ? "PASS" : "FAIL", c.tool, c.scenario);
            if (!pass) {
                System.out.println("      缺失关键词: " + missing + " | 输出: " + finalResult);
            }
        }

        int total = cases.size();
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("timestamp", java.time.LocalDateTime.now().toString());
        report.put("total", total);
        report.put("pass", passCount);
        report.put("passRate", total == 0 ? 0 : Math.round((double) passCount / total * 10000.0) / 10000.0);
        report.put("details", details);

        Path out = Path.of("target", "tool-eval-report.json");
        Files.createDirectories(out.getParent());
        Files.writeString(out, mapper.writerWithDefaultPrettyPrinter().writeValueAsString(report));

        System.out.println("===== 工具评测汇总 =====");
        System.out.printf("通过率: %d/%d = %.2f%%%n", passCount, total, total == 0 ? 0 : (double) passCount / total * 100);
        System.out.println("报告文件: " + out.toAbsolutePath());
    }

    private static class Case {
        private final String tool;
        private final String scenario;
        private final ToolAction action;
        private final List<String> expectedKeywords;

        private Case(String tool, String scenario, ToolAction action, List<String> expectedKeywords) {
            this.tool = tool;
            this.scenario = scenario;
            this.action = action;
            this.expectedKeywords = expectedKeywords;
        }
    }

    @FunctionalInterface
    private interface ToolAction {
        String get();
    }
}
