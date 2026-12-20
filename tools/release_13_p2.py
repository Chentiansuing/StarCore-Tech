#!/usr/bin/env python3
"""Publish v1.3-prototype2 GitHub Release (prerelease=True) + upload jar."""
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


TAG = "v1.3-prototype2"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## 1.3-prototype2 — 绿石扩展 + 机械真功能 + 量子计算 🧪

> 🧪 1.3 原型第二轮。⚠️ **缺少前置库会崩溃拒绝启动。**

### ① 绿石扩展（6 个逻辑元件 + 红石桥接）
二极管（单向）/ 锁存器（SET-RESET）/ 信号分配器（一进五出）/ 中继阵列 / 与门 / 或门。新增 `IGreenstoneOutput` 接口。**红石→绿石桥接**：原版红石信号可作为绿石输入。

### ② 9 类机械真功能化（不再是计数空壳）
- **传送带**：真搬物品（9 格 buffer，背面抽→正面推），串联成真实物流线
- **吸附式机械臂**：真抓放容器物品（held 缓冲）
- **机器人**：真挖掘（`ServerWorld.breakBlock` 带掉落，消耗电量）

### ③ 量子计算系统（真实量子门数学）
`QuantumSim` 模拟器：Hadamard / Pauli-X / Z 门（真实复数振幅）、相干性衰减、纠缠保真度 `exp(-d/64)`。6 机器（量子核心/处理器/纠缠生成器/物质压缩器/隧道扫描仪/存储阵列）+ 3 部件。命令 `/quantum13`。

### ④ 稳定化与联动
绿石接红石输入、机械真功能替代计数、审计抓修 3 个重复 ID。

### 质量保证
- 671 注册 ID 零冲突、802 blockstate、851 配方、1691 语言键
- 静态初始化 1218 方法零危险、发布审计 0 issues
- 编译通过（Java 17），jar 2.5MB
- 硬前置 SMTP Server API Addon 保持（缺即崩溃）

---
*1.3-prototype2 — 绿石扩展 + 机械真功能 + 量子计算*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "StarCore Tech 1.3-prototype2 — 绿石扩展 + 量子计算",
    "body": BODY, "draft": False, "prerelease": True,
})

upload = rel["upload_url"].split("{")[0]
jar = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.3-prototype2.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=True | {fname} ({len(data):,} B)")
