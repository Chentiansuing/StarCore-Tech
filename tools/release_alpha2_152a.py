#!/usr/bin/env python3
"""Create v1.2.0-alpha2-build152a Alpha Release (prerelease=True)."""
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

TAG = "v1.2.0-alpha2-build152a"
try:
    existing = req(API + "/releases/tags/" + TAG)
    print("Already exists:", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

body = """## v1.2.0-alpha2 build 152a — 聚变能源与粒子物理

Alpha 2 第四弹：聚变能源与粒子物理（纯科技，零魔法）。

> ⚠️ **Alpha 版本，请勿用于正式游戏。**

### 10 个聚变/粒子实体（真实逻辑）
托卡马克反应堆 / 粒子加速器 / 粒子对撞机 / 聚变发电机 / 等离子体约束器 / 同步辐射源 / 中子束发生器 / 反物质约束器 / 磁约束线圈 / 粒子探测器

- 托卡马克：周围磁线圈数量决定等离子体密度、温度与约束稳定性
- 粒子加速器：射频腔数量决定能量/速度，速度上限光速
- 反物质约束：质量随时间增长，约束不足会触发湮灭计数

### 33 方块
聚变燃料仓、氘/氚储罐、真空室、超导磁体、能量提取器、等离子冷却回路、聚变辐射屏蔽、粒子源、聚焦透镜、偏转磁铁、束流管道、探测器阵列、力场发生器、谐振腔、射频腔、低温泵、聚变热交换器、聚变涡轮机、稳压器、粒子过滤器、衰变池、湮灭室等。

### 其他
- `/fusion` 命令集（status / current / efficiency / luminosity / intensity）
- 33 条 Ponder 思索教程（手持物品长按 W）
- 670 方块 / 718 配方 / 710 纹理

### 质量保证
- ✅ 542 ID 零冲突、670 blockstate 全齐
- ✅ 静态初始化审计 654 方法零危险引用
- ✅ 33 条新 Ponder 教程零空页
- ✅ 8 种语言翻译键全补齐

---
*v1.2.0-alpha2 build152a — Generated with WorkBuddy*
"""
rel = req(API + "/releases", "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.2.0-alpha2 (build 152a) — 聚变能源与粒子物理",
    "body": body, "draft": False, "prerelease": True,
})
print("CREATED ALPHA:", rel["html_url"], "| prerelease:", rel["prerelease"])
upload = rel["upload_url"].split("{")[0]
for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*152a.jar") if "sources" not in f]
    assert found, v
    data = open(found[0], "rb").read()
    name = os.path.basename(found[0])
    r = urllib.request.Request(upload + "?name=" + name, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
