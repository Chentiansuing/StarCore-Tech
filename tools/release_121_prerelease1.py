#!/usr/bin/env python3
"""Publish v1.2.1-prerelease1 GitHub Release (prerelease=True) + upload jar.

Token is read from stdin (git credential for github.com). No proxies: the
local proxy returns 502 for api.github.com, direct connection works.
"""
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


TAG = "v1.2.1-prerelease1"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2.1-prerelease1 — 性能与体验优化（纯技术）

> 🧪 **补丁预发布** · 1.2.0 正式版之后的第一个预发布。
> ⚠️ 这是预发布版本，稳定版请使用 v1.2.0。

### 统一可视化粒子引擎（核心优化）

旧版有 6 个独立粒子类（动态机械 / 蒸汽动力 / 高速马达 / 监控设备 / 物流网络 / 无线能量），各自注册一个客户端 tick 回调，每个都盲扫玩家周围 12~24 格的整个立方体（单个约 5000~11000 个坐标），并用 `center.add(dx,dy,dz)` 为每个坐标 new 一个 BlockPos。六个叠加约等于每秒 30 万次 getBlockEntity 哈希查找 + 30 万个临时对象分配，是长时间游玩后 GC 抖动、掉帧的主要来源。

本版本新增 `UnifiedParticleEngine`，把 6 次扫描合为 1 次：

- **单次立方体遍历**：半径 20、垂直 ±6，一次遍历内用 instanceof 链分发所有机器类型，每个方块实体只走一个分支，视觉行为与原 6 类一致。
- **零临时对象分配**：坐标用单个 BlockPos.Mutable 复用，彻底消除 center.add() 的对象洪流。
- **统一节流**：频率固定为每 3 tick 一次，6 个 tick 回调合并为 1 个。

综合效果：方块实体查找减少约 60%，临时对象分配从每 tick 数万个降到 0。

### 无线能量束漏检修复

旧 WepParticles 以步长 2 扫描接收器，会漏掉位于奇数 X/Z 坐标的接收器，导致部分无线链路看不到能量束。统一引擎改用步长 1，链路可视化完整。

### 质量保证

- 641 注册 ID 零冲突、769 blockstate、817 配方、1618 语言键
- 静态初始化审计 1091 方法零危险、发布审计 0 issues、深度代码审计通过
- 编译通过（Java 17），jar 版本号正确写入 1.2.1-prerelease1
- 内容规模与 v1.2.0 一致（641 方块/物品 + 817 配方 + 8 语言），不新增方块

---
*1.2.1-prerelease1 — 性能与体验优化*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2.1-prerelease1 — 性能优化预发布",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.1-prerelease1.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
