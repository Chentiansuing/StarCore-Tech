# StarCore Tech

> 科技 / 自动化方向的 Minecraft Fabric 大型模组（持续开发中）

当前处于 **Alpha 2** 阶段：76 个方块/物品 + **真正的 BFS 网络系统**（能量/流体/数据/机械）+ 可用电脑 + 可建造机械 + 传送带 + 8 种语言 + 手绘像素纹理。

## 支持版本

| 目录 | Minecraft | 加载器 | Java | 构建栈 |
|---|---|---|---|---|
| `fabric-1.20.1/` | 1.20.1 | Fabric | 17 | fabric-loom 1.9 + Yarn `1.20.1+build.10` |
| `fabric-1.20.4/` | 1.20.4 | Fabric | 17 | fabric-loom 1.9 + Yarn `1.20.4+build.3` |

模组 ID：`starcoretech`　版本：`0.1.0`

## 开发进度

- [x] **Demo 1**：项目骨架、方块 / 物品注册、合成配方、双语翻译、创造标签页
- [x] **Demo 2**：能量存储系统（`EnergyStorage`）、方块实体（每 tick 发电 + NBT）、多方块结构框架
- [x] **Demo 3**：10 个新方块 + 16×16 手绘像素纹理 + 4 个功能方块实体
- [x] **Demo 4**：存储系统大扩充（三级电池 + 54 格箱 + 流体罐）、功能逻辑（漏斗吸吐 / 传送带推进 / 传送器 / 自动熔炉）、Apache 2.0
- [x] **Pre-Alpha 1**：20 项新内容（19 方块/物品 + 模组更新通知系统），全部带功能
- [x] **Alpha 1**：25 项新内容（电力/传动/工具/载具 + GUI + 配置 + 命令 + NPC + 8 种语言）
- [x] **Alpha 2**：能量网络与管道传输（BFS 图搜索）+ 可用电脑 + 可建造机械 + 高速传送带 + 17 个新方块
- [ ] 多方块机器 GUI、JEI / REI 兼容

## 内容一览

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
- **核心交互**：准星指向模组方块 / 手持模组物品时，**长按 W 键 2 秒**，弹出该方块的多页教程书（成书 GUI，天然支持翻页）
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
- **Demo 4**：`MachineLogic`（漏斗吸吐 / 传送带推进 / 传送器实体传送）、`MachineBlock<E>` 兼容 1.20.1/1.20.4
- **Demo 3**：高级漏斗/共享箱/传送带/传送器的 BlockEntity + NBT

共 **76 个方块/物品**，全部带 16×16 手绘纹理。纹理与模型可通过 `tools/generate_textures.py`、`tools/generate_textures_pa1.py`、`tools/generate_textures_a1.py`、`tools/generate_textures_a2.py`、`tools/generate_block_models.py` 重新生成（纯 Python 标准库）。

## 构建

需要 **JDK 17**。用 IntelliJ IDEA 打开对应版本目录的 `build.gradle`，等待 Gradle 同步后：

```bash
gradlew build
```

产物位于 `build/libs/`。两个版本均已通过 `gradle build` 验证（jar 各含 97 个 class + 76 张纹理 + 8 种语言）。

## 许可

Apache License 2.0 —— 详见 [LICENSE](LICENSE)。
