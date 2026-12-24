# 更新日志

本项目遵循语义化版本（主版本.次版本.修订号），每次迭代对应毕业设计的一周改造计划。

## [v0.5.0] - 2026-12-24

### 新增（前端设计改造，基于 VibeFather「养老社区网站」模板）
- **独立养老社区门户** `银发之家/news/yfzj_portal/`：Vite 6 + React 19 + TypeScript + Tailwind CSS 4 + Motion + lucide-react，纯静态构建（2.7 MB、无外链 CDN、无后端依赖）。
  - 11 个版块：吸顶页头/Hero、承诺横幅与欢迎引导、照护方案（键盘 Tab + 对比表）、生活相册（筛选 + 灯箱）、社区餐饮（菜单切换 + 打印）、居住户型（原创 SVG 平面图 + 打印）、长者心声与 FAQ、预约参观表单（校验 + localStorage 草稿 + 诚实提示）、页脚（按要求移除署名）。
  - 变量替换：银发之家 / 中国·杭州 / 0571-8888-6100 / 青溪路 18 号；中文 Noto Serif/Sans SC 按站内实际字形子集化自托管；无障碍（跳转链接、44×44 点击区、大字号模式、焦点陷阱、reduced-motion）；1440×900 与 390×844 双端实测 0 控制台报错。
- **后台设计系统统一** `银发之家/news/yfzj_ui/`：新增 `yfzj-theme.scss`（Element Plus 令牌覆盖 + 中文子集字体）、原创品牌标识 `logo-yfzj.svg`/`logo-mark.svg`、庭院登录背景；统一图表配色、图标降饱和、侧边栏常青化。仅改视觉层，业务逻辑与接口未动。
- 归档 15 张前后端效果截图到 `银发之家/毕设交付/前端效果截图/`，新增 `前端设计改造说明.md`；SQL 种子与菜单名「星海智询」统一为「银发智询」。

### 许可
- 门户模板遵循 CC BY-NC 4.0（非商业使用），署名行按用户要求移除；素材与字体许可详见 `yfzj_portal/ASSETS.md`。

## [v0.4.3] - 2026-12-24

### 修复
- `OssAliyunAutoConfig`：无 OSS 凭证（空/`dummy`）时跳过 Bucket 初始化检查并将异常降级为 WARN，解决后端在无云凭证环境下启动失败，完成前后端全链路联调与小智 RAG 问答验证。

## [v0.4.2] - 2026-12-24

### 变更
- 仓库目录更名：`星海智伴` → `银发之家`、`news/xhzb` → `news/yfzj`、`news/xhzb_ui` → `news/yfzj_ui`，并保留备份压缩包与 git tag。

## [v0.4.1] - 2026-12-23

### 实测与修复
- 使用真实百炼 API 完成全量实测并归档报告到 `毕设交付/实验报告/`：
  - `RetrievalEvalTest`：36/36（纯向量 / 关键词 / 混合均 100%，小语料天花板效应已注明）；
  - `RagEvalTest`：首轮 57/60，修复 Prompt 冲突与关键词口径后 60/60，平均耗时 4379 ms；
  - `ToolEvalTest`：8/8；
  - 压测（并发 1/5/10，各 10 请求）：成功率 100%，QPS 0.173 / 0.670 / 1.204，TTFT 平均约 4.8–5.3 s。
- 修复 PDFBox 版本不兼容：`pdfbox.version` 2.0.24 → 3.0.7，`PDFUtil` 改用 `Loader.loadPDF`。
- 修复 `/ai/chat` 流式与非流式映射冲突：非流式接口迁移到 `/ai/chat/sync`。
- 调整 System Prompt / RAG 模板：业务数据问题优先调用工具，参考资料为空不再直接拒答。
- `AmqpClient` 增加 `xhzb.amqp.enabled` 开关，`application-dev.yml` 默认关闭本地 IoTDA AMQP。
- 新增 `IngestSampleKnowledgeTest`（本地示例 PDF 直接入库），评测测试 mock OSS/AMQP 以便无云凭证运行。
- 更新 `论文实验与图表.md` 回填真实数据与问题分析。

## [v0.4.0] - 2026-12-23

### 新增
- **评测集 v2**：从 20 条扩充至 60 条（制度问答 36 / 业务查询 12 / 拒答 12），业务题增加 `expectedTool` 字段；`RagEvalTest` 增加分类统计，`RetrievalEvalTest` 聚焦制度问答 36 条。
- **示例知识库**：`毕设交付/示例知识库/银发之家养老护理制度手册.pdf`（11 章 30 条虚构制度，与评测集关键词对齐），上传即可演示与评测。
- **压测脚本**：`毕设交付/压测/load_test.py`（纯标准库，流式读取统计 QPS、成功率、TTFT P50/P95/P99、总耗时）。
- **论文与答辩材料**：`论文实验与图表.md`（实验设计、指标定义、表格模板、图表清单、复现步骤）与 `答辩提纲与讲稿.md`（PPT 结构、3/10 分钟讲稿、演示脚本、12 个高频问答）。

### 文档
- 新增 `第四周改造说明.md`，README 更新评测/压测说明、文档链接与版本规划。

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

## 后续可选项

- 在真实 API Key 环境下完成 `RetrievalEvalTest` / `RagEvalTest` / `load_test.py` 实测并回填实验表格；
- 可选增强：DashScope `gte-rerank` 模型替换规则重排、Query 改写、语义缓存、评测结果自动绘图脚本。
