# StarCore Tech

> 科技 / 自动化方向的 Minecraft Fabric 大型模组（持续开发中）

当前处于 **Demo 4** 阶段：16 个方块 + 统一存储系统 + 实际功能逻辑 + 手绘像素纹理。

## 支持版本

| 目录 | Minecraft | 加载器 | Java | 构建栈 |
|---|---|---|---|---|
| `fabric-1.20.1/` | 1.20.1 | Fabric | 17 | fabric-loom 1.9 + Yarn `1.20.1+build.10` |
| `fabric-1.20.4/` | 1.20.4 | Fabric | 17 | fabric-loom 1.9 + Yarn `1.20.4+build.3` |

模组 ID：`starcoretech`　版本：`0.1.0`

## Demo 进度

- [x] **Demo 1**：项目骨架、方块 / 物品注册、合成配方、双语翻译、创造标签页
- [x] **Demo 2**：能量存储系统（`EnergyStorage`）、方块实体（每 tick 发电 + NBT）、多方块结构框架
- [x] **Demo 3**：10 个新方块 + 16×16 手绘像素纹理 + 4 个功能方块实体
- [x] **Demo 4**：存储系统大扩充（统一 API + 三级电池 + 54 格箱 + 流体罐）、实际功能逻辑（漏斗吸吐 / 传送带推进 / 传送器实体传送 / 自动熔炉）、许可证切换 Apache 2.0
- [ ] 能量网络与管道传输、多方块机器 GUI、JEI / REI 兼容

## 内容一览

### 存储系统（Demo 4 核心）
| 存储类型 | API | 实现 |
|---|---|---|
| 物品 | `SimpleInventory` | 9 格漏斗 / 27 格共享箱 / **54 格大箱子** |
| 能量 | `EnergyStorage` | 能量核心 + **三级电池**（10万/40万/160万，按 tier 倍率，自发充电） |
| 流体 | `FluidStorage` | **流体储罐**（8 桶，支持 insert/extract/NBT） |
| 分级 | `StorageTier` | BASIC/ADVANCED/ULTIMATE 统一描述存储层级 |

### Demo 4 功能机器
| 方块 | ID | 实际功能 |
|---|---|---|
| 大箱子 | `large_chest` | 54 格物品存储，NBT 持久化 |
| 基础/高级/终极电池 | `battery_*` | 分级容量 + 每 tick 自发充电 + NBT |
| 流体储罐 | `fluid_tank` | 8 桶流体存储，NBT 持久化 |
| 自动熔炉 | `auto_furnace` | 消耗能量推进烧炼进度，4 格库存 + NBT |

### 实际功能逻辑（Demo 4 新接）
- **高级漏斗**：每 tick 从上方容器/掉落物提取物品，向下方容器输出（`MachineLogic.hopperTick`）
- **传送带**：推动上方物品实体沿朝向移动（`MachineLogic.conveyorTick`）
- **传送器**：激活状态下把踩上去的实体传送到目标坐标（`MachineLogic.teleporterTick`）
- **机器基类**：`MachineBlock<E>` 统一处理 BlockEntity + ticker 类型校验，兼容 1.20.1/1.20.4

### Demo 3 — 10 个功能方块
高级漏斗、风扇、传送带、纸壳、初级电脑机箱、车轮、超级马达、共享箱、传送器、机轴（均带 16×16 手绘纹理）

全部 16 个方块的纹理可通过 `tools/generate_textures.py` 与 `tools/generate_block_models.py` 重新生成（纯 Python 标准库）。

## 构建

需要 **JDK 17**。用 IntelliJ IDEA 打开对应版本目录的 `build.gradle`，等待 Gradle 同步后：

```bash
gradlew build
```

产物位于 `build/libs/`。两个版本均已通过 `gradle build` 验证（30 个 class + 16 张纹理的 jar）。

## 许可

Apache License 2.0 —— 详见 [LICENSE](LICENSE)。
