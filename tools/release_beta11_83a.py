#!/usr/bin/env python3
"""Publish v1.2.0-beta1.1-build83a — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-beta1.1-build83a"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Beta 1.1 build83a — 智能物流仓储

> 🧪 **Beta 1.1 里程碑** · 规范路径 `demo → alpha → beta → beta1.1 → rc → 正式`
> ⚠️ 开发版本，请勿用于正式存档。稳定版请用 v1.1.0。

主人嫌最近"无聊"，这次做一个真正解决痛点的实用系统——像 AE2 那样把全基地物品存进一个统一账本，随处存取。

### ① 存储核心（统一物品账本）
- 全网络共享一个账本，同类物品可超堆叠计数（不是 64 上限）
- NBT 持久化，掉电不丢物品；相邻存储单元每个 +32 种类容量

### ② 自动存取
- **输入总线**：从面向的容器自动抽物品存进账本
- **输出总线**：按请求槽指定的物品从账本取出投进容器
- 过滤 / 分类 / 缓冲仓 / 物品链接 / 驱动仓 / 访问终端 / 控制器 配套

### ③ 请求终端（真 GUI）
显示网络种类数 / 总量 / 容量 / 单元数；按钮取 1 个或 64 个；Shift+点击背包一键存入全网。

### ④ 其他
- `/logi help|status` 命令集；存储核心有物品时冒青色数据流粒子

### 质量保证
- ✅ 629 注册 ID 零冲突（+12）、757 blockstate、805 配方、1594 语言键
- ✅ 静态初始化 1039 方法零危险、发布审计 0 issues
- ✅ 编译通过、jar 2.3MB、版本号正确

---
*1.2 Beta 1.1 build83a — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Beta 1.1 (build83a) — 智能物流仓储",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-beta1.1-build83a.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
