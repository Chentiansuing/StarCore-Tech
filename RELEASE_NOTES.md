# StarCore Tech — Pre-release 2 (v0.9.0-rc2)

> 科技 / 自动化大型 Minecraft Fabric 模组的首个发布候选版
> 分支：`Future-Platform` · 支持 Minecraft 1.20.1 / 1.20.4
> ⚠️ **请使用最新版本 v0.9.0-rc2-hotfix3**
> **Hotfix 3 修复**：`Alpha4Blocks$Processor` 构造器里的 switch 直接读 `Alpha4BlockEntities.CRUSHER_MK2/REFINERY/ASSEMBLER_MK2`，与 hotfix2 同类的静态初始化循环依赖崩溃。改为延迟查表 `processorType(kind)`；新增 `tools/audit_static_init.py` 字节码审计，扫描所有 Blocks 类及内部类的构造器/<clinit>（235 个方法），确认 0 处危险引用。
> **Hotfix 2 修复**（hotfix1 修复了 Mixin 崩溃，但有第二个启动崩溃）
> **Hotfix 2 修复**：`Alpha1Blocks.<clinit>` 在构造方块时直接读取 `Alpha1BlockEntities.FACTORY_POWER`，触发 BE 类初始化；BE 类又读回尚未初始化完的 `Alpha1Blocks.NPC_WORKER`（null）→ `BlockEntityType.Builder.build()` 的 `ImmutableSet.copyOf(null)` 抛 NPE → 启动崩溃。已改为 Blocks 类只存字符串 key、运行时从 BE 类的 map 延迟查表（Alpha1 7 处 + Alpha2 10 处）；javap 验证 `<clinit>` 中 0 个交叉引用。
> **Hotfix 1 修复**
> **Hotfix 1 修复**：`CorpDropMixin` 的 `@WrapOperation` 注入点 `ServerWorld.spawnEntity` 在 `Block.dropStacks` 字节码里不存在，导致 required mixin 注入失败、游戏崩溃。经 javap 反编译验证，改为包装真实存在的 `Block.getDroppedStacks`（两版本均有 method_9609）；mixin 配置改 `required: false` 作为防御——即使注入失败也只会让代币掉落失效，不再崩溃。
> **Pre-release 2 变更**：修复 1.20.4 版 Mixin 经济漏洞未同步、新增版本一致性审计防漏机制

## 发布状态

这是**发布候选版（Release Candidate）**：功能完整、资源齐全、双版本构建通过，
等待最终游玩测试后即可发布 1.0.0 正式版。

## 内容总览

| 指标 | 数量 |
|---|---|
| 方块/物品 | 282 |
| 生存配方 | 320 |
| 纹理（16×16 手绘像素） | 307 |
| Java 类（每版本） | 173 / 171 |
| 语言 | 8 种（中英日韩法德俄西） |
| 成就 | 14 |
| 命令集 | 7 组（`/network` `/factory` `/alpha4` `/beta` `/beta2` `/beta3` + Ponder） |

## 主要系统

### 自动化与物流
- **12 台组合机械**：自动工作台/组合熔炉/粉碎机/组装机等，兼容高级漏斗自动输入输出
- **配方系统**：自定义 `RecipeType`（1.20.1 JEI/REI 自动兼容），12 条机器配方
- **物流**：高速传送带（5 档调速）、分流/合并器、自动轨道、矿车装卸机
- **机器升级**：升级站 + 速度/能量/范围升级卡，真正影响加工速度与能耗

### 能源与网络
- **能量/流体/数据/机械四大网络**：BFS 图搜索算法，双向连接判定
- **核电站**：链式反应模拟（燃料→热量→冷却→发电），控制棒调节、过热警告
- **可用电脑**：数据网络服务器，GUI 诊断界面

### 平台级功能
- **生态总线 SystemBus**：8 类跨系统事件，全局统计，成就联动
- **科技维度**：维度锚点在主世界 ↔ 深层维度往返
- **多方块机器**：3×3×3 组装工厂 + 专用 GUI（进度条/成型状态）
- **公司帝国**：80 种公司方块 + 20 种物品，资金/等级/员工系统

### 交互体验
- **Ponder 思索系统**：Create 风格长按 W 键弹出教程书
- **MixinExtras 内置**：`@WrapOperation` + `@Local` 双招牌注解，玩家挖掘时概率掉落公司代币
- **14 个成就**：程序化触发，覆盖工业/网络/核电/公司/维度里程碑

## 质量保证

- ✅ 两版本 `gradle build` 通过（1.20.1 / 1.20.4）
- ✅ 全量一致性审计：282 方块 100% 有纹理/模型/配方/双语翻译（0 遗漏）
- ✅ 0 个无效 JSON
- ✅ Mixin 配置已注册，客户端 GUI 入口存在
- ✅ 经济系统防刷币修复（仅玩家挖掘掉代币）
- ✅ 跨世界内存泄漏修复（EcoCore 弱引用）

## 跨版本说明

由于 1.20.1 与 1.20.4 的 Mojang 映射差异，以下系统在 1.20.4 使用等价实现：
- 配方系统：1.20.1 用标准 RecipeType（JEI 兼容），1.20.4 用数据表
- 部分渲染/网络 API 调用按版本适配

## 已知限制

- 科技维度为深层区域实现（非独立 World 注册），无独立天空盒
- 公司系列以功能方块为主，不含完整经营模拟
- 核反应堆过热为警告+封顶，不做真实世界破坏

## 安装

将对应版本的 jar 放入 `mods` 文件夹：
- `starcore-tech-fabric-1.20.1-0.9.0-rc2-hotfix3.jar`
- `starcore-tech-fabric-1.20.4-0.9.0-rc2-hotfix3.jar`

依赖：Fabric Loader 0.15.11+、Fabric API（MixinExtras 已内置，无需单独安装）。

---
*From Demo 1 to Pre-release 1 — 一路走来，全部由 WorkBuddy 生成。*
