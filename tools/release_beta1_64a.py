#!/usr/bin/env python3
"""Publish v1.2.0-beta1-build64a — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-beta1-build64a"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Beta 1 build64a — 蒸汽动力闭环

> 🧪 **Beta 里程碑深化** · 规范路径 `demo → alpha → beta → rc → 正式`
> ⚠️ 开发版本，请勿用于正式存档。稳定版请用 v1.1.0。

主人嫌最近"无聊"，这次做一个真正有资源循环、要玩家搭建的科技系统——蒸汽动力，而且直接接进 20a 的能量网络。

### 完整闭环
锅炉（燃料产蒸汽）→ 蒸汽管道（输送）→ 蒸汽轮机（蒸汽→电能，送进电网）→ 冷凝器（蒸汽→水桶回收）

### ① 蒸汽锅炉
煤/炭/原木燃烧产生蒸汽压力（4000 CAP）。右击锅炉加燃料，冒白烟 + 炉火粒子。

### ② 蒸汽管道
公开 `ISteamHandler` 接口（其他模组可接入），相邻 6 格蒸汽接口自动均衡输送，蒸汽粒子。

### ③ 蒸汽轮机发电机
消耗蒸汽 → 输出电能到相邻 `IEnergyHandler`（能量管道/电池），**直接接进 20a 电网**。转子角速度动画 + 火花粒子，累计发电量。

### ④ 冷凝器
蒸汽 → 水桶回收（40:1），形成资源闭环。

### 其他
- `/steam help|status|inject` 命令集；右击设备查看状态
- 纯客户端粒子用世界坐标+时间驱动，零网络开销

### 质量保证
- ✅ 595 注册 ID 零冲突（+4）、723 blockstate、771 配方、1526 语言键
- ✅ 静态初始化 891 方法零危险、发布审计 0 issues
- ✅ 编译通过、jar 2.1MB、版本号正确

---
*1.2 Beta 1 build64a — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Beta 1 (build64a) — 蒸汽动力闭环",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-beta1-build64a.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
