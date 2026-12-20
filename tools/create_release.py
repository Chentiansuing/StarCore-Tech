#!/usr/bin/env python3
"""Create GitHub Release v0.9.0-rc2 and upload both version jars."""
import json, os, sys, urllib.request

# 禁用环境代理（本机代理对 api.github.com 返回 502，直连正常）
_opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(_opener)

token = sys.argv[1]
root = sys.argv[2]
API = "https://api.github.com/repos/Chentiansuing/StarCore-Tech"
H = {"Authorization": "token " + token, "Accept": "application/vnd.github+json",
     "User-Agent": "WorkBuddy"}

def req(url, method="GET", data=None, headers=None, raw=False):
    h = dict(H)
    if headers: h.update(headers)
    body = data if raw else (json.dumps(data, ensure_ascii=False).encode() if data else None)
    r = urllib.request.Request(url, data=body, method=method, headers=h)
    with urllib.request.urlopen(r, timeout=60) as resp:
        content = resp.read()
        return json.loads(content) if content else {}

# 1. 检查是否已存在同名 release
try:
    existing = req(API + "/releases/tags/v0.9.0-rc2")
    print("Release already exists:", existing.get("html_url"))
    sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

# 2. 创建 release
notes = open(os.path.join(root, "RELEASE_NOTES.md"), encoding="utf-8").read()
release = req(API + "/releases", "POST", {
    "tag_name": "v0.9.0-rc2",
    "target_commitish": "Future-Platform",
    "name": "StarCore Tech v0.9.0-rc2 — Pre-release 2",
    "body": notes,
    "draft": False,
    "prerelease": True,
})
print("CREATED:", release["html_url"])
upload_url = release["upload_url"].split("{")[0]

# 3. 上传两个 jar
assets = [
    os.path.join(root, "fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-0.9.0-rc2.jar"),
]
for path in assets:
    name = os.path.basename(path)
    size = os.path.getsize(path)
    with open(path, "rb") as f:
        data = f.read()
    uh = {"Content-Type": "application/java-archive"}
    url = upload_url + "?name=" + name
    with urllib.request.urlopen(urllib.request.Request(url, data=data, method="POST",
                                headers={**H, **uh}), timeout=120) as resp:
        a = json.loads(resp.read())
        print(f"  uploaded {name} ({size:,} bytes) -> {a.get('browser_download_url')}")
print("DONE")
