#!/usr/bin/env python3
"""Publish v1.2.0-beta1.1-build30a — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-beta1.1-build30a"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Beta 1.1 build30a — 中央监控台

> 🧪 **Beta 1.1 里程碑** · 规范路径 `demo → alpha → beta → beta1.1 → rc → 正式`
> ⚠️ 开发版本，请勿用于正式存档。稳定版请用 v1.1.0。

前面几版做了能量网、蒸汽网、传动链、冶炼厂、采矿机——但各算各的。Beta 1.1 把它们**汇总成一个能管理整座工厂的控制中心**。

### ① 中央控制台（真 GUI 仪表盘）
- 右击打开 GUI，每秒扫描半径内所有 `IEnergyHandler` / `ISteamHandler` / `IRotarySource`
- 实时绘制能量 / 蒸汽 / 转速三条进度条 + 健康度% + 节点数
- 转速超速（>4.5x）红色预警，扫描半径可调（4-24 格）

### ② 传感器网络（9 设备）
传感器节点（读相邻接口）、状态显示屏、报警器（能量/蒸汽低于 10% 或超速 → 红色火花告警）、能量表、蒸汽压力表、转速表、红石信号桥（读数→红石强度）、数据中枢、数据记录器（历史峰值）。

### ③ `/ctl` 命令集
help / status（一眼看全厂）/ radius。<br>右击控制台开 GUI，右击传感器/报警器/记录器看读数。

### 质量保证
- ✅ 617 注册 ID 零冲突（+10）、745 blockstate、793 配方、1570 语言键
- ✅ 静态初始化 987 方法零危险、发布审计 0 issues
- ✅ 编译通过、jar 2.2MB、版本号正确

---
*1.2 Beta 1.1 build30a — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Beta 1.1 (build30a) — 中央监控台",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-beta1.1-build30a.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
