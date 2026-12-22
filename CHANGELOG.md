# 更新日志

本项目遵循语义化版本（主版本.次版本.修订号），每次迭代对应毕业设计的一周改造计划。

## [v0.2.0] - 2026-12-22

### 新增
- **知识库工程化（第一周）**
  - 入库顺序修复：先落库拿自增 id，再解析切片写入向量库，失败回滚数据库记录。
  - 切片元数据：`knowledgeId / title / category / source / chunkIndex`，Redis 索引声明对应字段。
  - 删除逻辑：按 `knowledgeId` 过滤删除向量，兼容清理旧 remark 数据；单条删除复用批量逻辑。
  - 新增 `knowledge_chunk` 表（MySQL FULLTEXT ngram），入库/删除与向量库同步。
  - System Prompt 与 RAG 模板增加“仅依据参考资料、无依据拒答”约束。
  - 评测集 v1（20 条）与 `RagEvalTest` 跑批工具。
- **混合检索与引用溯源（第二周）**
  - `RagRetrievalServiceImpl`：向量召回 + 关键词召回 + RRF 融合 + 规则重排。
  - `RagAdvisor`：替换默认 `QuestionAnswerAdvisor`，按 `[1][2]` 编号注入参考资料。
  - `GET /ai/retrieve` 返回结构化来源；前端回答下方展示可展开的参考资料。
  - `RetrievalEvalTest`：纯向量 / 纯关键词 / 混合检索命中率@3 对比。

### 变更
- 项目更名：星海智伴 → **银发之家**（前端标题、后端接口文档、启动日志、Prompt、文档）。
- 所有环境配置中的明文密钥（DB / Redis / OSS / 华为云 / Token / 微信）改为环境变量。
- 修复既有编译错误：`AlertRuleServiceImpl`（BigDecimal 比较、TimeUnit 导入）、`IAlertDataService.saveBatch`。

### 环境
- 虚拟机新增隔离容器：`xhzb-mysql`（3307）、`xhzb-redis`（Redis Stack，6378），独立网络 `xhzb-net`，不与其他项目容器混用。
- `application-dev.yml` 数据源切换到 3307；新增 `xhzb.rag.*` 检索参数。

## 后续计划

- **v0.3.0（第三周）**：Agent 化 —— 扩展 Function Calling 工具（老人档案/护理等级、空床位、护理计划），补充工具调用成功率评测。
- **v0.4.0（第四周）**：评测集扩充至 50–100 条、JMeter 压测（QPS / 首 token 延迟）、论文实验图表与答辩材料。
