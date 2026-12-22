# 银发之家 · 智能养老知识助手

> 面向养老机构的 RAG 智能问答系统。护理员用自然语言即可查询护理制度、服务项目与老人档案，系统基于企业知识库检索生成**有依据、可溯源**的回答。

---

## 0. 简历上怎么写（先背这一句）

> **基于 Spring AI 独立设计实现养老知识库 RAG 问答模块**：完成 PDF 文档解析、语义切片、向量化入库与检索增强问答；通过元数据注入、混合检索与重排序将检索命中率从 XX% 提升至 XX%；扩展 Function Calling 使模型可查询业务库，并构建评测集实现效果可量化。

⚠️ 不要写"从零搭建若依项目"——面试官一眼看穿。写**你在原系统之上的增量设计与优化**。

---

## 1. 技术栈

| 层次 | 技术 |
|------|------|
| 后端 | Spring Boot 3.5.0、JDK 17、Spring AI 1.1.8、Spring Security + JWT |
| 数据 | MySQL 8、MyBatis-Plus、Redis（业务缓存 + Redis Stack 向量库） |
| 大模型 | 阿里云百炼 OpenAI 兼容模式（qwen 对话 + text-embedding 向量） |
| 前端 | Vue 3.4、Element Plus、Vite 5、Pinia、SSE 流式渲染 |
| 工程化 | Maven 多模块、Docker、Jenkins 流水线 |

---

## 2. 原项目已有什么 vs 我做了什么

**原项目已有（不要算作你的贡献，但要能讲清楚链路）**：
- 知识库上传 PDF → OSS → `PagePdfDocumentReader` 解析 → `TokenTextSplitter` 切片 → `vectorStore.add()`
- `ChatClient` 挂载 `QuestionAnswerAdvisor`（threshold 0.7 / topK 3）+ `RedisChatMemory` 多轮会话
- 一个 `find_project_tool` 的 Function Calling

**我的增量（这才是简历主体）**：

| # | 增量 | 解决的真实问题 |
|---|------|---------------|
| 1 | 切片元数据化 + 先落库后入库 | 原代码新增时 `id` 为 null 就写向量，切片无任何来源信息，无法按文档过滤 |
| 2 | 引用溯源 | 回答不知道出处，用户无法核对，幻觉无法定位 |
| 3 | 混合检索 + Rerank | 纯向量对编号、专有名词、缩写召回差 |
| 4 | Agent 工具扩展 | 模型只能查护理项目，查不了老人档案、床位、 PLAN |
| 5 | 离线评测集 | 没有量化指标，优化全凭感觉，面试无法举证 |

---

## 3. RAG 链路（面试时画这张图）

```
用户提问
   │
   ├─ 意图识别 → 是否需要检索知识库 / 是否调用业务工具
   │
   ▼
[检索阶段]  Query 改写 → 向量召回(topK=20) + 关键词召回 → RRF 融合 → Rerank 重排(topK=3)
   │
   ▼
[增强阶段]  命中片段 + metadata(标题/分类/来源) 注入 System Prompt（含"无依据则拒答"约束）
   │
   ▼
[生成阶段]  ChatClient 流式输出 (SSE) → 前端逐字渲染
   │
   ▼
[溯源阶段]  回答末尾附 [1][2] 引用 → 点击展开原文片段与文档标题
```

---

## 4. 四个技术亮点（问题 → 方案 → 效果）

### 亮点 1：切片元数据化 + 索引一致性修复

**问题**：原 `insertKnowledgeBase` 先 `vectorStore.add(documents)` 再 `save(knowledgeBase)`，新增时 `id` 还是 null；切片里没有任何来源信息；删除时把 docId 列表塞进 `remark` 字段，删除和向量库容易不一致。

**方案**：
1. 调整顺序为"先落库拿 id，再切片入库"，保证两者用同一个 id；
2. 每个 `Document` 注入 `knowledgeId / title / category / source` 元数据；
3. 删除改用 `filterExpression` 按 knowledgeId 批量删除向量，去掉 `remark` 的 hack。

**效果**：删除一致性 bug 归零；为按文档过滤检索和引用溯源打下基础。

### 亮点 2：混合检索 + Rerank 重排

**问题**：纯向量检索对"编号、缩写、专有名词"召回差，比如搜"α-酮酸"或制度编号经常召回无关片段。

**方案**：向量召回（topK=20）+ 关键词召回（Redis 元数据过滤 / 简单 BM25），用 RRF（倒数排序融合）合并，再送入 Rerank 模型重排取 topK=3。

**效果**：评测集召回率从 XX% → XX%（自己跑数据填）。

### 亮点 3：可溯源回答，抑制幻觉

**问题**：模型可能脱离检索内容自由发挥，用户无法验证。

**方案**：
1. System Prompt 强约束"仅依据提供的片段回答，无依据回答'知识库中未找到'"；
2. 每个片段带 metadata，回答时返回 `sources[]`（标题、分类、原文片段）；
3. 前端支持点击引用展开原文。

**效果**：可追溯回答占比 100%，人工抽检幻觉率从 XX% → XX%。

### 亮点 4：Function Calling 让模型查真实业务数据

**问题**：知识库只能回答"制度是什么"，回答不了"张阿姨的护理等级是什么"。

**方案**：扩展 Tool 层，注册 `queryElderTool`、`queryBedTool`、`queryNursingPlanTool`，模型自动判断调用，把结构化数据拼入回答。

**效果**：覆盖 XX 类业务查询，人工问答正确率 XX%。

---

## 5. 性能指标（压测后填真实数字，别编）

| 指标 | 优化前 | 优化后 | 测量方式 |
|------|--------|--------|---------|
| 检索召回率@3 | __% | __% | 自建评测集 50 条 |
| 答案正确率 | __% | __% | 人工盲评 |
| 首 token 延迟 | __ms | __ms | SSE 打点 |
| 知识库入库耗时(10页PDF) | __s | __s | 接口计时 |
| 并发 QPS | __ | __ | JMeter |

---

## 6. 面试高频问题（提前准备）

1. **为什么用 Redis 当向量库，不用 Milvus？** → 项目规模小（万级片段）、复用现有 Redis Stack、运维成本低；数据量上千万再迁移。
2. **chunk size 为什么 500 token？重叠怎么设？** → 护理制度条目短，500 能保证单条完整；重叠 50-100 防止跨块语义断裂；太大引入噪声，太小丢上下文。
3. **相似度阈值 0.7 怎么定的？** → 拿评测集画 threshold-召回/精确曲线，取 F1 最高点；不同分类可配不同阈值。
4. **怎么降低幻觉？** → Prompt 约束 + 强制引用 + 无命中拒答 + Rerank 提高输入质量，四层叠加。
5. **向量检索的缺陷怎么补？** → 混合检索补专有名词，Rerank 补语义精度，Query 改写补口语化提问。
6. **多轮对话上下文怎么管理？** → `RedisChatMemory` 按 conversationId 存 List，设置最大轮数与 TTL，超长摘要压缩。
7. **知识库更新后向量怎么同步？** → 先落库拿 id → 切片入库；删除按 knowledgeId 过滤删除，保证幂等。
8. **流式输出怎么实现的？** → `Flux<String>` + SSE，`produces="text/html;charset=utf-8"`，前端 EventSource 逐字渲染。

---

## 7. 项目目录（改造涉及）

```
xhzb-nursing-platform/src/main/java/com/xhzb/nursing/
├── config/SpringAIConfig.java          # ChatClient、VectorStore、Advisor 配置
├── controller/
│   ├── ChatController.java             # /ai/chat 流式问答
│   ├── ChatHistoryController.java      # 会话历史
│   └── KnowledgeBaseController.java    # 知识库 CRUD + PDF 上传
├── memory/RedisChatMemory.java         # 自定义会话记忆
├── tool/                               # Function Calling 工具（重点扩展）
│   └── NursingProjectTool.java
├── service/impl/KnowledgeBaseServiceImpl.java  # 解析/切片/入库（重点改造）
└── constants/SystemConstants.java      # System Prompt（重点改造）
```
