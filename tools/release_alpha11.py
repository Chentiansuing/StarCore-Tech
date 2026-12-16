#!/usr/bin/env python3
"""Create v1.1.0-alpha1-build106a Alpha Release (prerelease=True)."""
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

TAG = "v1.2.0-alpha2-build15a"
try:
    existing = req(API + "/releases/tags/" + TAG)
    print("Already exists:", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

body = """## v1.2.0-alpha2 build 15a — Alpha 2 先进发电与智能电网

**Alpha 2 新纪元的第一个构建！** 版本系列从 1.1.0-alpha1 跨到 1.2.0-alpha2，build 计数重置为 15a。纯科技，零魔法。

> ⚠️ **Alpha 版本，请勿用于正式游戏。**

### 10 个电网实体（真实逻辑）
燃气轮机MK2 / 太阳能阵列MK2 / 电网变压器 / 电网分配器 / 智能电表 / 断路器 / 电池组 / 电网控制器 / 能源存储核心 / 电网监视器

- 燃气轮机燃烧燃料发电；太阳能随日照/天气变化
- 电网控制器聚合全网卡电，断路器过载自动跳闸
- 电池组充放电统计，能源核心超大缓存

### 23 电网部件
聚变发电机MK4、风力/水力涡轮机MK2、地热发电机、高压电塔、变电所、电容组、逆变器/整流器/变流器/稳压器、能量放大器/路由器等。

### 其他
- `/grid` 命令集（status / ratio / channels / limit / reset）
- 3 成就（电网架构师 / 电力大亨 / 电网卫士）
- 572 方块 / 620 配方 / 612 纹理 / 1223 翻译键

### 质量保证
- ✅ 重复注册审计 444 ID 零冲突
- ✅ 静态初始化审计 519 方法零危险引用
- ✅ 冒烟 419 Ponder 条目零空页
- ✅ clean build 成功，347 class（23 alpha2a）

---
*v1.2.0-alpha2 build15a — Generated with WorkBuddy*
"""
rel = req(API + "/releases", "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.1.0-alpha1 (build 110a) — Alpha 2 先进发电与智能电网",
    "body": body, "draft": False, "prerelease": True,
})
print("CREATED ALPHA:", rel["html_url"], "| prerelease:", rel["prerelease"])
upload = rel["upload_url"].split("{")[0]
for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*15a.jar") if "sources" not in f]
    assert found, v
    data = open(found[0], "rb").read()
    name = os.path.basename(found[0])
    r = urllib.request.Request(upload + "?name=" + name, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
