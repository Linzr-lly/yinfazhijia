package com.xhzb.nursing.config;

import com.xhzb.nursing.advisor.RagAdvisor;
import com.xhzb.nursing.constants.KnowledgeBaseConstants;
import com.xhzb.nursing.constants.SystemConstants;
import com.xhzb.nursing.service.IRagRetrievalService;
import com.xhzb.nursing.tool.NursingProjectTool;
import com.xhzb.nursing.tool.NursingQueryTools;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.JedisPooled;

@Configuration
public class SpringAIConfig {

    /**
     * RAG 检索增强提示词模板：把混合检索命中的片段按 [1][2] 编号作为【参考资料】注入用户消息，
     * 并明确要求“无依据则拒答 + 标注引用编号”，配合 System Prompt 降低幻觉。
     */
    private static final String RAG_PROMPT_TEMPLATE = """
            请仅依据下面的【参考资料】回答知识性问题，禁止编造或使用资料之外的知识。
            如果【参考资料】为空、与问题无关或不足以回答：若问题涉及老人档案、床位、护理项目、护理等级与费用、护理计划等业务数据，仍必须调用工具查询真实数据，不受参考资料为空的影响；只有在参考资料与工具均无法回答时，才回复“知识库中未找到相关内容，建议联系管理员”。
            引用参考资料时，请在对应结论后标注片段编号，例如 [1]、[2]；不得标注不存在的编号。

            【参考资料】
            {question_answer_context}

            【用户问题】
            {query}
            """;

    /**
     * 创建并返回一个ChatClient的Spring Bean实例。
     * @param openAiChatModel
     * @return
     */
    @Bean
    public ChatClient chatClient(OpenAiChatModel openAiChatModel, NursingProjectTool nursingProjectTool,
                                 NursingQueryTools nursingQueryTools, ChatMemory chatMemory,
                                 IRagRetrievalService ragRetrievalService) {
        return ChatClient
                .builder(openAiChatModel)
                .defaultTools(nursingProjectTool, nursingQueryTools)
                .defaultSystem(SystemConstants.prompt)
                .defaultAdvisors(new SimpleLoggerAdvisor(), MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        // 自定义 RAG Advisor：混合检索（向量 + 关键词 + RRF + 重排）并注入带编号的参考资料
                        new RagAdvisor(ragRetrievalService, RAG_PROMPT_TEMPLATE, 0))
                .build();
    }
    @Bean
    public VectorStore redisVectorStore(OpenAiEmbeddingModel openAiEmbeddingModel,
                                        @Value("${xhzb.vector-store.host:192.168.100.168}") String host,
                                        @Value("${xhzb.vector-store.port:6378}") int port) {
        // 向量库独立redis地址，不和业务redis共用
        JedisPooled jedisPooled = new JedisPooled(host, port);
        return RedisVectorStore.builder(jedisPooled, openAiEmbeddingModel)
                .indexName("xhzb-kb-index") // 向量索引名称（改造后使用独立索引，旧索引 spring-ai-index 不再使用）
                .prefix("kb:") // 向量 key 前缀（与旧数据 doc: 隔离，避免旧切片混入新索引）
                // 声明需要参与过滤/检索/溯源展示的元数据字段：
                // knowledgeId、category、source 用 tag 类型，chunkIndex 用 numeric 类型，title 用 text 类型
                .metadataFields(
                        RedisVectorStore.MetadataField.tag(KnowledgeBaseConstants.META_KNOWLEDGE_ID),
                        RedisVectorStore.MetadataField.tag(KnowledgeBaseConstants.META_CATEGORY),
                        RedisVectorStore.MetadataField.tag(KnowledgeBaseConstants.META_SOURCE),
                        RedisVectorStore.MetadataField.numeric(KnowledgeBaseConstants.META_CHUNK_INDEX),
                        RedisVectorStore.MetadataField.text(KnowledgeBaseConstants.META_TITLE)
                )
                .initializeSchema(true) //应用启动自动创建索引，首次启动true；生产关闭自动建索引false
                .build();
    }
    /**
     * 构建AI健康评估的对话实例 - chatClientDeepseekHealth
     * @param openAiChatModel
     * @return
     */
    @Bean
    public ChatClient chatClientDeepseekHealth(OpenAiChatModel openAiChatModel) {
        return ChatClient.builder(openAiChatModel)
                .defaultSystem("你是一个健康评估专家，专门用来评估老人的健康情况")
                .build();
    }
}