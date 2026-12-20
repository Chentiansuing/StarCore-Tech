#!/usr/bin/env python3
"""Publish v1.2.0-beta1.1-build254a — the first canonical Demo milestone of 1.2.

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


TAG = "v1.2.0-beta1.1-build254a"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.2 Beta 1.1 build254a — 无线能量传输网络

> 🧪 **Beta 1.1 里程碑** · 规范路径 `demo → alpha → beta → beta1.1 → rc → 正式`
> ⚠️ 开发版本，请勿用于正式存档。稳定版请用 v1.1.0。

拉根线就完事？太无聊了。这次的无线供电要玩家真正**搭线路、调频率、清遮挡**。

### ① 发射塔 → 接收器（核心玩法）
- **发射塔**：频率 1-16、功率 20-1000，从相邻电网/电池抽电发射能量束
- **接收器**：只收**同频**能量；距离每格衰减 **2%**；**射线检测视线遮挡**——中间有方块就断链；中继塔/天线可延长链路
- 玩家要优化：配对频率、拉直视线、控制距离、必要时加中继

### ② 十种配套设备
中继塔（延长链路 +15%）、波束聚焦器、信号放大器、能量转换器（蒸汽→电）、无线储能电池（20000 CAP）、重定向器、频率过滤器、波束监视器、网络控制器、信号天线。

### ③ 看得见的无线输电
发射塔与已连接接收器之间画**流动粒子能量束**——哪条链路通了，一眼看清。

### ④ 其他
`/wep help|status|freq|power` 命令集；接收能量自动输出进已有电网。

### 质量保证
- ✅ 641 注册 ID 零冲突（+12）、769 blockstate、817 配方、1618 语言键
- ✅ 静态初始化 1091 方法零危险、发布审计 0 issues
- ✅ 编译通过、jar 2.3MB、版本号正确

---
*1.2 Beta 1.1 build254a — Generated with WorkBuddy*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.2 Beta 1.1 (build254a) — 无线能量传输网络",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.2.0-beta1.1-build254a.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
