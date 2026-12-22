-- 知识库切片表（第二周：关键词召回 / 混合检索）
-- 说明：
--   1. 切片 id 与 Redis 向量库中的 Document id 保持一致；
--   2. content + title 建 FULLTEXT 索引并使用 ngram 解析器，支持中文关键词召回；
--   3. MySQL 8 默认 ngram_token_size=2，无需额外配置；
--   4. 执行一次即可：mysql -u root -p xhzb < knowledge_chunk.sql

CREATE TABLE IF NOT EXISTS `knowledge_chunk` (
  `id` varchar(64) NOT NULL COMMENT '切片ID（与向量库文档ID一致）',
  `knowledge_id` bigint NOT NULL COMMENT '所属知识库ID',
  `chunk_index` int NOT NULL DEFAULT 0 COMMENT '切片在文档内的序号（从0开始）',
  `title` varchar(255) DEFAULT NULL COMMENT '知识标题',
  `category` int DEFAULT NULL COMMENT '知识分类',
  `source` varchar(512) DEFAULT NULL COMMENT '文档来源URL',
  `content` text NOT NULL COMMENT '切片文本',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_knowledge_id` (`knowledge_id`),
  FULLTEXT KEY `ft_content_title` (`content`, `title`) WITH PARSER ngram
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='知识库切片表（关键词召回）';
