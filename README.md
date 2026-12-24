# StarCore Tech

> 科技 / 自动化方向的 Minecraft Fabric 大型模组（持续开发中）

**最新构建：v1.3-alpha-m2-interim-alpha3-301a**（2026-12-24）——**热工冶金与化工精炼系统（Alpha Milestone 2）**：12 方块（**导热管 / 热闸阀 / 蓄热器 / 高温计 / 电弧炉 / 感应炉 / 热交换器 / 热电发电机 / 淬火炉 / 合金精炼炉 / 化工反应釜 / 蒸馏塔**）+ 4 部件 + 3 新材料；`ThermalGrid` 按面求解温度场与真实 kJ 蓄热（热源注热 / 加工抽热，能量守恒），电弧炉 16A·1350°C、感应炉 12A·1050°C，热交换器水+150 kJ→高压蒸汽直连蒸汽轮机，热电发电机 220V·6A 并网；`/thermal status`。775 方块/944 配方。**⚠️ 缺少硬前置 SMTP Server API Addon 会崩溃拒绝启动。**

**上一构建：v1.3-alpha-m2-interim-alpha2-220b**（2026-12-23）——**流体与蒸汽系统**：12 方块（**流体管道 / 储液罐 / 阀门 / 电动泵 / 压力表 / 流体过滤器 / 蒸汽锅炉 / 蒸汽轮机 / 冷凝器 / 电解混合器 / 冷却塔 / 灌装机**）+ 4 部件；`FluidGrid` 按面求解流体连通/压力/物料守恒，水→蒸汽→轮机发电 220V·8A→冷凝回水闭环，红石粉制电解液、冰块制冷却液，`/fluid status`。763 方块/928 配方。**⚠️ 缺少硬前置 SMTP Server API Addon 会崩溃拒绝启动。**

**更早构建：v1.3-alpha-m1-interim-alpha2-build177a**（2026-12-22）——**经济学**：10 种经济终端（**银行终端 / 交易所终端 / 自动贩卖机 / 信贷终端 / 税务终端 / 金库 / 行情板 / 工资终端 / 拍卖行 / 铸币机**）+ 世界级持久化账本 `EconLedger`（账户余额/债务/国库/动态市场）；9 种商品买卖冲击价格、按日均值回归、1% 交易税、每日 5% 贷款利息、信用分与额度、国库分红、自动工资、NBT 拍卖挂单、`/econ balance|pay|price|select|rank|treasury`。751 方块/912 配方。**⚠️ 缺少硬前置 SMTP Server API Addon 会崩溃拒绝启动。**

**历史构建：v1.3-alpha-m1-interim-alpha2-build113a**（2026-12-22）——**市电二期**：12 种新方块（**高压输电线 / 母线槽 / 交流接触器 / 熔断器盒 / 自耦调压器 / 电炉 / 电风扇 / 电冰箱 / 电水泵 / 电焊机 / 粉碎机 / 声光报警器**）+ 5 部件（高压绝缘子/铜排/电动机/电热丝/熔断片）；分级线损（高压线 0.02%/格、母线槽 0）、多级过流保护（16A 断路器 / 25A 熔断器盒）、调压器 6 档调压、电炉 10A 自动熔炼、粉碎机 7A、电焊机 9A 修工具、电风扇吹实体、电冰箱冻水、电水泵灌溉、声光报警器红石 15 + 鸣响。741 方块/902 配方。**⚠️ 缺少硬前置 SMTP Server API Addon 会崩溃拒绝启动。**

**历史构建：v1.3-alpha-m1-interim-alpha2-build58z**（2026-12-21）——**市电系统**：13 种市电方块（**交流发电机 / 插座 / 插头 / 电线 / 电表 / 断路器 / 配电箱 / 变压器 / 稳压器 / 逆变器 / 蓄电池 / 电灯 / 电暖器**）+ 3 部件；`MainsGrid` 真实电压-电流-功率求解（线损/变压器降压/稳压器/电压跌落/16A 过流跳闸）；插座输出红石信号、插头取电、电表 kWh、蓄电池充放电、电灯发光、电暖器融冰；`/mains` 命令。**同时修复 1.3 系构建启动崩溃（遗留未注册物品字段）与 26 条配方格式错误。** ⚠️ 缺少硬前置 SMTP Server API Addon 会崩溃拒绝启动。**

**历史构建：v1.3-prealpha1-build101b**（2026-12-21）——全面电脑系统：高级机箱(54 槽) + 多方块计算机 + StarCore OS 类操作系统 + 图形 GUI + 联网集群。

**历史原型：v1.3-prototype2**（2026-12-20）——绿石扩展 + 9 类机械真功能化 + 量子计算系统（已修复 conveyor 重复注册崩溃）。

**前置库（必需）：SMTP Server API Addon**（独立仓库 [Chentiansuing/SMTP-Server-API-Addon](https://github.com/Chentiansuing/SMTP-Server-API-Addon)，当前 `1.1-alpha1`：P 键配置 GUI + 多邮箱预设 + 测试发送）。**必须先装它才能启动 1.3。**

**历史稳定版：v1.2.1**（2026-12-20 正式发布，性能深化 + 配置菜单 + 联系作者）。v1.2.0 完整走过 `demo → alpha → beta → rc → 正式`。

**1.2 版本线**（规范路径 `demo → alpha → beta → rc → 正式`）：Demo 1 ✓ → Alpha 1 ✓ → Beta 1/1.1 ✓ → RC 1/2 ✓ → **✅ 正式版 v1.2.0 → v1.2.1 已发布**。含无线能量传输 / 智能物流仓储 / 中央监控台 / 统一命令系统 / 多方块冶炼厂 + 真 GUI / 蒸汽动力闭环 / 高速马达传动 / 动态机械 / 核电站 / 太空纪元 / 红石逻辑等全部内容。

当前源码版本：`1.3-alpha-m2-interim-alpha3-301a`。775 方块/物品 + 944 配方。

## 📦 下载

最新构建 **v1.3-alpha-m2-interim-alpha3-301a**：https://github.com/Chentiansuing/StarCore-Tech/releases/tag/v1.3-alpha-m2-interim-alpha3-301a

**必需前置 SMTP Server API Addon 1.1-alpha1**（不装会崩溃）：https://github.com/Chentiansuing/SMTP-Server-API-Addon/releases/tag/v1.1-alpha1

历史正式版 **v1.2.1**：https://github.com/Chentiansuing/StarCore-Tech/releases/tag/v1.2.1

| 版本 | jar |
|---|---|
| Minecraft 1.20.1（最新构建） | `starcore-tech-fabric-1.20.1-1.3-alpha-m2-interim-alpha3-301a.jar` |
| Minecraft 1.20.1（必需前置库） | `smtp-server-api-addon-fabric-1.20.1-1.1-alpha1.jar` |
| Minecraft 1.20.1（历史正式） | `starcore-tech-fabric-1.20.1-1.2.1.jar` |

依赖：Fabric Loader 0.15.11+ / Fabric API / **SMTP Server API Addon ≥1.0.0（硬前置）**。O 键打开配置菜单。绿石命令 `/greenstone`、1.3 机械命令 `/p13`。

## 支持版本

| 目录 | Minecraft | 加载器 | Java | 构建栈 |
|---|---|---|---|---|
| `fabric-1.20.1/` | 1.20.1 | Fabric | 17 | fabric-loom 1.9 + Yarn `1.20.1+build.10` |

模组 ID：`starcoretech`　最新构建：`1.3-alpha-m2-interim-alpha3-301a`　硬前置（独立仓库）：`smtpserverapiaddon ≥1.0.0`　历史正式：`1.2.1`

## 开发进度

- [x] **Demo 1**：项目骨架、方块 / 物品注册、合成配方、双语翻译、创造标签页
- [x] **Demo 2**：能量存储系统（`EnergyStorage`）、方块实体（每 tick 发电 + NBT）、多方块结构框架
- [x] **Demo 3**：10 个新方块 + 16×16 手绘像素纹理 + 4 个功能方块实体
- [x] **Demo 4**：存储系统大扩充（三级电池 + 54 格箱 + 流体罐）、功能逻辑（漏斗吸吐 / 传送带推进 / 传送器 / 自动熔炉）、Apache 2.0
- [x] **Pre-Alpha 1**：20 项新内容（19 方块/物品 + 模组更新通知系统），全部带功能
- [x] **Alpha 1**：25 项新内容（电力/传动/工具/载具 + GUI + 配置 + 命令 + NPC + 8 种语言）
- [x] **Alpha 2**：能量网络与管道传输（BFS 图搜索）+ 可用电脑 + 可建造机械 + 高速传送带 + 17 个新方块
- [x] **Alpha 3**：12 组合机械（兼容高级漏斗）+ 自动轨道/矿车装卸 + 34 功能方块（量大管饱）
- [x] **Alpha 4**：自定义配方系统（12 条，JEI/REI 兼容）+ 多方块工厂 + 专用 GUI + 机械臂/载具/自动建造
- [x] 多方块机器 GUI、JEI / REI 兼容
- [x] **Pre-Beta 1**：生存配方大全（155条）+ 客户端 GUI + 创造标签自动补全 + Alpha3×Alpha4 系统集成
- [x] **Beta 1**（Future-Platform 分支）：成就系统 + 传送门 + 升级站 + 量子存储(108格) + 自动采矿 + 19 新方块 + 5 升级卡
- [x] **Beta 2**（Future-Platform 分支）：跨系统生态总线 + 科技维度 + 升级实装 + 生态核心 + 增幅处理器 + 24 新方块
- [x] **Beta 3**（Future-Platform 分支）：核电站链式反应 + 公司系列 80 种 + 内置 MixinExtras + 6 成就
- [x] **Pre-release 1**（v0.9.0-rc1）：全量审计 0 遗漏 + 经济防刷/泄漏/性能修复 + 发布说明
- [x] **Pre-release 2**（v0.9.0-rc2）：修复 Mixin 注入崩溃 + 静态初始化崩溃 + GitHub Release 发布

## 🖼️ Gallery 展示图库

> 由模组内方块纹理拼成的展示板，同步用于 Modrinth gallery。手拿模组物品长按 **W** 可查看对应 Ponder 教程。

| 聚变能源与粒子物理（build172a） | 量子存储与物质压缩（build103a） |
|---|---|
| ![聚变与粒子](assets/gallery/01-fusion-particles-152a.png) | ![量子存储](assets/gallery/02-quantum-storage-103a.png) |

| 计算与存储网络 |
|---|
| ![计算网络](assets/gallery/03-computing-network.png) |

## 内容一览

### Beta 3 — 核能 + 公司帝国 + MixinExtras（Future-Platform 分支）
| 类别 | 内容 | 功能 |
|---|---|---|
| **核电站** | 反应堆核心 + 冷却塔 + 控制棒 + 铀离心机 + 蒸汽涡轮 | 真正链式反应模拟：燃料消耗→热量积累→冷却塔散热→热量转电能（5000万容量）；过热警告；`/beta3 fuel|rods` |
| **公司系列** | 80 种方块 + 20 种物品 | 五大类（办公/财务/物流/管理/装饰各16）+ 公司代币/合同/股票/债券等物品；公司终端管理资金/等级/员工 |
| **MixinExtras** | 内置 `mixinextras-fabric:0.3.5` | 真实 `@WrapOperation` Mixin：挖矿 12% 概率掉落公司代币；`starcoretech.mixins.json` 已注册 |
| **成就扩展** | +6 成就 | 核电工程师/链式反应/公司创始人/企业大亨/商业帝国/Mixin大师 |
| **命令** | `/beta3 help|reactor|rods|fuel|corp|deposit|hire` | 核电站与公司管理命令集 |

### Beta 2 — 生态联动（Future-Platform 分支）
| 类别 | 内容 | 功能 |
|---|---|---|
| **生态总线** | `SystemBus` | 8 类事件（机器放置/物品加工/网络组建/传送门激活/升级安装/方块挖掘/维度访问/矿车送达），跨系统事件总线 + 全局统计 |
| **生态核心** | `eco_core` | 订阅总线，任何系统事件都为其充能（1000/事件），共振计数，容量 100 万 |
| **科技维度** | `dimension_anchor` | 维度锚点在主世界 ↔ Y=-60 深层科技维度间往返，进入时发出 DIMENSION_ENTERED 事件 |
| **升级实装** | `boosted_processor` | 真正读取相邻升级站的速度/能量卡：加速加工的 step、降低能耗 cost，加工完成发 ITEM_CRAFTED |
| **大量方块** | 24 个 | 生物反应堆/作物照料机/灌溉泵/肉类合成器/矿石增丰机/高级机械臂/物品激光/反重力平台/维度稳定器等 |
| **命令集** | `/beta2 bus|dimension|eco` | 查看生态统计 / 维度状态 / 生态核心共振 |
| **成就联动** | SystemBus → Achievements | 网络组建→网络大师、传送门→电力大亨、矿车送达→铁路大亨 |

### Beta 1 — Future-Platform 分支（平台级新功能）
| 类别 | 内容 | 功能 |
|---|---|---|
| **成就系统** | `Achievements` 8 个成就 | 工业起步/电力大亨/网络大师/配方大师/机械工程师/思索者/铁路大亨/Beta测试员，程序化触发提示 |
| **传送门** | 传送门核心 + 框架 | 3×3 框架检测，激活后传送实体到配对坐标，`/beta portal <x> <y> <z>` 设置目标 |
| **升级站** | 升级站 + 3 种升级卡 | 速度/能量/范围升级卡插入 4 槽，重算加成，GUI 显示 |
| **量子存储** | 108 格超大容量 | 9×6 GUI，NBT 持久化 |
| **自动采矿机** | 消耗能量挖下方方块 | 自动存入库存，能量系统驱动 |
| **大量方块** | 19 个平台方块 | 物质转换器/时间加速器/聚变反应堆/星辰熔炉/重力发生器/虚空提取器/纳米装配器/数据银行等 |
| **命令** | `/beta help|achievements|stats|portal` | Beta 平台命令集 |

### Pre-Beta 1 — 从 Demo 到可玩测试版
| 项目 | 内容 | 意义 |
|---|---|---|
| **生存配方大全** | 155 条配方（142 方块全覆盖） | 之前只有 13 条，生存模式造不出东西；现在按类别（电力/传动/存储/机器/红石/网络/建筑）配材料，全部可合成 |
| **客户端 GUI** | `FactoryScreen` + `ScreenRegistry` | 修复多方块工厂 GUI 无客户端渲染的崩溃；绘制进度条、成型指示灯、产量显示 |
| **创造标签自动补全** | Registry 遍历 | 全部 142 个模组物品自动进创造标签，新增方块永不再漏 |
| **系统集成** | Alpha3 × Alpha4 | 12 台组合机械接入自定义配方系统：粉碎类→CRUSHING、熔炉类→REFINING、其余→ASSEMBLING，找不到配方回退硬编码 |
| **构建** | 单版本 1.20.1 | 198 class + 383 配方 + 375 纹理 + 8 语言 |

### Alpha 4 — 配方系统 + 多方块 + 机械臂/载具
| 类别 | 内容 | 功能 |
|---|---|---|
| **配方系统** | `MachineRecipe` 自定义 RecipeType/Serializer | 12 条配方（组装/粉碎/精炼各4条），**JEI/REI 自动兼容**（标准配方注册表） |
| **多方块机器** | 组装工厂核心 + 工厂外壳 | 3×3×3 外壳结构检测，成型后 200 能量/t，按配方自动组装 |
| **专用 GUI** | `FactoryScreenHandler` | 9 格机器库存 + 玩家库存，PropertyDelegate 同步进度/成型状态/产量 |
| 配方机器 | 粉碎机MK2 / 精炼塔 / 组装机MK2 | 能量驱动，按自定义配方加工，可查 `/alpha4 recipes` |
| 机械臂 | `robotic_arm` | 5 格范围抓取掉落物放入下方容器，右击启停 |
| 载具 | `vehicle_chassis` | 载具底盘，9 格零件库存，右击组装/拆卸 |
| 自动建造器 | `auto_builder` | 消耗库存方块物品在前方自动放置，每20t一格 |
| **命令** | `/alpha4 recipes`、`/alpha4 multiblock` | 查看全部配方 / 工厂结构状态 |

### Alpha 3 — 组合机械 + 自动轨道（量大管饱）
| 类别 | 内容 | 功能 |
|---|---|---|
| **12 组合机械** | 自动工作台/组合熔炉/粉碎机/压缩机/组装机/冶炼炉/合成器/回收机/压制机/切割机/搅拌机/分离机 | 9格库存 + 能量驱动加工 + **兼容高级漏斗自动输入输出**（上方吸入/下方输出，潜行右击切换） |
| **自动轨道** | 动力轨道/加速轨道/检测轨道 | 推动原版矿车（0.2/0.5 速度）、检测矿车输出 15 级红石 |
| **矿车装卸** | 矿车装载机/卸载机 | 自动把掉落物装入储物矿车 / 从矿车卸出到地面 |
| 工具 | 垃圾桶/收集器/磁吸器/定时器/计数器 | 销毁物品/吸掉落物/吸引掉落物/周期红石/统计掉落物 |
| 功能方块 | 34 种 | 合金炉/采石机/种植机/收割机/抽水机/储液罐/筒仓/红石时钟/工业灯/强化玻璃/机械外壳/铜块/钢块/橡胶块/电路板/齿轮箱/轴承/飞轮/离合器/活塞头/钻头/锯片/破碎颚/热交换器/散热片/压力表/阀轮/滤网/进气扇/排气管/润滑油箱/红石电池/电磁线圈/电容器/变压器/断路器 |
| **命令** | `/factory list`、`/factory stats` | 查看机器清单 / 准星机器的进度与产出 |

### Alpha 2 — 网络系统（真正的图搜索）
| 类别 | 内容 | 功能 |
|---|---|---|
| **核心算法** | `NetworkManager` | **BFS 广度优先搜索**找出同类型连通网络，双向连接判定，每 20tick 重算 |
| **网络类型** | `NetworkType` | 能量 / 流体 / 数据 / 机械 四大网络 |
| **可用电脑** | `computer` | 数据网络服务器，GUI 显示网络诊断（节点数/产出/消耗/运行周期/上次命令），缓存 NBT |
| 数据网络 | 网络核心/电缆/终端 | 组成数据网络，终端右击显示统计，传感器按节点数发红石信号 |
| 能量网络 | 能量导线/分配器/充电站 | BFS 连通后按节点平均分配能量 |
| 流体网络 | 流体管道/泵/阀门 | BFS 连通的流体传输网络 |
| 可建造机械 | 机械框架/机械核心 | 相邻框架组成装配体，机械网络供能后 9 格库存可用 |
| 高速传送带 | `conveyor_v2` | 5 档速度可调（潜行右击），推动物品实体，记录运送数量 |
| 物流 | 物品分流器/合并器 | 物流网络节点 |
| 逻辑 | 逻辑门/传感器 | 红石逻辑与网络感知 |
| **命令** | `/network scan` | 扫描脚下四种网络节点数；`/network diag` 查电脑；`/network type <类型>` 查指定网络 |

### Alpha 1 — 25 项新内容（全部有功能）
| 类别 | 内容 | 功能 |
|---|---|---|
| 电力 | 一级/二级电池 | 5万/20万容量，自发充电，NBT |
| 电力 | 充电头 | 从相邻电池抽电，形成充能链路 |
| 电力 | 工厂供电器 / 蒸汽机 | 200/t / 60/t 发电，NBT |
| 传动 | 钢缆 / 连接器 / 大型齿轮 / 动力传动轴 / 粉碎轮 | 机械部件，右击报告相邻连通数 |
| 传动 | 水车 / 风车风扇 | 可再生能源发电（40/t / 30/t） |
| 工具 | 挖掘器 | 消耗能量自动产出圆石 |
| 工具 | 吸附漏斗 | 吸取半径 3 格内掉落物 |
| 工具 | 高速红石粉 | 恒定 15 级红石信号 |
| 载具 | 车斗 / 清雪车 | 27 格存储 / 清除半径 3 格雪冰 |
| 特殊 | 思索 | **对标机械动力 Create 的 Ponder 教程系统**（见下） |
| 特殊 | 油桶 | 16 桶流体存储，NBT |
| 特殊 | NPC 工人 | 每 100t 自动产出资源到库存 |
| 唱片 | 星/音符/烈日 3 张 | 右击播放提示 |
| 系统 | **GUI** | `/starcore gui` 或右击机器打开 9×3 界面 |
| 系统 | **配置** | `config/starcoretech.properties`（发电倍率/间隔/语言等） |
| 系统 | **命令** | `/starcore info`、`/starcore config <倍率>`、`/starcore gui`、`/starcore ponder [方块名]` |

### 思索（Ponder）教程系统 — 对标机械动力 Create
- **核心交互**：准星指向模组方块 / 手持模组物品时，**长按 U 键约 0.5 秒**，弹出 Create 风格的 3D 场景演示（真实方块渲染 + 分步搭建 + 可旋转视角）
- **右击思索方块**：打开《思索手册》索引，按 Create 风格分为 8 大类：机械动力源 / 机械传动 / 机械器具 / 流体系统 / 物品运输 / 红石逻辑 / 电力系统 / 物品存储
- **命令**：`/starcore ponder` 打开索引；`/starcore ponder <方块ID>` 直接查看指定教程
- **30+ 教程条目**：水车/风车/蒸汽机/齿轮/粉碎轮/传送带/电池/漏斗……每个都有多页说明
- **8 种语言**：按键名与分类名均已翻译
| 系统 | **多语言** | 中/英/日/德/法/西/俄/韩 共 8 种 |

### Pre-Alpha 1 — 20 项新内容（全部有功能）
| 内容 | ID | 实际功能 |
|---|---|---|
| 物品查看器 | `item_viewer` | 右击显示相邻容器物品存量，结果写入 NBT |
| 高级熔炉 | `advanced_furnace` | 6 格输入，能量驱动，烧炼速度 3×，NBT |
| 爆炸发生器 | `explosion_generator` | 红石脉冲触发，可配置当量（0.5~20），带冷却 |
| 中级电脑机箱 | `mid_pc_case` | 硬化的科技方块 |
| 电线 | `cable` | 轻量导电方块（能量网络打底） |
| 管道 | `pipe` | 轻量流体方块（流体网络打底） |
| 灯 | `lamp` | 亮度 15 的发光方块 |
| 停车位 | `parking_space` | 载具停放标记方块 |
| 自行车 | `bicycle` | 右击获得 30 秒速度 III |
| 超大型共享箱子 | `mega_shared_chest` | **108 格**存储 + owner 锁定字段，NBT |
| 锁 | `lock` / `lock_item` | 高抗性方块 + 右击锁定提示物品 |
| **模组更新通知** | 系统 | 玩家进服时推送版本通知（Fabric 事件） |
| 发电站 | `power_station` | 500 能量/t 产出，500万容量，NBT |
| 高速红石中继器 | `fast_redstone_repeater` | 恒定输出 15 级红石信号 |
| 方块加热器 | `block_heater` | 每 tick 加热上方方块（冰→水、沙→玻璃等） |
| 齿轮 | `gear` / `gear_item` | 传动方块 + 右击获得急迫 II 的物品 |
| Max-TNT | `max_tnt` | 红石激活产生 12.0 当量超大爆炸，可被抑制器抵消 |
| 爆炸抑制器 | `explosion_suppressor` | 8 格范围内抵消 Max-TNT 爆炸 |
| 拉绳 | `pull_rope` | 红石激活时全服广播触发消息 |
| 便携传送器 | `portable_teleporter` | 右击传送到当前坐标的地表 |

### 存储系统（Demo 4 核心）
| 存储类型 | API | 实现 |
|---|---|---|
| 物品 | `SimpleInventory` | 9 格漏斗 / 27 格共享箱 / 54 格大箱子 / **108 格超大型箱** |
| 能量 | `EnergyStorage` | 能量核心 + 三级电池 + **发电站**（500/t） |
| 流体 | `FluidStorage` | 流体储罐（8 桶） |
| 分级 | `StorageTier` | BASIC/ADVANCED/ULTIMATE 统一层级 |

### 功能逻辑
- **Pre-Alpha 1**：`PA1Events`（UseItemCallback 物品右击 + UseBlockCallback 查看器 + JOIN 更新通知）、`PA1Logic`（爆炸/加热/抑制/拉绳）
- **Demo 4**：`MachineLogic`（漏斗吸吐 / 传送带推进 / 传送器实体传送）、`MachineBlock<E>` 泛型实体基类
- **Demo 3**：高级漏斗/共享箱/传送带/传送器的 BlockEntity + NBT

共 **142 个方块/物品**，全部带 16×16 手绘纹理。纹理与模型可通过 `tools/generate_textures.py`、`tools/generate_textures_pa1.py`、`tools/generate_textures_a1.py`、`tools/generate_textures_a2.py`、`tools/generate_textures_a3.py`、`tools/generate_textures_a4.py`、`tools/generate_block_models.py` 重新生成（纯 Python 标准库）。

## 构建

需要 **JDK 17**。用 IntelliJ IDEA 打开对应版本目录的 `build.gradle`，等待 Gradle 同步后：

```bash
gradlew build
```

产物位于 `build/libs/`，已通过 `gradle build` 验证（jar 含 198 class + 375 张纹理 + 8 种语言 + 383 条配方）。

## 许可

Apache License 2.0 —— 详见 [LICENSE](LICENSE)。
