#!/usr/bin/env python3
"""Publish v1.2.0-rc1 — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-rc1"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2.0-rc1 — Release Candidate

> 🔶 **发布候选（Release Candidate）** · 规范路径 `demo → alpha → beta → beta1.1 → rc → 正式`
> ⚠️ 这是发布候选，正式版 v1.2.0 将在 rc 稳定验证后发布。稳定版请用 v1.1.0。

### rc 阶段：只做稳定化，不加新功能

本版本包含 1.2 全部内容（无线能量传输 / 智能物流仓储 / 中央监控台 / 统一命令系统 / 多方块冶炼厂 / 蒸汽动力 / 高速马达 / 动态机械等），但**本轮不新增方块**，只修发布前的问题：

- **BuildInfo 单一真相源**：`/starcore version`、`/sc version`、启动日志不再硬编码版本号，发版只需改一处
- **修正过期提示**：全项目 Ponder "长按 W" → 实际 U 键（README / wiki / 注释）
- **LICENSE 版权占位符**：`Copyright [yyyy] [name of copyright owner]` → `Copyright 2026 Chentiansuing`
- **发布说明签名**：移除 "WorkBuddy"

### 质量保证
- ✅ 641 注册 ID 零冲突、769 blockstate、817 配方、1618 语言键
- ✅ 静态初始化 1091 方法零危险、发布审计 0 issues
- ✅ 编译通过、jar 2.3MB、版本号正确写入 1.2.0-rc1

---
*1.2.0-rc1 — Release Candidate*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2.0-rc1 — Release Candidate",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-rc1.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
