#!/usr/bin/env python3
"""Publish v1.3-prototype1 GitHub Release (prerelease=True) + upload jar."""
import sys, json, os, urllib.request, urllib.error

TOKEN = sys.stdin.read().strip()
if not TOKEN:
    print("ERROR: token not provided via stdin"); sys.exit(1)

API = "https://api.github.com/repos/Chentiansuing/StarCore-Tech/releases"
H = {"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json",
     "User-Agent": "WorkBuddy"}
opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(opener)


def req(url, method="GET", data=None, headers=None):
    h = dict(H)
    if headers: h.update(headers)
    body = json.dumps(data, ensure_ascii=False).encode() if data is not None else None
    r = urllib.request.Request(url, data=body, method=method, headers=h)
    with urllib.request.urlopen(r, timeout=90) as resp:
        out = resp.read()
        return json.loads(out) if out else {}


TAG = "v1.3-prototype1"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.3-prototype1 — 绿石系统 + 新科技机械 🧪

> 🧪 1.3 版本线原型首发。⚠️ **缺少前置库会崩溃拒绝启动。**

### ① 绿石系统（真正超越红石）

| 特性 | 红石 | 绿石 |
|---|---|---|
| 传播速度 | 1 格 / 2 tick | **1 格 / tick** |
| 衰减 | 每格 -1，到 0 | 每格 -1，**保底 12** |
| 连接方向 | 仅水平 | **六向全连接** |
| 单段距离 | 15 格 | **32 格** |
| 抗串扰 | 邻线串扰 | **绿石网独立** |

方块：绿石火把 / 线 / 中继器 / 比较器 / 活塞 / 灯 / 压力板 + 粉 / 锭 / 块。命令 `/greenstone`。分布式信号算法，每根线每 tick 读六邻，O(6)/线/tick。

### ② 9 类新科技机械

热度火把 / 海拔计 / 温度计 / 无人机 / 机器人 / 传动盒 / 屏幕 / 传送带 / 吸附式机械臂 + 3 部件（热能核心/传感器阵列/伺服马达）。每个都有真实 tick 逻辑与 NBT。命令 `/p13`。

### ③ 清理不符主题方块

删除唱片 / 自行车 / 玩具核弹 / 路牌 / 霓虹招牌等纯装饰方块，保持纯科技主题。

### ④ 前置库改硬依赖（缺即崩溃）

`smtpserverapiaddon` 从 `suggests` 移入 `depends`（`>=1.0.0`）。**启动前必须安装 [SMTP Server API Addon](https://github.com/Chentiansuing/SMTP-Server-API-Addon)**，缺少时 Fabric 直接拒绝启动并崩溃。

### 质量保证
- 656 注册 ID 零冲突、787 blockstate、836 配方、1661 语言键
- 静态初始化 1165 方法零危险、发布审计 0 issues
- 编译通过（Java 17），jar 2.4MB

---
*1.3-prototype1 — 绿石系统 + 新科技机械*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.3-prototype1 — 绿石系统 + 新机械",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.3-prototype1.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
