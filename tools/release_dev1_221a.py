#!/usr/bin/env python3
"""Create v1.2.0-dev1-build221a Alpha Release (prerelease=True)."""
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

TAG = "v1.2.0-dev1-build221a"
try:
    existing = req(API + "/releases/tags/" + TAG)
    print("Already exists:", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

body = """## v1.2.0-dev1 build 221a — Dev 1.0 开发者工作集

> ⚠️ **开发版，请勿用于正式存档。**

### 可接入开发者 API
公开 `com.owner.techdemo.api` 包：`StarCoreApi` 门面 + `IEnergyHandler` + Energy/Machine/Registry 三个 Bridge。其他模组只用原版类型即可接入能量、识别机器、注册方块。API_VERSION=1，全部 null-safe。

### 马达与大型齿轮
三级马达 + 大型齿轮（传动枢纽）+ 传动轴 + 齿轮外壳，共 10 个真实 BlockEntity + 2 部件。

### 开发者工具
调试终端 / 能量探针 / 系统监视器 / 开发控制器 / 接线器 / 速度传感器，`/dev help|api|status|power|rpm` 命令集。

### 质量保证
- ✅ 554 ID 零冲突、682 blockstate 全齐
- ✅ 722 纹理 / 730 配方 / 1444 语言键
- ✅ 编译通过、jar 打包成功、发布审计 0 issues

---
*v1.2.0-dev1 build221a — Generated with WorkBuddy*
"""
rel = req(API + "/releases", "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.2.0-dev1 (build 221a) — Dev 1.0 开发者工作集",
    "body": body, "draft": False, "prerelease": True,
})
print("CREATED ALPHA:", rel["html_url"], "| prerelease:", rel["prerelease"])
upload = rel["upload_url"].split("{")[0]
for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*221a.jar") if "sources" not in f]
    assert found, v
    data = open(found[0], "rb").read()
    name = os.path.basename(found[0])
    r = urllib.request.Request(upload + "?name=" + name, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        json.loads(resp.read())
    print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
