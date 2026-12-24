# 素材与许可说明（银发之家官网）

本项目所有资源均本地打包，运行时不加载任何 CDN、远程字体或外链媒体。

## 摄影图（6 张，随模板再分发）

由 VibeFather 使用 qwen-image-3.0-pro 生成，可随本模板再分发。画面人物均为虚构、面部不可辨认。

| 本地路径 | 来源 URL | Alt |
|---|---|---|
| `public/images/hero-courtyard.webp` | https://media.vibefather.ai/assets/e18d2a62-de8e-4dac-be66-56a4244f8108/hero-courtyard.webp | 温馨居住社区的遮荫花园连廊与庭院 |
| `public/images/garden-club.webp` | https://media.vibefather.ai/assets/e18d2a62-de8e-4dac-be66-56a4244f8108/garden-club.webp | 长辈们在阳光露台上一起栽种香草 |
| `public/images/art-workshop.webp` | https://media.vibefather.ai/assets/e18d2a62-de8e-4dac-be66-56a4244f8108/art-workshop.webp | 开放画桌旁长辈们正绘制植物图案 |
| `public/images/dining-room.webp` | https://media.vibefather.ai/assets/e18d2a62-de8e-4dac-be66-56a4244f8108/dining-room.webp | 明亮舒适的餐厅内正供应时令午餐 |
| `public/images/apartment-interior.webp` | https://media.vibefather.ai/assets/e18d2a62-de8e-4dac-be66-56a4244f8108/apartment-interior.webp | 陈设温馨的单间公寓，配有床铺、扶手椅与宽敞通行走道 |
| `public/images/music-social.webp` | https://media.vibefather.ai/assets/e18d2a62-de8e-4dac-be66-56a4244f8108/music-social.webp | 长辈们围坐聆听不插电音乐茶会 |

作者署名：VibeFather（https://vibefather.ai/t/senior-living-community-website）。
模板许可：CC BY-NC 4.0，仅限个人与非商业用途；商业或客户交付需 VibeFather Pro 授权。
本项目为毕业设计演示用途，属非商业范围。按用户要求已移除页脚署名链接。

## 图标

- `lucide-react`（ISC 许可）：CaseSensitive、Menu、X、Phone、ArrowRight、Utensils、Sparkles、Clock3、Check、Compass、ChevronRight、ChevronLeft、Plus、CalendarDays、MapPin、Printer、CircleCheck。
- 未使用任何品牌图标或第三方徽章。

## 字体（全部自托管）

| 用途 | 包 / 文件 | 许可 |
|---|---|---|
| 拉丁展示标题 | `@fontsource-variable/fraunces`（Fraunces Variable） | OFL-1.1 |
| 拉丁正文与控件 | `@fontsource/atkinson-hyperlegible` 400/700 | OFL-1.1 |
| 中文展示标题 | `src/assets/fonts/noto-serif-sc-subset.woff2`（Noto Serif SC 子集） | OFL-1.1 |
| 中文正文 | `src/assets/fonts/noto-sans-sc-subset.woff2`（Noto Sans SC 子集） | OFL-1.1 |

中文字体为适配简体中文内容而补充：Fraunces 与 Atkinson Hyperlegible 不含 CJK 字形，
故以本机 Noto Serif/Sans SC 可变字体按站点实际用字子集化（脚本 `subset_fonts.py`，
依赖 fontTools + brotli），产物合计约 456 KB，随构建打包为本地资源。

## 原创图形

- `public/favicon.svg`：原创圆润建筑拱门 + 两片常青树叶，未模仿任何真实机构标志。
- 户型平面图：`src/components/Residences.tsx` 中以代码原创绘制的 SVG（墙体、门开启弧线、洁具、家具、分区标注），非抄袭户型图。

## 内容声明

站点中的费用、菜单、房态、感言与机构信息均为虚构演示内容。
参观预约表单仅保存到浏览器 localStorage，不发送任何网络请求，页面已明确告知未发送消息。