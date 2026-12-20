#!/usr/bin/env python3
"""Publish SMTP Server API Addon to Modrinth (new project + initial version).

Token from stdin (mrp_...), never stored or logged. Uses Modrinth v2
/project with initial_versions to create project + first version in one call.
"""
import sys, json, urllib.request, urllib.error, os, uuid

TOKEN = sys.stdin.read().strip()
if not TOKEN.startswith("mrp_"):
    print("ERROR: Modrinth token (mrp_...) not provided via stdin"); sys.exit(1)

API = "https://api.modrinth.com/v2"
H = {"Authorization": TOKEN, "User-Agent": "WorkBuddy/1.0 (SMTP Server API Addon)"}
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
        print(f"HTTP {e.code} on {method} {path}:", e.read()[:800].decode("utf-8", "ignore"))
        raise


SLUG = "smtp-server-api-addon"
JAR = "ssaa/build/libs/smtp-server-api-addon-fabric-1.20.1-1.1-alpha1.jar"

BODY_MD = """# SMTP Server API Addon

前置库模组：为其他 Minecraft Fabric 模组提供异步邮件发送 API。

## 特性
- 双通道可切换：`formsubmit`（免密中继，默认）/ 标准 SMTP（SSL 465 / STARTTLS 587）
- 游戏内配置界面（**P 键**）：可视化切换通道、填服务器/账号/授权码、一键测试发送
- 多邮箱服务商预设：网易 163/yeah.net/126、QQ、Gmail、Outlook、腾讯企业邮
- 异步发送，守护线程执行，不阻塞游戏主线程
- 凭据绝不打印、不写日志；密码框遮蔽显示

## API 用法
```java
SmtpApi.send("someone@example.com", "标题", "正文",
    (ok, msg) -> System.out.println(ok ? "sent" : "failed"));
```

## 配置
按 P 键打开配置界面，或编辑 `config/smtp-api.properties`。
FormSubmit 模式需收件人先在 formsubmit.co 验证一次。

## 兼容
Minecraft 1.20.1 / Fabric Loader 0.15.11+ / Fabric API / Java 17。

## 使用方
[StarCore Tech](https://modrinth.com/mod/starcore-technology) 1.3 起把本模组作为硬前置（联系作者功能）。

## 许可证
Apache-2.0 · GitHub: https://github.com/Chentiansuing/SMTP-Server-API-Addon
"""


def main():
    who = api("/user")
    print("token OK:", who.get("username"))
    if not os.path.exists(JAR):
        print("jar missing:", JAR); sys.exit(1)

    # 先检查项目是否已存在
    try:
        d = api("/project/" + SLUG)
        print("PROJECT ALREADY EXISTS:", d.get("id"), d.get("slug"))
        print("URL: https://modrinth.com/mod/" + SLUG)
        return
    except urllib.error.HTTPError as e:
        if e.code != 404: raise

    version_meta = {
        "version_number": "1.1-alpha1",
        "name": "1.1-alpha1 — 配置 GUI + 邮箱预设 + 测试发送",
        "changelog": """1.1-alpha1：
- 新增游戏内配置界面（P 键）
- 多邮箱服务商预设（网易/QQ/Gmail/Outlook/腾讯企业邮）
- 测试发送按钮
- 密码框遮蔽显示
- 依赖 Fabric API（配置 GUI 键位绑定所需）""",
        "dependencies": [{"project_id": "P7dR8mSH", "dependency_type": "required"}],  # Fabric API
        "game_versions": ["1.20.1"],
        "version_type": "alpha",
        "loaders": ["fabric"],
        "primary_file": os.path.basename(JAR),
        "file_parts": ["1"],
        "featured": False,
    }
    project_meta = {
        "title": "SMTP Server API Addon",
        "description": "前置库模组：为其他 Fabric 模组提供异步邮件发送 API（FormSubmit 免密中继 / 标准 SMTP，带配置 GUI 与邮箱预设）。",
        "categories": ["library"],
        "client_side": "required",
        "server_side": "required",
        "body": BODY_MD,
        "license_id": "Apache-2.0",
        "slug": SLUG,
        "project_type": "mod",
        "issues_url": "https://github.com/Chentiansuing/SMTP-Server-API-Addon/issues",
        "source_url": "https://github.com/Chentiansuing/SMTP-Server-API-Addon",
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
