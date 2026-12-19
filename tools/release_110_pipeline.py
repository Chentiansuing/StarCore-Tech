#!/usr/bin/env python3
"""Publish the proper 1.1.0 release pipeline: beta -> rc1 -> stable.

Token from stdin (never stored/logged). Each stage uploads the matching jar
(rebranded from the real 1.1 alpha1 build473b content).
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


COMMON = """## StarCore Tech v1.1.0

> 科技 / 自动化大型 Minecraft Fabric 模组 · **正式发布线**
> 仅支持 Minecraft 1.20.1 · Fabric Loader 0.15.11+ · Java 17

### 1.1 主要内容
从 1.0.0 正式版之后的 1.1 系列（build 106a → 473b）全部整合：

- **智慧农业与机器人**（106a）：智能农场自动种植/收割、AI 核心、无人机平台
- **量大管饱 2.0**（110a）：核电站 MK2、传动系列、摇杆、红石随机器、滑轮、铁箱、铝系列、打印机、路牌、生态肥料、快风扇
- **太空纪元**（157a）：火箭发射台、空间站、深空雷达、氧气发生器、月球提取器
- **红石与纹理特大更新**（193a）：8 红石功能实体、40 红石电路方块、450 张纹理升级
- **精密控制与物流时序**（203a）：9 精密控制实体、17 部件、`/control` 命令集
- **矿石深加工与化工流水线**（302a）：10 化工实体、27 方块、`/chemistry` 命令集
- **智能存储网络**（379a）：10 网络实体、存储单元、22 部件、`/network` 命令集（AE2 风格）
- **自动物流与铁路**（473b）：10 物流实体、33 轨道与物流部件、`/logistics` 命令集（Create 风格）

### 内容规模
540 方块 / 579 纹理 / 324 Java 类 / 8 种语言 / Ponder 教程系统。

### 依赖
Fabric API（必需）· MixinExtras 已内置 · 仅 1.20.1（1.20.4 支持已移除）。

---
*StarCore Tech v1.1.0 — Generated with WorkBuddy*
"""

STAGES = [
    ("v1.1.0-beta", "StarCore Tech v1.1.0-beta — 公开测试候选",
     "assets/starcore-tech-fabric-1.20.1-1.1.0-beta.jar", True,
     "## v1.1.0-beta — 公开测试\n\n1.1 系列（106a→473b）整合后的公开测试版。\n\n" + COMMON),
    ("v1.1.0-rc1", "StarCore Tech v1.1.0-rc1 — 发布候选",
     "assets/starcore-tech-fabric-1.20.1-1.1.0-rc1.jar", True,
     "## v1.1.0-rc1 — 发布候选\n\n正式版前的最终候选，内容等同 1.1.0 正式版。\n\n" + COMMON),
    ("v1.1.0", "StarCore Tech v1.1.0 — 正式版 🎉",
     "assets/starcore-tech-fabric-1.20.1-1.1.0-official.jar", False,
     COMMON),
]

for tag, name, jar, prerelease, body in STAGES:
    try:
        existing = req(API + "/tags/" + tag)
        print(f"SKIP {tag}: already exists ({existing['html_url']})")
        continue
    except urllib.error.HTTPError as e:
        if e.code != 404:
            raise

    rel = req(API, "POST", {
        "tag_name": tag, "target_commitish": "Future-Platform",
        "name": name, "body": body,
        "draft": False, "prerelease": prerelease,
    })
    upload = rel["upload_url"].split("{")[0]
    data = open(jar, "rb").read()
    fname = os.path.basename(jar)
    r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"CREATED {tag}: {rel['html_url']} | prerelease={prerelease} | {fname} ({len(data):,} B)")

print("1.1.0 pipeline done.")
