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

TAG = "v1.2.0-alpha2-build103a"
try:
    existing = req(API + "/releases/tags/" + TAG)
    print("Already exists:", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

body = """## v1.2.0-alpha2 build 103a — 量子存储与物质压缩

Alpha 2 第三弹：量子存储与物质压缩（纯科技，零魔法）。

> ⚠️ **Alpha 版本，请勿用于正式游戏。**

### 10 个量子实体（真实逻辑）
量子存储核心 / 量子驱动器 / 量子纠缠器 / 物质压缩器 / 虚空压缩机 / 维度仓 / 奇点核心 / 空间锚点 / 相位调节器 / 量子终端

- 存储核心聚合周围量子驱动器的容量与占用
- 物质压缩器有倍率与处理计数，虚空压缩机按比例压缩
- 奇点核心有质量/约束/事件计数，空间锚记录坐标

### 33 方块
1M/4M/16M 量子单元、压缩舱/力场/矩阵、致密方块、无限箱子/储罐、奇点约束舱/发电机、虚空存储、相位存储、物质解压器/扫描仪等。

### 其他
- `/quantum` 命令集（status / factor / ratio / phase / tier）
- 3 成就（量子架构师 / 奇点驯服者 / 虚空压缩师）
- 637 方块 / 685 配方 / 677 纹理 / 1353 翻译键

### 质量保证
- ✅ 起名前查重：509 ID 零冲突
- ✅ 静态初始化审计 654 方法零危险引用
- ✅ 冒烟 419 Ponder 条目零空页
- ✅ clean build 一次过，393 class（23 alpha2c）
- ✅ 审计发现的 33 条缺失翻译已补全

---
*v1.2.0-alpha2 build103a — Generated with WorkBuddy*
"""
rel = req(API + "/releases", "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.1.0-alpha1 (build 110a) — Alpha 2 量子存储与物质压缩",
    "body": body, "draft": False, "prerelease": True,
})
print("CREATED ALPHA:", rel["html_url"], "| prerelease:", rel["prerelease"])
upload = rel["upload_url"].split("{")[0]
for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*103a.jar") if "sources" not in f]
    assert found, v
    data = open(found[0], "rb").read()
    name = os.path.basename(found[0])
    r = urllib.request.Request(upload + "?name=" + name, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
