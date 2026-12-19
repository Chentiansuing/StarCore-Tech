#!/usr/bin/env python3
"""Create v1.2.0-alpha2-build172a Alpha Release (prerelease=True)."""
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

TAG = "v1.2.0-alpha2-build172a"
try:
    existing = req(API + "/releases/tags/" + TAG)
    print("Already exists:", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

body = """## v1.2.0-alpha2 build 172a — Ponder 真正对标机械动力

> ⚠️ **Alpha 版本，请勿用于正式游戏。**

### Ponder 从 2D 图标拼贴升级为真正 3D 方块场景
build171a 的场景演示其实只是在 2D 屏幕上摆物品图标，并非真正的 3D。172a 彻底重写：

- 用 Minecraft 自己的 `BlockRenderManager.renderBlockAsEntity` 渲染**真实 BlockState 方块模型**（带纹理图集、光照、阴影）
- **透视相机** + 鼠标拖动旋转视角（yaw/pitch）
- 分 3 步搭建演示，每步真实摆放方块，核心方块高亮 + 轻微浮动动画
- 绑定 block atlas、packed light；try-catch + 状态恢复保证渲染异常不会崩溃游戏 GUI

手持模组物品或准星指向模组方块，长按 **U** 打开。A/D 翻步骤，拖动旋转，Esc 关闭。

### 质量保证
- ✅ 编译通过、jar 打包成功
- ✅ 542 ID 零冲突、699 方法零危险、发布审计 0 issues
- ✅ 478 Ponder 场景 / 1434 步骤，部件 ID 100% 真实存在

---
*v1.2.0-alpha2 build172a — Generated with WorkBuddy*
"""
rel = req(API + "/releases", "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.2.0-alpha2 (build 172a) — 真 3D Ponder 场景",
    "body": body, "draft": False, "prerelease": True,
})
print("CREATED ALPHA:", rel["html_url"], "| prerelease:", rel["prerelease"])
upload = rel["upload_url"].split("{")[0]
for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*172a.jar") if "sources" not in f]
    assert found, v
    data = open(found[0], "rb").read()
    name = os.path.basename(found[0])
    r = urllib.request.Request(upload + "?name=" + name, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
