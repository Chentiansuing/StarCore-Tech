#!/usr/bin/env python3
"""Publish v1.2.0-beta1.1-build191a — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-beta1.1-build191a"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Beta 1.1 build191a — Command update（统一命令系统）

> 🧪 **Beta 1.1 里程碑** · 规范路径 `demo → alpha → beta → beta1.1 → rc → 正式`
> ⚠️ 开发版本，请勿用于正式存档。稳定版请用 v1.1.0。

30+ 个命令散落在 30 个 Events 文件里、帮助靠各自为政——这次把命令系统统一起来。

### ① 统一命令注册表 CommandRegistry
集中登记全部 30+ 命令的**类别 / 描述 / 用法 / 别名**，提供按类别分组、关键词搜索、统计查询。其他模块只需 register() 即可加入，无需改主命令代码。

### ② /starcore 主命令扩展
- `/starcore help [类别]` — 分类帮助（能源/工业/物流/监控/科技...）
- `/starcore list` — 列出全部命令
- `/starcore search <词>` — 跨名称/描述/用法搜索
- `/starcore stats` — 命令系统统计
- `/starcore version` / `/starcore modules` — 版本与模块状态

### ③ 其他
- `/sc` 短别名（help/list/version）
- 修复 Ponder 帮助里残留的旧"长按 W"提示（实际已改 U 键）
- 新子命令挂在已有 /starcore 节点上，避免同名根节点重复注册导致启动崩溃

### 质量保证
- ✅ 629 注册 ID 零冲突（命令更新，方块数不变）
- ✅ 静态初始化 1039 方法零危险、发布审计 0 issues
- ✅ 编译通过、jar 2.3MB、版本号正确

---
*1.2 Beta 1.1 build191a — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Beta 1.1 (build191a) — 统一命令系统",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-beta1.1-build191a.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
