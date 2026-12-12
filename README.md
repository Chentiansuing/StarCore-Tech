# StarCore Tech

> 科技 / 自动化方向的 Minecraft Fabric 大型模组（持续开发中）

当前处于 **Demo 2** 阶段：完整项目骨架 + 能量核心系统。

## 支持版本

| 目录 | Minecraft | 加载器 | Java | 构建栈 |
|---|---|---|---|---|
| `fabric-1.20.1/` | 1.20.1 | Fabric | 17 | fabric-loom 1.4 + Yarn `1.20.1+build.10` |
| `fabric-1.20.4/` | 1.20.4 | Fabric | 17 | fabric-loom 1.9 + Yarn `1.20.4+build.3` |

模组 ID：`starcoretech`　版本：`0.1.0`

## Demo 进度

- [x] **Demo 1**：项目骨架、方块 / 物品注册、合成配方、双语翻译、创造标签页
- [x] **Demo 2**：能量存储系统（`EnergyStorage`）、方块实体（`TechCoreBlockEntity`，每 tick 发电 + NBT 持久化）、多方块结构框架（`MultiblockPattern`）
- [ ] 能量网络与管道传输
- [ ] 多方块机器与 GUI
- [ ] JEI / REI 兼容、模型与材质

## 内容一览

- **星核能量核心**（`tech_core`）：带方块实体，服务端每 tick 生成 100 能量，容量 1,000,000，最大传输 10,000/t，支持 NBT 持久化
- **能量晶片**（`energy_chip`）：由红石 + 金锭 + 钻石合成
- **多方块框架**：`MultiblockPattern.reactorFrame()` 提供 3×3 空心反应堆结构的坐标描述

## 构建

需要 **JDK 17**。用 IntelliJ IDEA 打开对应版本目录的 `build.gradle`，等待 Gradle 同步后：

```bash
gradlew build
```

产物位于 `build/libs/`。

## 许可

MIT License
