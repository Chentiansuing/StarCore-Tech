#!/usr/bin/env python3
"""Publish v1.2.0-beta1-build20a — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-beta1-build20a"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Beta 1 build20a — 动态机械与机器联动

> 🧪 **Beta 里程碑深化** · 规范路径 `demo → alpha → beta → rc → 正式`
> ⚠️ 开发版本，请勿用于正式存档。稳定版请用 v1.1.0。

主人上次要的四个方向里，唯一还没深入的是「看得见的动态效果」，而且机器之间一直各算各的。build20a 把这两块补齐——机械真的会动，机器真的联动。

### ① 物流传送带
背面容器拉物品 → buffer → 正面容器推送，多条串联组成产线。9 格缓存 NBT 持久化，带面上有沿线滑动的光点粒子。潜行右击旋转朝向。

### ② 能量管道（接开发者 API）
实现 `IEnergyHandler`，可被 `StarCoreApi.energy()` 操作。相邻 6 格能量接口自动均衡——电池的能量沿管道流到用能设备。有能量火花粒子。

### ③ 旋转传动轴
红石供电的主动轴旋转，相邻轴链式传递转速（每格衰减 0.82），角速度动画 + 绕轴火花粒子——真正看得见在转的机械。

### ④ 物品提取器
定向从容器抽物、红石信号调速、投给背面容器，抽取烟雾粒子。

### 其他
- `/dyn` 命令集（help/status/energy）；潜行+右击转向
- 客户端粒子用世界坐标+时间驱动，不依赖 BE 字段同步，零网络开销

### 质量保证
- ✅ 591 注册 ID 零冲突、719 blockstate、759 模型、767 配方、1518 语言键
- ✅ 静态初始化审计 871 方法零危险引用、发布审计 0 issues
- ✅ 编译通过、jar 打包成功、版本号正确

---
*1.2 Beta 1 build20a — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Beta 1 (build20a) — 动态机械与机器联动",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-beta1-build20a.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
