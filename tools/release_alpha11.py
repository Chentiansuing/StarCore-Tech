#!/usr/bin/env python3
"""Create v1.1.0-alpha1-build106a Alpha Release (prerelease=True)."""
import json, os, sys, urllib.request, glob
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)
token, root = sys.argv[1], sys.argv[2]
API = "https://api.github.com/repos/Chentiansuing/StarCore-Tech"
H = {"Authorization": "token " + token, "Accept": "application/vnd.github+json", "User-Agent": "WorkBuddy"}

def req(url, method="GET", data=None):
    body = json.dumps(data, ensure_ascii=False).encode() if data is not None else None
    r = urllib.request.Request(url, data=body, method=method, headers=H)
    with urllib.request.urlopen(r, timeout=60) as resp:
        c = resp.read()
        return json.loads(c) if c else {}

TAG = "v1.2.0-alpha2-build51a"
try:
    existing = req(API + "/releases/tags/" + TAG)
    print("Already exists:", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

body = """## v1.2.0-alpha2 build 51a — 计算机与数据处理

Alpha 2 第二弹：计算机与数据处理系统（纯科技，零魔法）。

> ⚠️ **Alpha 版本，请勿用于正式游戏。**

### 10 个计算实体（真实逻辑）
计算核心 / CPU / GPU / 内存模块 / 程序编码器 / 数据处理器 / 数据分析仪 / 自动机核心 / 机器人大脑 / 量子处理器

- CPU 指令计数、温度、过热降频
- 内存读写循环、量子相干衰减、机器人决策/学习
- 自动机任务队列、计算核心负载聚合

### 22 计算部件
数据总线、寄存器、时钟、缓存、ALU、程序卡、数据驱动器、纳米电路、逻辑电路板、自动机械臂、传感器阵列、神经接口、主机框架等。

### 其他
- `/compute` 命令集（status / freq / cores / rate / qubits / wake）
- 3 成就（计算机科学家 / 量子先驱 / 机器人低语者）
- 604 方块 / 652 配方 / 644 纹理 / 1287 翻译键

### 质量保证
- ✅ 起名前查重：476 ID 零冲突（开写前就抓出 2 个撞名并改名）
- ✅ 静态初始化审计 564 方法零危险引用
- ✅ 冒烟 419 Ponder 条目零空页
- ✅ 生成器 v3 堵住历史坑；clean build 一次过，370 class

---
*v1.2.0-alpha2 build51a — Generated with WorkBuddy*
"""
rel = req(API + "/releases", "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.1.0-alpha1 (build 110a) — Alpha 2 计算机与数据处理",
    "body": body, "draft": False, "prerelease": True,
})
print("CREATED ALPHA:", rel["html_url"], "| prerelease:", rel["prerelease"])
upload = rel["upload_url"].split("{")[0]
for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*51a.jar") if "sources" not in f]
    assert found, v
    data = open(found[0], "rb").read()
    name = os.path.basename(found[0])
    r = urllib.request.Request(upload + "?name=" + name, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
