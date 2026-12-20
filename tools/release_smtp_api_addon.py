#!/usr/bin/env python3
"""Publish SMTP Server API Addon v1.0.0 as a standalone library-mod Release.

Token from stdin (git credential). prerelease=False (library is stable).
Shares the StarCore-Tech repo but uses a distinct tag namespace.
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


TAG = "smtp-api-addon-v1.0.0"
try:
    existing = req(API + "/tags/" + TAG)
    print("SKIP: already exists", existing["html_url"]); sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

BODY = """## SMTP Server API Addon v1.0.0 — 前置库模组

> 为其他 Minecraft Fabric 模组提供异步邮件发送 API。
> 由 StarCore Tech 的"联系作者"功能使用，也可被任何模组接入。

### 特性

- **双通道可切换**（`config/smtp-api.properties` 的 `mode`）：
  - `formsubmit`（默认）：免密邮件中继，无需发件账号。收件人需先在 formsubmit.co 验证一次。
  - `smtp`：标准 SMTP 协议（SSL 465 / STARTTLS 587），填服务器/端口/账号/授权码即可。
- **异步发送**：守护线程执行，永不阻塞游戏主线程。
- **零重依赖**：不打包 JavaMail，只用 JDK 内置 HttpClient + 手写 SMTP 协议。
- **安全**：凭据绝不打印、不写日志。
- **编译期零耦合**：调用方通过反射或编译依赖均可接入。

### API 用法

```java
SmtpApi.send("someone@example.com", "标题", "正文",
    (ok, msg) -> System.out.println(ok ? "sent" : "failed"));
```

### 兼容

Minecraft 1.20.1 / Fabric Loader 0.15.11+ / Java 17。

---
*SMTP Server API Addon v1.0.0*
"""

rel = req(API, "POST", {
    "tag_name": TAG, "target_commitish": "Future-Platform",
    "name": "SMTP Server API Addon v1.0.0 — 前置库模组",
    "body": BODY, "draft": False, "prerelease": False,
})

upload = rel["upload_url"].split("{")[0]
jar = "smtp-server-api-addon/build/libs/smtp-server-api-addon-fabric-1.20.1-1.0.0.jar"
data = open(jar, "rb").read()
fname = os.path.basename(jar)
r = urllib.request.Request(upload + "?name=" + fname, data=data, method="POST",
                           headers={**H, "Content-Type": "application/java-archive"})
with urllib.request.urlopen(r, timeout=120) as resp:
    json.loads(resp.read())
print(f"CREATED {TAG}: {rel['html_url']} | prerelease=False | {fname} ({len(data):,} B)")
