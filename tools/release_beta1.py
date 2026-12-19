#!/usr/bin/env python3
"""Publish v1.2.0-beta1-build01 — the first canonical Demo milestone of 1.2.

Token from stdin. prerelease=True (Demo is not a stable release).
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


TAG = "v1.2.0-beta1-build01"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Beta 1 build01 — 前沿工业系统

> 🧪 **Beta 里程碑** · 规范路径 `demo → alpha → beta → rc → 正式` 的第三个阶段
> ⚠️ 开发版本，请勿用于正式存档。稳定版请用 v1.1.0。

### 这次不是计数器方块——是有深度的玩法

主人反馈最近的纳米/智能制造「无聊」（放地上就是会发光的砖头）。Beta 1 彻底换新路子：

### ① 工业冶炼厂（3×3×3 多方块 + 真 GUI）
- 玩家必须实际搭建框架：核心周围 26 格里放够 **8 个外壳** 才成型（未成型会提示 NEED 8 CASINGS）
- 成型后**右击打开真 GUI**：4 输入槽 / 4 输出槽 / 1 燃料槽，带进度条、成型状态灯、冶炼计数
- **真配方**：矿石 → 对应锭（铁/金/铜/钻石/红石/煤），煤/炭驱动，库存 NBT 持久化

### ② 研究台（科技树 + 解锁）
- 5 级科技：基础冶金 → 高级熔炉 → 纳米基础 → 聚变理论 → 量子存储
- 知识点随时间积累（也可调试注入），消耗知识点解锁，进度 NBT 持久化
- `/frontier techlist` 查看科技树、`/frontier tech <0-4>` 解锁

### ③ 深层采矿机（实用机器）
- 煤炭驱动、钻头磨损停机（`/frontier repair` 修复）、深度循环探查、27 格大库存
- 真正挖掉下方方块并把掉落物存进库存

### 质量保证
- ✅ 587 注册 ID 零冲突（+4）、715 blockstate、755 纹理、763 配方
- ✅ 编译通过、jar 打包成功、发布审计 0 issues
- ✅ 版本线文档已更新（wiki/版本历史.md：Beta 1 阶段）

---
*1.2 Beta 1 build01 — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Beta 1 (build01) — 前沿工业系统",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-beta1-build01.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
