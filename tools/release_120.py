#!/usr/bin/env python3
"""Publish v1.2.0 — the first canonical Demo milestone of 1.2.

Token from stdin. prerelease=False (stable release).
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


TAG = "v1.2.0"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## StarCore Tech v1.2.0 — STABLE RELEASE

> ✅ **正式版**（2026-12-20）· 完整走过 `demo → alpha → beta → beta1.1 → rc1 → rc2 → 正式`
> 推荐所有玩家使用此版本（Minecraft 1.20.1 Fabric）。

### 内容规模
641 方块/物品 + 817 配方 + 8 语言 + 478+ 条 Ponder 教程。

### 核心系统
- **多方块冶炼厂**：3×3×3 框架 + 真 GUI（输入/输出/燃料槽、进度、成型灯）
- **蒸汽动力闭环**：锅炉 → 蒸汽管道 → 轮机发电 → 冷凝回收
- **无线能量传输**：发射塔/接收器，频率配对 + 距离衰减 + 视线遮挡 + 可见能量束
- **智能物流仓储**：统一物品账本 + 分布式存储 + 输入/输出总线 + 请求终端
- **中央监控台**：真 GUI 仪表盘汇总全系统状态
- **高速马达与传动**：4 级马达 + 8 传动部件，接进传动链
- **动态机械**：传送带 / 能量管道 / 旋转轴 / 提取器
- **统一命令系统**：`/starcore help` 数据驱动帮助 + `/sc` 短别名
- 以及核电站 / 太空纪元 / 红石逻辑 / 智慧农业 / 公司帝国等经典内容

### 质量保证
- ✅ 641 注册 ID 零冲突、769 blockstate、817 配方、1618 语言键
- ✅ 静态初始化 1091 方法零危险、发布审计 0 issues
- ✅ 编译通过、jar 2.3MB、版本号与描述均正确注入

### 安装
将 jar 放入 `mods` 文件夹。依赖 Fabric Loader 0.15.11+ / Fabric API（MixinExtras 已内置）。
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2.0 — Stable Release",
    "body": BODY, "draft": False, "prerelease": False,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=False (STABLE) | {fname} ({len(data):,} B)")
