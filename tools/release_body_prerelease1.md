# StarCore Tech · WCCE 1.3 Prerelease 1 — 自有 EULA / 游戏内教程 / 移除 Ponder

> **WCCE** — *We Create and Cover Everything*

纯科技 · 零魔法 / 零奇幻 / 零玄学；所有方块、配方、机制与数值均落到真实工程原理与 SI 单位上，开箱即用、零学习成本。

## 进入游戏前须同意本模组 EULA
- 主菜单初始化前由 `TitleScreenMixin` 拦截，展示 `SctEulaScreen` 滚动阅读 StarCore Tech 自有最终用户许可证（与仓库根目录 `EULA.md` 一致）。
- 条款涵盖适用范围、Apache-2.0 使用许可、使用条件、SSAA 内嵌前置、数据隐私与免责声明；与 Minecraft 原版 `eula.txt` 完全独立。
- **Esc 不可绕过**：点「不同意并退出游戏」直接退出；点「我已阅读并同意」后写入 `config/starcoretech_eula.properties`，并记录 `eula.revision`，条款修订号变更时自动重新请求确认。

## 游戏内教程（替代 Ponder）
- 4 页中文图文：WCCE 与纯科技声明 / 三步上手（供电 → 放机器与机壳 → 连接与查看）/ 四网与 SI 单位速查 / 命令与帮助。
- **首次进入世界自动弹出一次**；之后按 `H` 键、执行 `/starcoremain tutorial` 或通过 `O` 键配置菜单均可随时重开。
- 无长按、无多键组合、无独立索引书，看完即可上手。

## 彻底删除 Ponder
- 移除 `com.owner.techdemo.ponder` 全部 7 个类与 536 KB 场景数据 `data/starcoretech/ponder/scenes.json`。
- 移除 `ponder` 思索方块、配方、纹理、模型、语言项、旧 U 键绑定、`/starcore ponder` 命令与「思索者」成就。
- 客户端入口统一为 `com.owner.techdemo.client.SctClient`，保留全部 GUI、统一粒子引擎、O 键配置菜单与 H 键教程；不再有键位冲突或无法对标的问题。

## 承接内容
完整保留 Beta 4 机械传动与热工动力：`PowerUnits` 动力/热力 SI 单位、`TransmissionMechanics` 全 SI 传动物理、12 传动设备 + 10 机壳装饰（含传动机壳、齿轮机壳）+ 8 部件 + 30 配方、四网全接、`A3Tech` 32 项与宣传片级图标重制；`/starcoremain beta4 units|shaft|gear|thermal|turbine|recipes|status`。
894 方块/物品 · 1101 配方。

## 安装与前置
- Minecraft 1.20.1 · Fabric Loader ≥ 0.15 · Fabric API · Java 17
- 已 Jar-In-Jar 内嵌 SSAA 1.1-beta1，单 jar 开箱即用；SSAA 独立仓库仍保留供其它项目作前置库，剥离内嵌 jar 仍会崩溃拒绝启动。
- 把 `starcore-tech-fabric-1.20.1-1.3-prerelease1.jar` 放入 `.minecraft/mods` 即可。
