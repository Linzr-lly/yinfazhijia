package com.xhzb.nursing.advisor;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.xhzb.nursing.constants.KnowledgeBaseConstants;
import com.xhzb.nursing.domain.vo.RagSourceVo;
import com.xhzb.nursing.service.IRagRetrievalService;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自定义 RAG Advisor
 * <p>
 * 替换默认 QuestionAnswerAdvisor，负责：
 * 1. 调用混合检索服务（向量 + 关键词 + RRF + 重排）；
 * 2. 把命中的片段按 [1][2] 编号拼入【参考资料】，便于回答标注引用；
 * 3. 把结构化来源写入请求上下文（rag_sources），供后续扩展引用展示。
 *
 * @author xhzb
 */
public class RagAdvisor implements BaseAdvisor {

    /** 请求上下文中存放检索来源的 key */
    public static final String SOURCES_CONTEXT_KEY = "rag_sources";

    private final IRagRetrievalService retrievalService;
    private final PromptTemplate promptTemplate;
    private final int order;

    public RagAdvisor(IRagRetrievalService retrievalService, String promptTemplate, int order) {
        this.retrievalService = retrievalService;
        this.promptTemplate = new PromptTemplate(promptTemplate);
        this.order = order;
    }

    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        String query = request.prompt().getUserMessage().getText();
        List<Document> documents = retrievalService.search(query);

        Map<String, Object> context = new HashMap<>(request.context());
        context.put(SOURCES_CONTEXT_KEY, RagSourceVo.fromDocuments(documents));

        String renderedPrompt = promptTemplate.render(Map.of(
                "query", query,
                "question_answer_context", formatDocuments(documents)));

        return request.mutate()
                .prompt(request.prompt().augmentUserMessage(renderedPrompt))
                .context(context)
                .build();
    }

    @Override
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        return response;
    }

    @Override
    public int getOrder() {
        return order;
    }

    /**
     * 将检索片段格式化为带编号的参考资料
     */
    private String formatDocuments(List<Document> documents) {
        if (CollUtil.isEmpty(documents)) {
            return "（无检索结果）";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < documents.size(); i++) {
            Document document = documents.get(i);
            Map<String, Object> metadata = document.getMetadata();

            builder.append("[").append(i + 1).append("] ");
            Object title = metadata.get(KnowledgeBaseConstants.META_TITLE);
            if (title != null && StrUtil.isNotBlank(title.toString())) {
                builder.append("《").append(title).append("》");
            }
            Object chunkIndex = metadata.get(KnowledgeBaseConstants.META_CHUNK_INDEX);
            if (chunkIndex != null) {
                builder.append("（片段 ").append(chunkIndex).append("）");
            }
            builder.append("\n").append(document.getText()).append("\n\n");
        }
        return builder.toString().trim();
    }
}
