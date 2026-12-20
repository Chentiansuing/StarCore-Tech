#!/usr/bin/env python3
"""Publish StarCore Tech to Modrinth in ONE call (project + initial version).
Token read from stdin - never stored or logged.

Modrinth v2 /project requires `initial_versions`; create project and its
first version together in a single multipart request.
"""
import sys, json, urllib.request, urllib.error, os, uuid

TOKEN = sys.stdin.read().strip()
if not TOKEN.startswith("mrp_"):
    print("ERROR: token not provided via stdin"); sys.exit(1)

API = "https://api.modrinth.com/v2"
H = {"Authorization": TOKEN, "User-Agent": "WorkBuddy/1.0 (StarCore Tech)"}
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)

def api(path, method="GET", data=None, headers=None):
    h = dict(H)
    if headers: h.update(headers)
    r = urllib.request.Request(API + path, data=data, method=method, headers=h)
    try:
        with urllib.request.urlopen(r, timeout=180) as resp:
            c = resp.read()
            return json.loads(c) if c else {}
    except urllib.error.HTTPError as e:
        print(f"HTTP {e.code} on {method} {path}:", e.read()[:600].decode("utf-8", "ignore"))
        raise

SLUG = "starcore-technology"
JAR = "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-1.1.0-alpha1-build193a.jar"

BODY_MD = """# StarCore Tech

科技 / 自动化方向的 Minecraft Fabric 大型模组。

## 内容
- 能源/流体/数据/机械四大网络系统、核电站链式反应
- 组合机械、自定义机器配方（JEI/REI 兼容）
- 智能农业（自动种植收割）+ 机器人/无人机
- 红石逻辑：脉冲/分频/计数/定时/放大/四模式逻辑处理器/无线红石
- 太空纪元：火箭发射台、空间站、深空雷达、月球采矿
- 公司帝国 80 种物品 + 公司代币掉落
- 445+ 条 Ponder 教程（手持模组物品长按 W 查看）
- 20+ 成就、8 种语言

## 版本
当前：1.1.0-alpha1-build193a（Alpha，仅供测试）；稳定版 v1.0.0

## 依赖
Fabric Loader 0.15.11+ / Fabric API（MixinExtras 已内置）

## 许可证
Apache 2.0 · GitHub: https://github.com/Chentiansuing/StarCore-Tech
"""

def main():
    who = api("/user")
    print("token OK:", who.get("username"))
    if not os.path.exists(JAR):
        print("jar missing:", JAR); sys.exit(1)

    version_meta = {
        "version_number": "1.1.0-alpha1-build193a",
        "name": "v1.1.0-alpha1 build 193a - 红石和纹理特大更新",
        "changelog": """build193a 红石和纹理特大更新：
- 8 个红石功能实体（脉冲/分频/计数/定时/放大/逻辑/无线收发）
- 40 红石电路方块 + /redstone 命令集
- 全模组 450 张纹理统一立体化升级
- HOTFIX: 修复重复方块注册导致的启动崩溃
- HOTFIX: 修复 Ponder 教程书 NPE 与长按 W 移动冲突
- 445+ Ponder 教程，手持模组物品长按 W 查看""",
        "dependencies": [{"project_id": "P7dR8mSH", "dependency_type": "required"}],
        "game_versions": ["1.20.1"],
        "version_type": "alpha",
        "loaders": ["fabric"],
        "primary_file": os.path.basename(JAR),
        "file_parts": ["1"],
        "featured": False,
    }
    project_meta = {
        "title": "StarCore Tech",
        "description": "大型科技/自动化 Fabric 模组：能源网络、核电、机械、智慧农业、机器人、红石逻辑、太空纪元，410+ 方块与 445+ Ponder 教程。",
        "categories": ["technology", "storage"],
        "client_side": "required",
        "server_side": "required",
        "body": BODY_MD,
        "license_id": "Apache-2.0",
        "slug": SLUG,
        "project_type": "mod",
        "client_side": "required",
        "server_side": "required",
        "issues_url": "https://github.com/Chentiansuing/StarCore-Tech/issues",
        "source_url": "https://github.com/Chentiansuing/StarCore-Tech",
        "is_draft": True,
        "status": "draft",
        "requested_status": "approved",
        "initial_versions": [version_meta],
    }

    boundary = "----WB" + uuid.uuid4().hex
    buf = []
    buf.append(f"--{boundary}\r\nContent-Disposition: form-data; name=\"data\"\r\nContent-Type: application/json\r\n\r\n".encode())
    buf.append(json.dumps(project_meta, ensure_ascii=False).encode())
    buf.append(f"\r\n--{boundary}\r\n".encode())
    fn = os.path.basename(JAR)
    buf.append(f"Content-Disposition: form-data; name=\"1\"; filename=\"{fn}\"\r\nContent-Type: application/java-archive\r\n\r\n".encode())
    buf.append(open(JAR, "rb").read())
    buf.append(f"\r\n--{boundary}--\r\n".encode())
    body = b"".join(buf)

    d = api("/project", "POST", body, {"Content-Type": f"multipart/form-data; boundary={boundary}"})
    print("CREATED PROJECT:", d.get("id"), d.get("slug"), "|", d.get("title"))
    print("URL: https://modrinth.com/mod/" + str(d.get("slug", SLUG)))

if __name__ == "__main__": main()
