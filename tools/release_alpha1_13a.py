#!/usr/bin/env python3
"""Publish v1.2.0-alpha1-build13a — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-alpha1-build13a"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Alpha 1 build13a — 纳米科技与分子制造

> 🧪 **Alpha 里程碑** · 1.2 版本线规范路径 `demo → alpha → beta → rc → 正式` 的第二个阶段
> ⚠️ 开发版本，请勿用于正式存档。稳定版请用 v1.1.0。

### 版本线位置

Demo 1（智能制造 4.0）已发布 → 当前 **Alpha 1**（纳米科技）。Beta / RC / 正式版尚未发布，不虚发。

### 新内容：纳米科技与分子制造（纯科技）

**10 个功能实体**（真实 BlockEntity + tick 逻辑）：
- 纳米装配器 / 纳米分解器 / 纳米制造机 / 分子复制机
- 纳米扫描仪 / 纳米注入器 / 纳米净化器 / 纳米合成器
- 纳米存储阵列 / 纳米主机

**4 个部件**：纳米催化剂 / 纳米过滤器 / 精密探针 / 分子键

**`/nano` 命令集**：help / status / power / tier

### 质量保证

- ✅ 583 注册 ID 零冲突（+14）
- ✅ 711 blockstate / 751 纹理 / 759 配方 / 1502 语言键
- ✅ 编译通过、jar 打包成功、发布审计 0 issues
- ✅ 版本线文档已更新（wiki/版本历史.md）

---
*1.2 Alpha 1 build13a — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Alpha 1 (build13a) — 纳米科技与分子制造",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-alpha1-build13a.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
