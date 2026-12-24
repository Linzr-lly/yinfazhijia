<p align="center">
  <img src="docs/banner.svg" alt="银发之家 · 基于 RAG 的养老护理知识问答系统" width="100%"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.0-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 3.5.0"/>
  <img src="https://img.shields.io/badge/Spring%20AI-1.1.8-6DB33F" alt="Spring AI 1.1.8"/>
  <img src="https://img.shields.io/badge/Vue-3.4-42B883?logo=vuedotjs&logoColor=white" alt="Vue 3.4"/>
  <img src="https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black" alt="React 19"/>
  <img src="https://img.shields.io/badge/Tailwind%20CSS-4-06B6D4?logo=tailwindcss&logoColor=white" alt="Tailwind CSS 4"/>
  <img src="https://img.shields.io/badge/license-MIT%20%2B%20CC%20BY--NC%204.0-blue" alt="License"/>
</p>

<p align="center">
  <strong>面向养老机构的智能知识问答与业务查询系统</strong> · 本科毕业设计《基于 RAG 的养老护理知识问答系统设计与实现》
</p>

> 在既有养老业务系统（若依 3.9.0 深度定制）之上，基于 Spring AI 设计实现**可溯源、可量化**的 RAG 问答模块：护理员用自然语言即可查询护理制度、服务规范，并可联动查询老人档案、床位、护理计划等业务数据；同时提供一套独立养老社区门户与设计系统统一的后台界面。

---

## 目录

- [✨ 核心亮点](#-核心亮点)
- [🖥️ 界面展示](#️-界面展示)
- [🎬 演示过程](#-演示过程)
- [🏗️ 系统架构](#️-系统架构)
- [🧩 技术栈](#-技术栈)
- [📊 实测结果](#-实测结果)
- [🚀 快速开始](#-快速开始)
- [📁 仓库结构](#-仓库结构)
- [📚 文档](#-文档)
- [🗺️ 版本规划](#️-版本规划)
- [📄 说明与许可](#-说明与许可)

---

## ✨ 核心亮点

| 能力 | 说明 |
|---|---|
| **知识库工程化** | PDF 上传 → OSS → 解析切片（500 token）→ 先落库拿主键 → 切片注入 `knowledgeId / title / category / source / chunkIndex` 元数据 → 向量入库；删除按 `knowledgeId` 过滤清理，失败回滚，解决数据库与向量库一致性问题 |
| **混合检索** | 向量召回（Redis Stack，topK=20）+ 关键词召回（MySQL FULLTEXT ngram，topK=20）→ RRF 融合 → 规则重排（RRF 归一化 + 查询词覆盖率 + 向量相似度）→ topK=3 |
| **可溯源问答** | 自定义 `RagAdvisor` 按 `[1][2]` 编号注入参考资料，Prompt 约束"仅依据资料回答、无依据拒答"；回答下方展示可展开的参考资料原文片段 |
| **业务工具（Function Calling）** | `query_elder_tool`（老人档案/护理等级）、`query_bed_tool`（空闲床位）、`query_nursing_plan_tool`（护理计划明细）、`find_project_tool`（护理项目），模型自动判断调用 |
| **评测体系** | 自建 60 条评测集（制度问答 / 业务查询 / 拒答），提供答案评测、检索消融评测、工具评测与流式压测 |
| **双前端交付** | 独立养老社区门户（React 19 + Tailwind 4，纯静态）+ 设计系统统一的 Vue 3 后台，共享常青/象牙/陶土视觉语言 |

---

## 🖥️ 界面展示

### 养老社区门户（独立静态站）

面向长者及家属的社区展示与预约门户，包含首屏、照护方案、生活相册、社区餐饮、居住户型、长者心声、FAQ 与预约参观，支持大字号模式与移动端适配。

<p align="center">
  <img src="docs/images/portal-hero.png" alt="门户首屏" width="49%"/>
  <img src="docs/images/portal-care.png" alt="照护方案与对比表" width="49%"/>
</p>
<p align="center">
  <img src="docs/images/portal-gallery.png" alt="生活相册" width="49%"/>
  <img src="docs/images/portal-dining.png" alt="社区餐饮与本周菜单" width="49%"/>
</p>
<p align="center">
  <img src="docs/images/portal-floorplan.png" alt="居住户型平面图" width="49%"/>
  <img src="docs/images/portal-tour.png" alt="预约参观表单" width="49%"/>
</p>
<p align="center">
  <img src="docs/images/portal-mobile.png" alt="移动端首屏" width="24%"/>
  <img src="docs/images/portal-large-text.png" alt="大字号模式" width="49%"/>
</p>

<details>
<summary>点击展开更多门户界面（页脚 / 移动端菜单 / 移动端照护 / 页脚无署名）</summary>

<p align="center">
  <img src="银发之家/毕设交付/前端效果截图/07-门户-页脚(无署名).png" alt="门户页脚" width="49%"/>
  <img src="银发之家/毕设交付/前端效果截图/10-门户-移动端菜单.png" alt="移动端菜单" width="24%"/>
  <img src="银发之家/毕设交付/前端效果截图/11-门户-移动端照护.png" alt="移动端照护" width="24%"/>
</p>

</details>

### 养老业务后台（Vue 3 + Element Plus）

统一的常青侧边栏、纸白卡片、暖色表格与图表配色，保留全部业务功能。

<p align="center">
  <img src="docs/images/admin-login.png" alt="后台登录页" width="49%"/>
  <img src="docs/images/admin-dashboard.png" alt="后台首页仪表盘" width="49%"/>
</p>

---

## 🎬 演示过程

下面按答辩演示脚本还原完整问答链路，每一步均为真实运行截图（使用示例知识库 `银发之家养老护理制度手册.pdf`）。

### ① 登录与首页

进入后台登录页（默认账号 `admin`），登录后首页展示老人数量、床位数量、服务笔数、员工数量与收入金额等数据概览与趋势图。

<p align="center">
  <img src="docs/images/admin-dashboard.png" alt="后台首页" width="70%"/>
</p>

### ② 知识库管理

在「银发智询 → 知识库」上传示例 PDF，新增知识库条目（标题、分类、状态、优先级），后台完成解析切片与向量入库。

<p align="center">
  <img src="docs/images/demo-knowledge-base.png" alt="知识库列表" width="70%"/>
</p>

### ③ 制度问答 · 带引用溯源

> **问**：老人发生噎食时应该怎么急救？

回答按 `[1]` 编号给出急救步骤；下方「参考资料」可点击展开原文片段，逐条核对回答依据，抑制幻觉。

<p align="center">
  <img src="docs/images/demo-rag-citation.png" alt="制度问答与引用溯源" width="78%"/>
</p>

### ④ 业务数据查询 · Function Calling

> **问**：现在还有多少张空闲床位？

模型自动调用 `query_bed_tool`，返回实时空闲床位数（81 张）与部分楼层房间位置，从"答制度"扩展到"查数据"。

<p align="center">
  <img src="docs/images/demo-tool-calling.png" alt="业务工具调用" width="78%"/>
</p>

### ⑤ 越界问题 · 正确拒答

> **问**：今天北京的天气怎么样？

知识库无相关内容且无需调用业务工具，回答"知识库中未找到相关内容，建议联系管理员"，不编造答案。

<p align="center">
  <img src="docs/images/demo-refusal.png" alt="越界问题拒答" width="78%"/>
</p>

> 💡 完整演示脚本、3/10 分钟讲稿与 12 个高频问答见 [答辩提纲与讲稿](银发之家/毕设交付/答辩提纲与讲稿.md)；全部 19 张截图见 [前端效果截图](银发之家/毕设交付/前端效果截图/)。

---

## 🏗️ 系统架构

```mermaid
flowchart LR
    subgraph FE["前端层"]
        P["养老社区门户<br/>React 19 + Tailwind 4"]
        V["业务后台<br/>Vue 3 + Element Plus"]
    end
    subgraph BE["应用层 · Spring Boot 3.5 + Spring AI 1.1.8"]
        API["REST / SSE 接口"]
        RAG["RagAdvisor<br/>编号引用 + Prompt 约束"]
        TOOLS["Function Calling<br/>老人 / 床位 / 护理计划 / 护理项目"]
    end
    subgraph DATA["数据层"]
        MYSQL[("MySQL 8<br/>业务表 + FULLTEXT ngram 切片表")]
        REDIS[("Redis 6379<br/>业务缓存")]
        VEC[("Redis Stack 6378<br/>向量库 + 索引")]
        OSS["阿里云 OSS<br/>PDF 存储"]
        LLM["阿里云百炼<br/>qwen 对话 + text-embedding"]
    end
    P --> API
    V --> API
    API --> RAG
    API --> TOOLS
    RAG --> VEC
    RAG --> MYSQL
    RAG --> LLM
    TOOLS --> MYSQL
    OSS --> MYSQL
    OSS --> VEC
    API --> REDIS
```

**入库链路**：PDF → OSS → 解析切片 → 先写 `knowledge_base` 拿 id → 写 `knowledge_chunk` → 写向量库（注入元数据）→ 失败回滚。
**问答链路**：问题 → 向量召回 + 关键词召回 → RRF 融合 + 规则重排 → topK=3 注入 `[1][2][3]` → 模型结合工具输出带引用回答 → SSE 流式渲染。

---

## 🧩 技术栈

| 层次 | 技术 |
|---|---|
| 后端 | Spring Boot 3.5.0、JDK 17、Spring AI 1.1.8、MyBatis-Plus、Spring Security + JWT、Maven 多模块 |
| 数据 | MySQL 8（业务 + FULLTEXT ngram 切片表）、Redis 6379（业务缓存）、Redis Stack 6378（向量库） |
| 大模型 | 阿里云百炼 OpenAI 兼容模式（qwen 对话 + text-embedding） |
| 前端（后台） | Vue 3.4、Element Plus、Vite 5、Pinia、SSE 流式渲染 |
| 前端（门户） | Vite 6、React 19、TypeScript、Tailwind CSS 4、Motion、自托管中文字体子集（纯静态） |
| 工程 | Docker（隔离网络 `xhzb-net`）、Git |

---

## 📊 实测结果

真实百炼 API 环境下完成全量评测与压测，原始报告归档于 [实验报告](银发之家/毕设交付/实验报告/)。

| 评测项 | 指标 | 结果 |
|---|---|---|
| `RagEvalTest`（端到端，60 条） | 答案命中率 / 拒答正确率 / 平均耗时 | **100% / 100%**（48/48、12/12），4379 ms |
| `RetrievalEvalTest`（检索消融，36 条） | 命中率@3（纯向量 / 纯关键词 / 混合） | **100% / 100% / 100%**（小语料天花板效应已注明） |
| `ToolEvalTest`（业务工具，8 例） | 通过率 | **8/8（100%）** |
| 压测（并发 1 / 5 / 10，各 10 请求） | 成功率 / QPS / TTFT | **100%**，QPS 0.173 / 0.670 / 1.204，TTFT 约 4.8–5.3 s |

> 说明：检索消融三项均为 100% 源于示例知识库规模较小（7 个切片）带来的天花板效应，详见 [论文实验与图表](银发之家/毕设交付/论文实验与图表.md) 中的问题分析。

---

## 🚀 快速开始

### 1. 环境要求

- JDK 17、Maven 3.9+
- Node.js 18+（前端）
- MySQL 8.0（需开启 ngram 支持，默认 `ngram_token_size=2`）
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
| `OSS_ACCESS_KEY_ID` / `OSS_ACCESS_KEY_SECRET` | 阿里云 OSS（可留 `dummy`，无凭证时自动降级、仅禁用上传） |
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

**示例知识库**：`银发之家/毕设交付/示例知识库/银发之家养老护理制度手册.pdf`，上传后即可按上文[演示过程](#-演示过程)体验。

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

---

## 📁 仓库结构

```
.
├── README.md
├── CHANGELOG.md
├── docs/
│   ├── banner.svg                # README 顶部横幅
│   └── images/                   # README 演示与界面截图
└── 银发之家/
    ├── news/
    │   ├── yfzj/                 # 后端（多模块 Maven 工程）
    │   │   ├── xhzb-admin/       # 启动模块 + 配置 + 评测测试
    │   │   ├── xhzb-nursing-platform/  # 核心业务 + RAG 模块
    │   │   └── sql/              # 数据库脚本（xhzb.sql、knowledge_chunk.sql、demo_data.sql）
    │   ├── yfzj_ui/              # 后台前端（Vue3 + Vite + Element Plus）
    │   └── yfzj_portal/          # 独立养老社区门户（React 19 + Vite 6 + Tailwind 4，纯静态）
    ├── 毕设交付/                  # 开题报告、每周改造说明、实验报告、前端效果截图、答辩材料
    └── 校招项目交付/              # 简历版 README、四周落地清单
```

---

## 📚 文档

- [开题报告](银发之家/毕设交付/开题报告.md)
- [第一周改造说明（知识库工程化）](银发之家/毕设交付/第一周改造说明.md)
- [第二周改造说明（混合检索 + 引用溯源）](银发之家/毕设交付/第二周改造说明.md)
- [第三周改造说明（Function Calling 业务工具）](银发之家/毕设交付/第三周改造说明.md)
- [第四周改造说明（评测、压测与答辩材料）](银发之家/毕设交付/第四周改造说明.md)
- [本地环境说明](银发之家/毕设交付/本地环境说明.md)
- [论文实验与图表（数据填写指南）](银发之家/毕设交付/论文实验与图表.md)
- [答辩提纲与讲稿](银发之家/毕设交付/答辩提纲与讲稿.md)
- [前端设计改造说明（VibeFather 门户 + 后台视觉统一）](银发之家/毕设交付/前端设计改造说明.md)
- [前端效果截图（19 张）](银发之家/毕设交付/前端效果截图/)
- [更新日志](CHANGELOG.md)

---

## 🗺️ 版本规划

| 版本 | 主题 | 状态 |
|---|---|---|
| v0.2.0 | 知识库工程化 + 混合检索 + 引用溯源 | ✅ 已完成 |
| v0.3.0 | Agent 化：Function Calling 业务工具扩展 | ✅ 已完成 |
| v0.4.0 | 评测集 v2、示例知识库、压测脚本、论文与答辩材料 | ✅ 已完成 |
| v0.4.1 | 真实 API 全量实测、实验数据归档与问题修复 | ✅ 已完成 |
| v0.4.2 | 仓库目录更名（星海智伴→银发之家，xhzb→yfzj） | ✅ 已完成 |
| v0.4.3 | 前后端联调修复（OSS 无凭证启动降级） | ✅ 已完成 |
| v0.5.0 | 前端设计改造：VibeFather 独立门户 + 后台设计系统统一 | ✅ 已完成 |

---

## 📄 说明与许可

- 项目基于 RuoYi-Vue 3.9.0 二次开发，遵循原项目 MIT 协议；业务系统骨架来自原项目，AI 问答模块的设计与实现为本文增量工作。
- 独立门户基于 VibeFather 模板 `senior-living-community-website` 构建，模板遵循 **CC BY-NC 4.0（非商业使用）**，署名行按要求移除，仅用于毕业设计演示；素材与字体许可详见 [ASSETS.md](银发之家/news/yfzj_portal/ASSETS.md)。
- 仓库中的 SQL 数据为课程/测试数据，不包含真实老人个人信息；门户中的机构、价格与菜品均为演示用虚构内容。
