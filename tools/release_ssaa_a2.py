#!/usr/bin/env python3
"""Create GitHub Release for SMTP Server API Addon 1.1-alpha2 in standalone repo.
Token from stdin (git credential password), never stored/logged.
"""
import sys, json, urllib.request, urllib.error

TOKEN = sys.stdin.read().strip()
H = {"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json", "User-Agent": "WorkBuddy"}
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)
BASE = "https://api.github.com/repos/Chentiansuing/SMTP-Server-API-Addon"
JAR = "ssaa/build/libs/smtp-server-api-addon-fabric-1.20.1-1.1-alpha2.jar"
JAR_NAME = "smtp-server-api-addon-fabric-1.20.1-1.1-alpha2.jar"

BODY = """## SMTP Server API Addon 1.1-alpha2

> 前置库模组 · Alpha 阶段 · Minecraft 1.20.1 Fabric

### 新增功能

- **富邮件**：多收件人（To/Cc/Bcc）、HTML 正文、附件（MIME multipart）、优先级。
- **邮件模板系统**：内置反馈/崩溃报告/通用/空白模板，`{{变量}}` 占位符替换，`SmtpApi.sendTemplated(...)`。
- **持久化发送队列**：失败按指数退避自动重试（默认 3 次），队列落盘 `config/smtp-queue.json`，重启后继续发送。
- **历史记录**：发送历史落盘 `config/smtp-history.json`（最多 50 条），配置 GUI 内可查看/清空。
- **速率限制**：队列两次发送最小间隔可配（默认 1.5s），避免触发服务商限流。

### 兼容

- 旧接口 `SmtpApi.send(to, subject, body)` 100% 兼容，API 版本升至 `1.1`。
- 主模组 StarCore Tech 的反射桥接（三参数 send）不受影响。
- 配置 GUI 新增「发送历史 / 队列」与「入队测试」按钮（P 键打开）。

### 配置新增键

| 键 | 默认 | 说明 |
|---|---|---|
| `queue.max.retries` | `3` | 队列最大重试次数 |
| `queue.cooldown.ms` | `1500` | 两次发送最小间隔 |
| `queue.max.history` | `50` | 历史最多保留条数 |

Minecraft 1.20.1 / Fabric Loader 0.15.11+ / Fabric API / Java 17。
"""


def main():
    r = urllib.request.Request(BASE + "/releases", data=json.dumps({
        "tag_name": "v1.1-alpha2",
        "name": "SMTP Server API Addon 1.1-alpha2",
        "body": BODY,
        "draft": False,
        "prerelease": True,
    }, ensure_ascii=False).encode(), method="POST", headers=H)
    d = json.loads(urllib.request.urlopen(r, timeout=60).read())
    print("CREATED:", d["html_url"])
    upload = d["upload_url"].split("{")[0]
    data = open(JAR, "rb").read()
    r2 = urllib.request.Request(upload + "?name=" + JAR_NAME, data=data, method="POST",
                                headers={**H, "Content-Type": "application/java-archive"})
    a = json.loads(urllib.request.urlopen(r2, timeout=90).read())
    print("UPLOADED:", a["browser_download_url"], "|", len(data), "bytes")


if __name__ == "__main__":
    main()
