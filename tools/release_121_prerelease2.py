#!/usr/bin/env python3
"""Publish v1.2.1-prerelease2 GitHub Release (prerelease=True) + upload jar."""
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


TAG = "v1.2.1-prerelease2"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2.1-prerelease2 — 第二轮提速 + 配置菜单 + 联系作者

> 🧪 补丁预发布。⚠️ 稳定版请使用 v1.2.0。

### ① 服务端性能再优化
- **网络 BFS 去重**：`NetworkManager.findNetwork` 原对每个节点的每个方向重复调用两次 `getNode()`，改为每节点只查一次、邻格坐标用 `BlockPos.Mutable` 复用。
- **中央监控台**：扫描改用 `BlockPos.Mutable`，消除每秒上千个 `BlockPos` 分配。

### ② 游戏内配置菜单（O 键）
新增 `ConfigScreen`，O 键打开，可直接调整：进服更新通知、跳转项目地址（高级）、全局功率倍率、真空范围、NPC 工作间隔。改动即时保存到 `config/starcoretech.properties`。

### ③ 联系作者（真发邮件）
配置菜单内"联系作者"按钮：输入内容后——
- 装了前置模组 **SMTP Server API Addon** → 通过它异步真发邮件到 `abcdefgabcdefg2026@yeah.net`（FormSubmit 免密中继 / 标准 SMTP 双通道可切换）。
- 没装前置 → 降级为打开系统邮件客户端预填内容。
- 两种情况都把内容写入 `config/starcoretech-contact-log.txt` 兜底。

前置模组独立 Release：`smtp-api-addon-v1.0.0`。**要真发邮件请同时安装它。**

### ④ 仓库维护
归档旧 main（Beta3）为 `archive/main-beta3` 分支 + tag，main 本体保留不删。

### 质量保证
- 641 注册 ID 零冲突、817 配方、静态初始化零危险、发布审计 0 issues
- 编译通过（Java 17），jar 版本号正确写入 1.2.1-prerelease2
- 内容规模与 v1.2.0 一致，不新增方块

---
*1.2.1-prerelease2 — 第二轮提速 + 配置菜单 + 联系作者*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2.1-prerelease2 — 配置菜单 + 联系作者",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.1-prerelease2.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
