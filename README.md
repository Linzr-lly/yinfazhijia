# 银发之家 · 基于 RAG 的养老护理知识问答系统

> 面向养老机构的智能知识问答与业务查询系统。在既有养老业务系统（若依 3.9.0 深度定制）之上，基于 Spring AI 设计实现可溯源、可量化的 RAG 问答模块：护理员用自然语言即可查询护理制度、服务规范，并可联动查询老人档案、床位、护理计划等业务数据。

本项目为本科毕业设计《基于 RAG 的养老护理知识问答系统设计与实现》的工程代码仓库。

## 核心特性

- **知识库工程化**：PDF 上传 → OSS → 解析切片（500 token）→ 先落库拿主键 → 切片注入 `knowledgeId / title / category / source / chunkIndex` 元数据 → 向量入库；删除按 `knowledgeId` 过滤清理，失败回滚，解决数据库与向量库一致性问题。
- **混合检索**：向量召回（Redis Stack，topK=20）+ 关键词召回（MySQL FULLTEXT ngram，topK=20）→ RRF 融合 → 规则重排（RRF 归一化 + 查询词覆盖率 + 向量相似度）→ topK=3。
- **可溯源问答**：自定义 `RagAdvisor` 按 `[1][2]` 编号注入参考资料，Prompt 约束“仅依据资料回答、无依据拒答”；回答下方展示可展开的参考资料原文片段。
- **业务工具（Function Calling）**：`find_project_tool`（护理项目）、`query_elder_tool`（老人档案/护理等级）、`query_bed_tool`（空闲床位）、`query_nursing_plan_tool`（护理计划明细），模型自动判断调用。
- **评测体系**：自建评测集（制度问答 / 业务查询 / 拒答），提供答案评测、检索消融评测（纯向量 vs 纯关键词 vs 混合检索）与工具评测。

## 技术栈

| 层次 | 技术 |
|---|---|
| 后端 | Spring Boot 3.5.0、JDK 17、Spring AI 1.1.8、MyBatis-Plus、Spring Security + JWT、Maven 多模块 |
| 数据 | MySQL 8（业务 + FULLTEXT ngram 切片表）、Redis 6379（业务缓存）、Redis Stack 6378（向量库） |
| 大模型 | 阿里云百炼 OpenAI 兼容模式（qwen 对话 + text-embedding） |
| 前端（后台） | Vue 3.4、Element Plus、Vite 5、Pinia、SSE 流式渲染 |
| 前端（门户） | Vite 6、React 19、TypeScript、Tailwind CSS 4、Motion、自托管中文字体子集（纯静态） |
| 工程 | Docker（隔离网络 `xhzb-net`）、Git |

## 仓库结构

```
.
├── README.md
├── CHANGELOG.md
└── 银发之家/
    ├── news/
    │   ├── yfzj/                 # 后端（多模块 Maven 工程）
    │   │   ├── xhzb-admin/       # 启动模块 + 配置 + 评测测试
    │   │   ├── xhzb-nursing-platform/  # 核心业务 + RAG 模块
    │   │   └── sql/              # 数据库脚本（xhzb.sql、knowledge_chunk.sql）
    │   ├── yfzj_ui/              # 后台前端（Vue3 + Vite + Element Plus）
    │   └── yfzj_portal/          # 独立养老社区门户（React 19 + Vite 6 + Tailwind 4，纯静态）
    ├── 毕设交付/                  # 开题报告、每周改造说明、前端效果截图、本地环境说明
    └── 校招项目交付/              # 简历版 README、四周落地清单
```

## 快速开始

### 1. 环境要求

- JDK 17、Maven 3.9+
- Node.js 18+（前端）
- MySQL 8.0（需开启 ngram 支持，MySQL 8 默认 `ngram_token_size=2`）
- Redis 6379（业务缓存，需密码）
- Redis Stack（向量库，默认 6378，含 RediSearch + RedisJSON）

### 2. 初始化数据库

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS xhzb DEFAULT CHARSET utf8mb4;"
mysql -u root -p xhzb < 银发之家/news/yfzj/sql/xhzb.sql
mysql -u root -p xhzb < 银发之家/news/yfzj/sql/knowledge_chunk.sql
# 可选：演示/评测用虚构老人与入住数据（张阿姨、李大爷、王奶奶）
mysql -u root -p xhzb < 银发之家/news/yfzj/sql/demo_data.sql
```

### 3. 配置环境变量

`application-dev.yml` 中不包含任何明文密钥，启动前需设置：

| 变量 | 说明 |
|---|---|
| `DB_PASSWORD` | MySQL 密码 |
| `REDIS_PASSWORD` | 业务 Redis 密码 |
| `OPENAI_API_KEY` | 阿里云百炼 API Key |
| `TOKEN_SECRET` | JWT 令牌密钥 |
| `WECHAT_SECRET` | 微信小程序 secret |
| `OSS_ACCESS_KEY_ID` / `OSS_ACCESS_KEY_SECRET` | 阿里云 OSS |
| `HUAWEICLOUD_AK` / `HUAWEICLOUD_SK` | 华为云 AK/SK |
| `HUAWEICLOUD_AMQP_ACCESS_KEY` / `HUAWEICLOUD_AMQP_ACCESS_CODE` | 华为云 IoTDA AMQP |

数据源地址、向量库地址在 `xhzb-admin/src/main/resources/application-dev.yml` 中配置（`xhzb.vector-store.*`、`xhzb.rag.*`）。

### 4. 启动

```bash
# 后端
cd 银发之家/news/yfzj
mvn -DskipTests clean package
java -jar xhzb-admin/target/xhzb-admin.jar

# 后台前端
cd 银发之家/news/yfzj_ui
npm install
npm run dev

# 独立养老社区门户（纯静态，无需后端）
cd 银发之家/news/yfzj_portal
npm install
npm run dev          # 或 npm run build 后发布 dist/
```

首次启动会自动创建向量索引 `xhzb-kb-index`；若修改过索引字段定义，需先在 Redis 6378 执行 `FT.DROPINDEX xhzb-kb-index DD` 再重启，并重新上传知识文档。

### 5. 评测

| 测试类 | 作用 | 报告 |
|---|---|---|
| `RagEvalTest` | 调完整 RAG + 工具链路，统计答案命中率、拒答率、平均耗时 | `xhzb-admin/target/rag-eval-report.json` |
| `RetrievalEvalTest` | 不调大模型，对比纯向量 / 纯关键词 / 混合检索命中率@3 | `xhzb-admin/target/retrieval-eval-report.json` |
| `ToolEvalTest` | 不调大模型，校验老人/床位/护理计划三个工具返回 | `xhzb-admin/target/tool-eval-report.json` |

评测集位于 `xhzb-admin/src/test/resources/eval/rag_eval_questions.json`（**v2，60 条**：制度问答 36 / 业务查询 12 / 拒答 12），请按实际上传文档校准关键词。

**压测**（流式接口 QPS / 首 token 延迟）：

```bash
python 银发之家/毕设交付/压测/load_test.py --base-url http://localhost:8080 --token <登录token> --concurrency 5 --total 20
```

**示例知识库**：`银发之家/毕设交付/示例知识库/银发之家养老护理制度手册.pdf`，上传后可直接用于演示与端到端评测。

## 文档

- [开题报告](银发之家/毕设交付/开题报告.md)
- [第一周改造说明（知识库工程化）](银发之家/毕设交付/第一周改造说明.md)
- [第二周改造说明（混合检索 + 引用溯源）](银发之家/毕设交付/第二周改造说明.md)
- [本地环境说明](银发之家/毕设交付/本地环境说明.md)
- [第三周改造说明（Function Calling 业务工具）](银发之家/毕设交付/第三周改造说明.md)
- [第四周改造说明（评测、压测与答辩材料）](银发之家/毕设交付/第四周改造说明.md)
- [论文实验与图表（数据填写指南）](银发之家/毕设交付/论文实验与图表.md)
- [答辩提纲与讲稿](银发之家/毕设交付/答辩提纲与讲稿.md)
- [前端设计改造说明（VibeFather 门户 + 后台视觉统一）](银发之家/毕设交付/前端设计改造说明.md)
- [前端效果截图（15 张）](银发之家/毕设交付/前端效果截图/)

## 版本规划

| 版本 | 主题 | 状态 |
|---|---|---|
| v0.2.0 | 知识库工程化 + 混合检索 + 引用溯源 | ✅ 已完成 |
| v0.3.0 | Agent 化：Function Calling 业务工具扩展 | ✅ 已完成 |
| v0.4.0 | 评测集 v2、示例知识库、压测脚本、论文与答辩材料 | ✅ 已完成 |
| v0.4.1 | 真实 API 全量实测、实验数据归档与问题修复 | ✅ 已完成 |
| v0.4.2 | 仓库目录更名（星海智伴→银发之家，xhzb→yfzj） | ✅ 已完成 |
| v0.4.3 | 前后端联调修复（OSS 无凭证启动降级） | ✅ 已完成 |
| v0.5.0 | 前端设计改造：VibeFather 独立门户 + 后台设计系统统一 | ✅ 已完成 |

## 说明

- 项目基于 RuoYi-Vue 3.9.0 二次开发，遵循原项目 MIT 协议；业务系统骨架来自原项目，AI 问答模块的设计与实现为本文增量工作。
- 独立门户基于 VibeFather 模板 `senior-living-community-website` 构建，模板遵循 CC BY-NC 4.0（非商业使用），仅用于毕业设计演示；素材许可见 `银发之家/news/yfzj_portal/ASSETS.md`。
- 仓库中的 SQL 数据为课程/测试数据，不包含真实老人个人信息。
