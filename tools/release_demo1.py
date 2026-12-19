#!/usr/bin/env python3
"""Publish v1.2.0-demo1-build01 — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-demo1-build01"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Demo 1 — 智能制造 4.0

> 🎬 **Demo 里程碑** · 1.2 版本线重建后的第一个规范 Demo
> ⚠️ 开发里程碑，请勿用于正式存档。稳定版请用 v1.1.0。

### 版本线说明

1.2 版本线已重建为规范路径：`demo → alpha → beta → rc → 正式`。
本构建是 **Demo 1**，此前散乱的 alpha2/dev1 构建已归入历史 alpha 阶段。
Beta / RC / 正式版尚未发布，不会跳阶段虚发。

### 新内容：智能制造 4.0（纯科技）

**10 个功能实体**（真实 BlockEntity + tick 逻辑）：
- 智能工厂核心（统管产线、统计在线设备与总产能）
- 自动装配机 · 质量检测站 · 激光切割机 · CNC 加工中心
- 智能传送枢纽 · 工业机器人臂 · AGV 调度器
- 预测性维护 · 中央控制系统

**5 个部件**：传感器节点 / 伺服电机 / 精密轴承 / 控制面板 / 电源转换器

**`/demo` 命令集**：help / status / power / rpm

### 质量保证

- ✅ 569 注册 ID 零冲突（+15）
- ✅ 697 blockstate / 737 纹理 / 745 配方 / 1474 语言键
- ✅ 编译通过、jar 打包成功、发布审计 0 issues
- ✅ 版本线文档已重建（wiki/版本历史.md）

---
*1.2 Demo 1 build01 — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Demo 1 (build01) — 智能制造 4.0",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-demo1-build01.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
