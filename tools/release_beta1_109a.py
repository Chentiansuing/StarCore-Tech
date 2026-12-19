#!/usr/bin/env python3
"""Publish v1.2.0-beta1-build109a — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-beta1-build109a"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Beta 1 build109a — 高速马达与传动系统

> 🧪 **Beta 里程碑深化** · 规范路径 `demo → alpha → beta → rc → 正式`
> ⚠️ 开发版本，请勿用于正式存档。稳定版请用 v1.1.0。

主人要的「高速马达等方块 + 功能更新」——这次做了一套真正咬合进传动链的旋转动力系统。

### ① 四级高速马达（红石信号调速）
- 高速马达 Mk.I：1.6x 转速 / Mk.II：2.8x / Mk.III：4.2x / 涡轮增压马达：5.0x
- 红石信号强度决定输出转速比例，转速平滑趋近目标值

### ② 八种传动部件
惯性飞轮（断电后惯性缓释储能）、变速齿轮箱（红石档位 0.5/1/2x）、电磁离合器、限速调速器、联轴器、转速表、精密轴承、高速转子——全部真实转速计算 + NBT 持久化。

### ③ 功能更新（方块联动）
- 公开 `IRotarySource` 接口（其他模组可接入）
- **20a 旋转传动轴**改为从 `IRotarySource` 继承转速
- **64a 蒸汽轮机**实现 `IRotarySource`
- 结果：高速马达 / 蒸汽轮机真正驱动整条传动链，跨系统联动

### ④ 其他
- `/spd help|chain` 命令集；转速火花环粒子（转得越快火花越密）

### 质量保证
- ✅ 607 注册 ID 零冲突（+12）、735 blockstate、783 配方、1550 语言键
- ✅ 静态初始化 943 方法零危险、发布审计 0 issues
- ✅ 编译通过、jar 2.1MB、版本号正确

---
*1.2 Beta 1 build109a — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Beta 1 (build109a) — 高速马达与传动系统",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-beta1-build109a.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
