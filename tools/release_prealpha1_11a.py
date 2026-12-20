#!/usr/bin/env python3
"""Publish v1.3-prealpha1-build11a GitHub Release (prerelease=True) + upload jar."""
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


TAG = "v1.3-prealpha1-build11a"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.3 Pre-Alpha 1 · build 11a 🧪

> 1.3 Pre-Alpha 1 首发。⚠️ **缺少前置库会崩溃拒绝启动。**

### 8 类新科技方块（真实 tick 逻辑）
- **传动杆**：链式传递旋转动力（IRotarySource），统计转速/扭矩/传递次数
- **步骤记录器**：记录附近玩家步数与红石脉冲
- **摄像机**：扫描视野内实体，红石触发拍照计数
- **中级机箱**：统计相邻容器物品数，27 格存储
- **游戏机**：小游戏状态机（分数/关卡/生命），红石投币
- **组装机床**：精密加工进度条，完成产出计数
- **组装机器**：多方块组装，统计相邻部件，够 3 个开始组装
- **晶体管**：高速红石信号放大/开关

### 5 部件
晶体管阵列 / 光盘 / 伺服齿轮 / 精密电路板 / 镜头组。命令 `/prealpha1`。

### 质量保证
- 717 注册 ID 零冲突（修复后的审计脚本 reg+register 双匹配把关）
- 816 blockstate、865 配方、1719 语言键
- 发布审计 0 issues、编译通过（Java 17）
- 硬前置 SMTP Server API Addon 保持
- 独立包 `prealpha1`，不重跑旧脚本，杜绝 prototype2 的重复注册问题重演

---
*1.3 Pre-Alpha 1 build 11a*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.3 Pre-Alpha 1 · build 11a",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.3-prealpha1-build11a.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
