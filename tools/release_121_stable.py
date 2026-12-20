#!/usr/bin/env python3
"""Publish v1.2.1 STABLE Release (prerelease=False) + upload jar."""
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


TAG = "v1.2.1"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2.1 — 正式版 🎉

> ✅ **正式版**（prerelease=False）。1.2.1 补丁线正式发布，整合 pre1 + pre2 全部内容。

### 本版本内容（相对 v1.2.0）

- **性能深化**：统一粒子引擎（6 次扫描合 1 次 + 坐标 Mutable 零分配）、网络 BFS 去重、中央监控台扫描 Mutable 化。
- **O 键配置菜单**：进服通知 / 跳转项目地址 / 功率倍率 / 真空范围 / NPC 间隔，即时保存。
- **联系作者**：输入内容后异步真发邮件到作者邮箱——装了可选前置 SMTP Server API Addon 就直发，没装则降级打开邮件客户端，两种情况都本地日志兜底。
- **仓库维护**：旧 main（Beta3）归档为 `archive/main-beta3`，main 本体保留。

### 可选前置（独立仓库）

想用"真发邮件"功能，请安装 [SMTP Server API Addon](https://github.com/Chentiansuing/SMTP-Server-API-Addon)，当前 `1.1-alpha1`（P 键配置 GUI + 网易/QQ/Gmail/Outlook 等多邮箱预设 + 测试发送按钮）。不装也能正常游玩，只是联系作者会降级为打开系统邮件客户端。

### 质量保证

- 641 注册 ID 零冲突、769 blockstate、817 配方、1619 语言键
- 静态初始化审计 1091 方法零危险、发布审计 0 issues
- 编译通过（Java 17），jar 2.3MB，版本号正确写入 1.2.1

---
*1.2.1 — 正式版*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.2.1 — 正式版 🎉",
    "body": BODY, "draft": False, "prerelease": False,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.1.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=False | {fname} ({len(data):,} B)")
