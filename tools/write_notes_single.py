#!/usr/bin/env python3
"""Rewrite RELEASE_NOTES.md for single-version (1.20.1 only) build110a."""
import sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
notes = """# StarCore Tech — v1.1.0-alpha1 (build 110a)

> 科技 / 自动化大型 Minecraft Fabric 模组的 Alpha 构建
> 分支：`Future-Platform` · **仅支持 Minecraft 1.20.1**

从最初的 Demo 一路走来，历经 Alpha、Beta、Pre-release、v1.0.0 正式版，
如今 1.1 Alpha 1 的第一批构建（106a → 110a）。**已移除对 1.20.4 的支持，专注 1.20.1。**

> ⚠️ **Alpha 版本，请勿用于正式游戏。** 稳定版请使用 v1.0.0。

## 发布状态

✅ 单版本（1.20.1）构建通过、四重审计全过、三次启动崩溃全部修复。

## 内容总览

| 指标 | 数量 |
|---|---|
| 方块 / 物品 | 340 |
| 配方 | 383 |
| 纹理（16×16 手绘像素） | 375 |
| Java 类 | 198 |
| 语言 | 8 种（中英日韩法德俄西） |
| 成就 | 17 |

## 主要系统

### 自动化与物流
- 组合机械、自定义机器配方（标准 RecipeType / JEI 兼容）
- 高速传送带、分流合并器、自动轨道、矿车装卸机
- 机器升级站 + 速度/能量/范围升级卡

### 能源与网络
- 四大网络（能量/流体/数据/机械）BFS 图搜索
- 核电站链式反应模拟、控制棒调节、过热警告
- 生态核心、生态总线 SystemBus

### 1.1 新内容
- **build 106a**：智慧农业（智能农场自动种植/收割）+ 机器人革命（AI 核心 / 无人机平台）
- **build 110a 量大管饱 2.0**：核电站MK2、传动系列、摇杆、红石随机器、红石中转器、
  滑轮系列、铁箱子、铝系列、打印机、路牌、玩具核弹生产器、生态肥料、快风扇
- **一键跳转 GitHub**：`/github` / 传送门 / 跳转卡，需在
  `config/starcoretech.properties` 打开 `advanced.jump.project.url=true`（高级 → 跳转项目地址，默认关闭）

### 平台级
- 科技维度往返、多方块组装工厂、公司帝国 80 种、MixinExtras 内置
- 17 成就、`/alpha1x` 与 `/b110` 命令集、8 种语言

## 质量保证

- ✅ `gradle clean build` 通过
- ✅ **静态初始化审计**：281 个方法/构造器，0 处 BlockEntities 交叉引用（三次启动崩溃根因已根除）
- ✅ **资源一致性审计**：340 方块 100% 有纹理/模型/配方/双语翻译，0 遗漏
- ✅ 0 个无效 JSON
- ✅ 经济防刷币、内存泄漏、性能加固

## 安装

将 `starcore-tech-fabric-1.20.1-<版本>.jar` 放入 `mods` 文件夹。
依赖：Fabric Loader 0.15.11+ / Fabric API（MixinExtras 已内置）。

---
*Single-version build · Generated with WorkBuddy*
"""
open(root + "/RELEASE_NOTES.md", "w", encoding="utf-8").write(notes)
print("RELEASE_NOTES.md -> single-version 1.20.1 build110a")
