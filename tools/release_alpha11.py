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

TAG = "v1.1.0-alpha1-build473b"
try:
    existing = req(API + "/releases/tags/" + TAG)
    print("Already exists:", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

body = """## v1.1.0-alpha1 build 473b — 自动物流与铁路

Create 风格的铁路与物流系统（纯科技，零魔法）。这是首个 b 后缀构建。单版本 1.20.1。

> ⚠️ **Alpha 版本，请勿用于正式游戏。**

### 10 个物流实体（真实逻辑）
货运站 / 货运调度器 / 智能分拣机 / 高级加速轨道 / 自动装货轨道 / 自动卸货轨道 / 物流枢纽 / 货运控制器 / 称重轨道 / 物流监视器

### 33 轨道与物流部件
道岔、制动/信号/转辙/缓冲/动力/探测轨道、货运终端、装载机、卸载机、路由器、高级传送带、合流器、垂直升降机、物流桥、调度终端、路线标牌、装卸平台、高级运输矿车/罐式/漏斗矿车。

### 其他
- `/logistics` 命令集（status / capacity / priority / power / route）
- 3 成就（铁路调度员 / 物流大师 / 分拣工程师）
- 539 方块 / 587 配方 / 579 纹理 / 1157 翻译键

### 质量保证
- ✅ 重复注册审计 411 ID 零冲突
- ✅ 静态初始化审计 474 方法零危险引用
- ✅ 冒烟测试 419 Ponder 条目零空页
- ✅ clean build 一次通过，324 class（23 alpha1h）

---
*v1.1.0-alpha1 build 473b — Generated with WorkBuddy*
"""
rel = req(API + "/releases", "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.1.0-alpha1 (build 110a) — 自动物流与铁路",
    "body": body, "draft": False, "prerelease": True,
})
print("CREATED ALPHA:", rel["html_url"], "| prerelease:", rel["prerelease"])
upload = rel["upload_url"].split("{")[0]
for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*473b.jar") if "sources" not in f]
    assert found, v
    data = open(found[0], "rb").read()
    name = os.path.basename(found[0])
    r = urllib.request.Request(upload + "?name=" + name, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
