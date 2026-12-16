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

TAG = "v1.1.0-alpha1-build379a"
try:
    existing = req(API + "/releases/tags/" + TAG)
    print("Already exists:", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

body = """## v1.1.0-alpha1 build 379a — 智能存储网络

AE2 风格的智能存储与自动合成网络（纯科技，零魔法）。单版本 1.20.1。

> ⚠️ **Alpha 版本，请勿用于正式游戏。**

### 10 个网络实体（真实逻辑）
网络存储核心 / 存储驱动器 / 网络控制器 / 自动合成核心 / 合成处理器 / 物品接口 / 模式编码器 / 频道路由器 / 网络终端 / 网络能量单元

### 存储与部件
- 4K / 16K / 64K 存储单元
- 22 网络部件：物品/流体存储总线、高级线缆、无线接入/网桥、导入导出总线、合成单元/加速器/监视器、安全/合成终端、驱动仓等

### 其他
- `/network` 命令集（status / channels / tier / speed / channel）
- 3 成就（网络架构师 / 自动合成师 / 存储工程师）
- 506 方块 / 554 配方 / 546 纹理 / 1091 翻译键

### 质量保证（延续防崩溃三件套）
- ✅ 重复注册审计 378 ID 零冲突
- ✅ 静态初始化审计 429 方法零危险引用
- ✅ 运行时冒烟 419 Ponder 条目零空页
- ✅ clean build 成功，301 class（24 alpha1g）

---
*v1.1.0-alpha1 build 379a — Generated with WorkBuddy*
"""
rel = req(API + "/releases", "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.1.0-alpha1 (build 110a) — 智能存储网络",
    "body": body, "draft": False, "prerelease": True,
})
print("CREATED ALPHA:", rel["html_url"], "| prerelease:", rel["prerelease"])
upload = rel["upload_url"].split("{")[0]
for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*379a.jar") if "sources" not in f]
    assert found, v
    data = open(found[0], "rb").read()
    name = os.path.basename(found[0])
    r = urllib.request.Request(upload + "?name=" + name, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
