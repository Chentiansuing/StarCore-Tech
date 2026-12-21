#!/usr/bin/env python3
"""Upload a NEW version (1.1-alpha2) to the EXISTING Modrinth project smtp-server-api-addon.
Token from stdin (mrp_...), never stored/logged. Uses POST /project/{slug}/version.
"""
import sys, json, urllib.request, urllib.error, os, uuid

TOKEN = sys.stdin.read().strip()
if not TOKEN.startswith("mrp_"):
    print("ERROR: Modrinth token (mrp_...) not provided via stdin"); sys.exit(1)

API = "https://api.modrinth.com/v2"
H = {"Authorization": TOKEN, "User-Agent": "WorkBuddy/1.0 (SMTP Server API Addon)"}
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)

SLUG = "smtp-server-api-addon"
JAR = "ssaa/build/libs/smtp-server-api-addon-fabric-1.20.1-1.1-alpha2.jar"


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


def main():
    who = api("/user")
    print("token OK:", who.get("username"))
    if not os.path.exists(JAR):
        print("jar missing:", JAR); sys.exit(1)

    # 确认项目存在
    proj = api("/project/" + SLUG)
    print("project:", proj.get("id"), proj.get("slug"), "status:", proj.get("status"))

    version_meta = {
        "project_id": proj["id"],
        "version_number": "1.1-alpha2",
        "name": "1.1-alpha2 — 富邮件 + 模板 + 持久化队列 + 历史",
        "changelog": """1.1-alpha2：
- 富邮件：多收件人(To/Cc/Bcc) + HTML 正文 + 附件(MIME multipart) + 优先级
- 邮件模板系统：内置反馈/崩溃报告/通用/空白模板，{{变量}} 占位符替换
- 持久化发送队列：失败指数退避自动重试(默认3次)，队列落盘重启续发
- 历史记录：落盘 config/smtp-history.json，GUI 内可查看/清空
- 速率限制：队列两次发送最小间隔可配(默认1.5s)
- API 版本升至 1.1，旧接口 100% 兼容""",
        "dependencies": [{"project_id": "P7dR8mSH", "dependency_type": "required"}],  # Fabric API
        "game_versions": ["1.20.1"],
        "version_type": "alpha",
        "loaders": ["fabric"],
        "primary_file": os.path.basename(JAR),
        "file_parts": ["1"],
        "featured": False,
    }

    boundary = "----WB" + uuid.uuid4().hex
    buf = []
    buf.append(f"--{boundary}\r\nContent-Disposition: form-data; name=\"data\"\r\nContent-Type: application/json\r\n\r\n".encode())
    buf.append(json.dumps(version_meta, ensure_ascii=False).encode())
    buf.append(f"\r\n--{boundary}\r\n".encode())
    fn = os.path.basename(JAR)
    buf.append(f"Content-Disposition: form-data; name=\"1\"; filename=\"{fn}\"\r\nContent-Type: application/java-archive\r\n\r\n".encode())
    buf.append(open(JAR, "rb").read())
    buf.append(f"\r\n--{boundary}--\r\n".encode())
    body = b"".join(buf)

    d = api("/version", "POST", body,
            {"Content-Type": f"multipart/form-data; boundary={boundary}"})
    print("UPLOADED VERSION:", d.get("id"), d.get("version_number"), d.get("version_type"))
    print("URL: https://modrinth.com/mod/" + SLUG + "/version/" + str(d.get("id")))


if __name__ == "__main__":
    main()
