# StarCore Tech · WCCE 1.3 Prerelease 6 — 完整化学、SSAA 深度集成与 EULA 2

> **WCCE** — *We Create and Cover Everything*

纯科技 · 零魔法 / 零奇幻 / 零玄学；32 个新方块 + 16 种新物品 + 48 条新配方，全部落到真实工程与化学原理及 SI 单位。

## 矿石筛网与传动粉碎轮
- 矿石筛网（20 目泰勒标准孔径 0.841 mm）、高频振动筛（60 目）、滚筒筛、传动粉碎轮（对接 Beta 4 轴系扭矩与转速）。
- 真实公式：筛分效率 `E = m_undersize,fine / m_feed,fine`、处理量 `Q = 3.6·A·v·ρ·η`、传动粉碎轮 `v = ωr`、`P = τω`、`F = μN`、邦德功耗 `W = 10·Wi(1/√P80 − 1/√F80)`。

## 粗盐提取细盐完整工艺链
粗盐 → 溶解槽（20°C 溶解度 35.9 g/100g 水，100°C 39.1）→ 饱和盐水罐（ρ=1200 kg/m³）→ 精密过滤器（除 Mg²⁺/Ca²⁺/SO₄²⁻）→ 蒸发结晶器（Q=ṁ·h_fg）→ 离心分离机（1250 g）→ 细盐干燥机（98.5% 干基）→ 分级筛 → 高纯精盐。

## 完整化学系统与元素周期表
- **IUPAC 118 元素真实数据**（原子序数、符号、中文名、相对原子质量、周期、族、10 类分类），按 **Y** 打开可交互周期表图形界面（悬停/点击看详情、分类配色）。
- **25 条工业化学方程式**，24 条逐元素质量守恒全部通过：粗盐除杂、氯碱电解、索尔维制碱、合成氨、接触法制硫酸、高炉还原、电解水等；支持摩尔质量解析（含括号，如 `Ca(OH)2`、`Fe2(SO4)3`）与理论产率计算。
- `ChemMechanics`：摩尔/浓度/稀释、`pH`/`pOH`/Henderson-Hasselbalch、理想气体、Raoult 定律、沸点升高与凝固点降低、结晶物料衡算、法拉第电解、能斯特方程、化学计量限制反应物。
- 化学合成反应釜、自动滴定台、在线 pH 计、隔膜电解槽、气体发生器、储气柜、冷却结晶器、精密蒸馏器、质谱分析仪、化学安全喷淋。
- 命令：`/starcoremain pr6 element <符号/序数>`、`periodic`、`mass <化学式>`、`reactions`、`reaction <名称>`、`physics`、`salt`。

## 打印机与 SSAA 深度集成（基于内嵌 SSAA 1.1-beta2）
- 工业打印机生成 CSV 报表并经 SSAA 异步投递；邮件警报器走**高优先级队列**发送设备报警；模板工作站生成 HTML 化学校核报表；批量报表机走**延迟队列**发送日报；SSAA 队列终端实时显示发送统计与失败分布。
- 全部使用 SSAA 真实 API：RFC 5322 `Date`/`Message-ID`/`X-Mailer` 与自定义头、HTML 正文、CSV 附件、优先级/延迟投递、配置自检、历史与失败重试；邮件仅在用户主动触发时入队，收件人与 SMTP 配置由用户自行在 SSAA 界面填写。
- 命令：`/starcoremain pr6 mail status|check|history|retry|report|todo`。

## 待办清单与 EULA 2、注册加载动画
- 按 **T** 打开游戏内待办清单：添加、勾选、删除、邮件提醒；本地持久化到 `config/starcoretech_todo.txt`，到期任务可经 SSAA 自动提醒；命令 `/starcoremain pr6 todo add|due|list|done|rm`。
- **EULA 2**（修订 `-eula2`）：新增 SSAA 邮件与报表服务条款、化学系统安全声明、待办与报表数据本地存储说明、启动加载动画说明；修订号变更，所有用户会重新确认。
- **注册加载动画**：真实记录 `TechDemo.onInitialize()` 的 18 个注册阶段，逐项点亮 + 进度条 + WCCE 标语，可随时「跳过动画」，仅首次展示。

四网全接、`A3Tech` 48→52、8 语言完整本地化；命令统一挂在 `/starcoremain pr6`。

## 安装与前置
- Minecraft 1.20.1 · Fabric Loader ≥ 0.15 · Fabric API · Java 17
- 已 Jar-In-Jar 内嵌 SSAA 1.1-beta2，单 jar 开箱即用；SSAA 独立仓库仍保留供其它项目作前置库，剥离内嵌 jar 仍会崩溃拒绝启动。
- 把 `starcore-tech-fabric-1.20.1-1.3-prerelease6.jar` 放入 `.minecraft/mods` 即可。
