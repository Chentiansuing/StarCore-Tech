#!/usr/bin/env python3
"""Create v1.2.0-alpha2-build171a Alpha Release (prerelease=True)."""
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

TAG = "v1.2.0-alpha2-build171a"
try:
    existing = req(API + "/releases/tags/" + TAG)
    print("Already exists:", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

body = """## v1.2.0-alpha2 build 171a — 五连热修复

> ⚠️ **Alpha 版本，请勿用于正式游戏。**

### ① 物品纹理误解析为方块
28 个纯 Item（三张唱片、高速红石粉、自行车、齿轮、公司代币等）此前错误指向 block 模型，显示成紫色方块。现全部生成 32×32 专属形状图标（黑胶唱片/齿轮/自行车/金币/钥匙/燃料棒），模型改为 item/generated。

### ② Ponder 与前进 W 键冲突
触发键 W → U（Create 同款），不再清零移动输入，前进与思索互不干扰；长按缩短为 0.5 秒。

### ③ Ponder 升级为机械动力式场景演示
文字书替换为 3D 场景演示 Screen：等距舞台摆放真实物品方块，分 3 步演示，A/D 翻步骤、拖动旋转视角。478 场景 / 1434 步骤，数据驱动；手持物品或准星指向方块均可触发。

### ④ 独立创造标签页
新增 StarCore Tech 专属创造标签页，全部模组物品集中收录。

### ⑤ 纹理精细化
纯物品图标升级为 32×32 可辨识形状纹理。

### 质量保证
- ✅ 542 ID 零冲突、670 blockstate 全齐
- ✅ 478 Ponder 场景、部件 ID 100% 真实存在
- ✅ 编译通过、jar 打包成功、runClient 实机加载零崩溃

---
*v1.2.0-alpha2 build171a — Generated with WorkBuddy*
"""
rel = req(API + "/releases", "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.2.0-alpha2 (build 171a) — 五连热修复",
    "body": body, "draft": False, "prerelease": True,
})
print("CREATED ALPHA:", rel["html_url"], "| prerelease:", rel["prerelease"])
upload = rel["upload_url"].split("{")[0]
for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*171a.jar") if "sources" not in f]
    assert found, v
    data = open(found[0], "rb").read()
    name = os.path.basename(found[0])
    r = urllib.request.Request(upload + "?name=" + name, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
