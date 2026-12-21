#!/usr/bin/env python3
"""Create GitHub Release for StarCore Tech v1.3-prealpha1-build43a."""
import sys, json, urllib.request

TOKEN = sys.stdin.read().strip()
H = {"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json", "User-Agent": "WorkBuddy"}
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)
BASE = "https://api.github.com/repos/Chentiansuing/StarCore-Tech"
JAR = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.3-prealpha1-build43a.jar"
JAR_NAME = "starcore-tech-fabric-1.20.1-1.3-prealpha1-build43a.jar"

BODY = """## StarCore Tech 1.3 Pre-Alpha 1 · Build 43a

> 原型构建 · Minecraft 1.20.1 Fabric · 分支 Future-Platform

### ① 上批 8 类方块补真功能（不再是计数空壳）

- **传动杆**：实现 IRotarySource，从六邻读最强旋转源、逐级衰减链式传递，扭矩=带动的下游负载数
- **步骤记录器**：真检测 8 格内玩家移动距离（Vec3d 对比、过滤传送），真读红石上升沿计脉冲
- **摄像机**：真锥形视野扫描实体（朝向+距离过滤），红石上升沿拍照记录实体名快照
- **中级机箱**：真 27 槽 Inventory（可存取、NBT 持久化）
- **游戏机**：真投币启动（红石）、分数随游玩时间增长、每 200 tick 升级、每 1000 tick 掉命的状态机
- **组装机床 / 组装机器**：真从相邻容器抽材料 → 加工 → 增值产出回容器
- **晶体管**：真读红石输入、gain 放大输出、统计翻转

### ② 全新系统：PLC 可编程逻辑控制器

- 真指令虚拟机：16 寄存器、程序计数器、比较标志、跳转
- 指令集 LOAD/MOV/ADD/SUB/MUL/AND/OR/XOR/NOT/CMP/JMP/JZ/JNZ/JG/IN/OUT/HALT
- 六向红石输入 → 执行程序 → 红石输出强度，配套编程器/逻辑分析仪
- 命令 `/plc program <代码|default>`（`_`=空格 `|`=换行）、`/plc regs`、`/plc run|stop`
- 默认程序：端口0 输入 ×3 → 端口1 输出，循环执行

### ③ 稳定化 + 审计加固

- 审计脚本新增「空壳 Block 字段检测」，杜绝 build11a 那次 intrusive holders 启动崩溃重演
- 所有新 BE tick 有间隔节流，无每 tick 洪扫

### 质量

723 注册 ID 零冲突、694 个 Block 字段全部校验通过、868 配方、1722 语言键；静态初始化 1268 方法零危险、预发布审计 0 issues。

### ⚠️ 硬前置

本版本起 **SMTP Server API Addon 是硬前置**（独立仓库），缺少它 Fabric 直接拒绝启动。请先安装 v1.1-alpha2：https://github.com/Chentiansuing/SMTP-Server-API-Addon/releases/tag/v1.1-alpha2
"""


def main():
    r = urllib.request.Request(BASE + "/releases", data=json.dumps({
        "tag_name": "v1.3-prealpha1-build43a",
        "name": "StarCore Tech 1.3 Pre-Alpha 1 · Build 43a",
        "body": BODY,
        "draft": False,
        "prerelease": True,
    }, ensure_ascii=False).encode(), method="POST", headers=H)
    d = json.loads(urllib.request.urlopen(r, timeout=60).read())
    print("CREATED:", d["html_url"])
    upload = d["upload_url"].split("{")[0]
    data = open(JAR, "rb").read()
    r2 = urllib.request.Request(upload + "?name=" + JAR_NAME, data=data, method="POST",
                                headers={**H, "Content-Type": "application/java-archive"})
    a = json.loads(urllib.request.urlopen(r2, timeout=90).read())
    print("UPLOADED:", a["browser_download_url"], "|", len(data), "bytes")


if __name__ == "__main__":
    main()
