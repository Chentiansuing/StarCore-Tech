#!/usr/bin/env python3
"""Create GitHub Release for StarCore Tech v1.3-prealpha1-build101b."""
import sys, json, urllib.request

TOKEN = sys.stdin.read().strip()
H = {"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json", "User-Agent": "WorkBuddy"}
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)
BASE = "https://api.github.com/repos/Chentiansuing/StarCore-Tech"
JAR = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.3-prealpha1-build101b.jar"
JAR_NAME = "starcore-tech-fabric-1.20.1-1.3-prealpha1-build101b.jar"

BODY = """## StarCore Tech 1.3 Pre-Alpha 1 · Build 101b

> 全面电脑系统 · Minecraft 1.20.1 Fabric · 分支 Future-Platform

### ① 高级机箱（Advanced Case）

54 槽真库存（中级机箱 27 槽升级版）+ NBT 持久化 + 实时统计存储物品数/种类数。

### ② 多方块计算机硬件

- 部件：CPU / 内存条 / 硬盘 / 主板 / 电源
- 主机检测六邻部件：CPU 决定算力（每块 +10 c/t）、硬盘决定存储（每块 64KB）、主板是开机必需
- 供电（红石）+ 主板 + CPU 才能开机，硬件变化实时重算

### ③ 类操作系统 StarCore OS

- 真虚拟文件系统 VirtualFs：目录树、文件读写、容量约束、NBT 持久化（重启不丢）
- 命令解释器：`help / ls / cd / pwd / cat / echo(>重定向) / write / mkdir / rm / ps / free / neofetch / sleep / clear`
- 进程调度：sleep 创建真进程，每 tick 消耗算力推进，状态 RUNNING/DONE
- `/os <命令>` 交互（`_` 代表空格）

### ④ 图形化 GUI

右击计算机主机开仪表盘：在线状态、CPU/内存/硬盘/主板数、算力、存储、集群节点、任务数。

### ⑤ 联网计算机集群

多台主机相邻自动组网；每多一个节点 +5 c/t 算力，每 200 tick 分发一个计算任务。`/os cluster` 查看诊断。

### 质量

730 注册 ID 零冲突、701 个 Block 字段全部校验、875 配方、1729 语言键；静态初始化 1281 方法零危险、预发布审计 0 issues。

### ⚠️ 硬前置

**SMTP Server API Addon 是硬前置**（独立仓库），缺少它 Fabric 直接拒绝启动。请先安装 v1.1-alpha2：https://github.com/Chentiansuing/SMTP-Server-API-Addon/releases/tag/v1.1-alpha2
"""


def main():
    r = urllib.request.Request(BASE + "/releases", data=json.dumps({
        "tag_name": "v1.3-prealpha1-build101b",
        "name": "StarCore Tech 1.3 Pre-Alpha 1 · Build 101b",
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
