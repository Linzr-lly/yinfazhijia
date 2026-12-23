package com.xhzb.nursing.constants;

/**
 * 知识库向量切片元数据常量
 * <p>
 * 切片入库时统一写入这些元数据，用于：
 * 1. 按知识库过滤删除向量（knowledgeId）
 * 2. 按分类过滤检索（category）
 * 3. 回答引用溯源（title / source / chunkIndex）
 * <p>
 * 注意：knowledgeId、category 在 RedisVectorStore 中声明为 tag 字段，
 * 值统一使用字符串，过滤表达式写法示例：knowledgeId == '1'
 *
 * @author xhzb
 */
public final class KnowledgeBaseConstants {

    /** 所属知识库主键（字符串形式） */
    public static final String META_KNOWLEDGE_ID = "knowledgeId";

    /** 知识标题 */
    public static final String META_TITLE = "title";

    /** 知识分类（字符串形式） */
    public static final String META_CATEGORY = "category";

    /** 文档来源地址 */
    public static final String META_SOURCE = "source";

    /** 切片在文档内的序号，从 0 开始 */
    public static final String META_CHUNK_INDEX = "chunkIndex";

    private KnowledgeBaseConstants() {
    }
}
