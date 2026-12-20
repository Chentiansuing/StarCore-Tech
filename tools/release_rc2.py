#!/usr/bin/env python3
"""Publish v1.2.0-rc2 — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-rc2"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2.0-rc2 — Release Candidate 2

> 🔶 **发布候选第二轮** · 规范路径 `demo → alpha → beta → beta1.1 → rc → 正式`
> ⚠️ rc 阶段只做稳定化，正式版 v1.2.0 将在 rc 验证通过后发布。

### 本轮修了什么（玩家可见的假信息）

- **`/starcore info`**：以前显示过时的 "Alpha 1 — 59 方块/物品, 7 种语言"，现在显示真实的 **1.2.0-rc2 / 641 方块 / 817 配方 / 8 语言**（统一走 BuildInfo）
- **加入服务器欢迎语**：从 "Alpha 1 已加载" 改成真实版本号
- **模组描述**：`fabric.mod.json` 之前写死 "v1.0.0 正式版 | 282 方块" —— 现在是 gradle 动态注入的真实版本
- **Ponder 索引书**：之前写 "长按 W / 翻页书 / 445 条" —— 改为真实的 **U 键 / 3D 场景演示 / 478 条**
- **BuildInfo** 增加 BLOCKS/RECIPES/LANGUAGES 常量，PHASE 更新为 RC2

### 质量保证
- ✅ 641 注册 ID 零冲突、769 blockstate、817 配方、1618 语言键
- ✅ 静态初始化 1091 方法零危险、发布审计 0 issues
- ✅ 编译通过、jar 2.3MB、版本号与描述均正确注入 1.2.0-rc2

---
*1.2.0-rc2 — Release Candidate 2*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2.0-rc2 — Release Candidate 2",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-rc2.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
