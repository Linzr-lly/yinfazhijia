# 更新日志

本项目遵循语义化版本（主版本.次版本.修订号），每次迭代对应毕业设计的一周改造计划。

## [v0.3.0] - 2026-12-23

### 新增
- **Agent 化：Function Calling 业务工具（第三周）**
  - `query_elder_tool`：按姓名/ID 查询老人档案，返回性别、状态、当前护理等级、入住日期、床位；不返回手机号/身份证等敏感字段。
  - `query_bed_tool`：查询空闲床位总数与前 10 张位置（楼层/房间/床位号）。
  - `query_nursing_plan_tool`：按护理等级或计划名称查询护理计划，返回等级费用、包含项目、执行时间/周期/频次。
  - `SpringAIConfig` 将新工具注册到 `ChatClient.defaultTools`；System Prompt 增加“工具无结果时如实告知、不得编造”约束。
  - 新增 `sql/demo_data.sql`（3 位虚构老人 + 入住记录）与 `ToolEvalTest`（8 个用例，8/8 通过）。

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

- **v0.4.0（第四周）**：评测集扩充至 50–100 条、JMeter 压测（QPS / 首 token 延迟）、论文实验图表与答辩材料。
