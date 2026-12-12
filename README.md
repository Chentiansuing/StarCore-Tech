# StarCore Tech

> 科技 / 自动化方向的 Minecraft Fabric 大型模组（持续开发中）

当前处于 **Demo 3** 阶段：能量系统 + 10 个功能方块 + 手绘像素纹理。

## 支持版本

| 目录 | Minecraft | 加载器 | Java | 构建栈 |
|---|---|---|---|---|
| `fabric-1.20.1/` | 1.20.1 | Fabric | 17 | fabric-loom 1.4 + Yarn `1.20.1+build.10` |
| `fabric-1.20.4/` | 1.20.4 | Fabric | 17 | fabric-loom 1.9 + Yarn `1.20.4+build.3` |

模组 ID：`starcoretech`　版本：`0.1.0`

## Demo 进度

- [x] **Demo 1**：项目骨架、方块 / 物品注册、合成配方、双语翻译、创造标签页
- [x] **Demo 2**：能量存储系统（`EnergyStorage`）、方块实体（`TechCoreBlockEntity`，每 tick 发电 + NBT 持久化）、多方块结构框架（`MultiblockPattern`）
- [x] **Demo 3**：10 个新方块 + 16×16 手绘像素纹理 + 4 个功能方块实体（高级漏斗/共享箱/传送带/传送器）
- [ ] 能量网络与管道传输
- [ ] 多方块机器与 GUI、实体传送 / 物品推进逻辑
- [ ] JEI / REI 兼容

## 内容一览

### Demo 1 & 2
- **星核能量核心**（`tech_core`）：带方块实体，服务端每 tick 生成 100 能量，容量 1,000,000，最大传输 10,000/t，支持 NBT 持久化
- **能量晶片**（`energy_chip`）：由红石 + 金锭 + 钻石合成
- **多方块框架**：`MultiblockPattern.reactorFrame()` 提供 3×3 空心反应堆结构的坐标描述

### Demo 3 — 10 个新方块
| 方块 | ID | 特性 |
|---|---|---|
| 高级漏斗 | `advanced_hopper` | 9 格缓存库存，NBT 持久化 |
| 风扇 | `fan` | 轻量化装饰方块 |
| 传送带 | `conveyor` | 记录朝向（Direction），NBT 持久化 |
| 纸壳 | `cardboard` | 瓦楞纸质感基础材料 |
| 初级电脑机箱 | `pc_case` | 带散热格栅纹理的机箱 |
| 车轮 | `wheel` | 轮胎 + 轮毂造型 |
| 超级马达 | `super_motor` | 铜绕组 + 输出轴造型 |
| 共享箱 | `shared_chest` | 27 格大容量存储，NBT 持久化 |
| 传送器 | `teleporter` | 存储目标坐标 + 激活状态，NBT 持久化 |
| 机轴 | `axle` | 金属传动轴造型 |

所有方块均带 **16×16 手绘像素纹理**（金属拉丝、铆钉、滚筒、瓦楞纸、散热格栅、轮胎花纹、发光传送环等细节），可通过 `tools/generate_textures.py` 重新生成。

## 构建

需要 **JDK 17**。用 IntelliJ IDEA 打开对应版本目录的 `build.gradle`，等待 Gradle 同步后：

```bash
gradlew build
```

产物位于 `build/libs/`。

## 许可

MIT License
