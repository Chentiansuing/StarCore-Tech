#!/usr/bin/env python3
"""Hotfix 1: replace broken release assets with fixed jars."""
import json, os, sys, urllib.request
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)
token, root = sys.argv[1], sys.argv[2]
API = "https://api.github.com/repos/Chentiansuing/StarCore-Tech"
H = {"Authorization": "token " + token, "Accept": "application/vnd.github+json", "User-Agent": "WorkBuddy"}

def req(url, method="GET", data=None):
    body = json.dumps(data, ensure_ascii=False).encode() if data is not None else None
    r = urllib.request.Request(url, data=body, method=method, headers=H)
    with urllib.request.urlopen(r, timeout=60) as resp:
        c = resp.read()
        return json.loads(c) if c else {}

# 找到 v0.9.0-rc2 release
rel = req(API + "/releases/tags/v0.9.0-rc2")
rid = rel["id"]
print("Release:", rel["html_url"])

# 删除旧 assets（坏 jar）
for a in rel["assets"]:
    req(API + "/releases/assets/" + str(a["id"]), "DELETE")
    print("  deleted broken asset:", a["name"])

# 更新 release 标题和说明
notes = open(os.path.join(root, "RELEASE_NOTES.md"), encoding="utf-8").read()
rel = req(API + "/releases/" + str(rid), "PATCH", {
    "name": "StarCore Tech v0.9.0-rc2-hotfix2 — Pre-release 2 Hotfix 2",
    "body": notes,
    "prerelease": True,
})
print("Updated title:", rel["name"])
upload_url = rel["upload_url"].split("{")[0]

# 上传修复后的 jar
import glob
for v in ("fabric-1.20.1",):
    found = glob.glob(f"{root}/{v}/build/libs/*hotfix3.jar")
    found = [f for f in found if "sources" not in f]
    assert found, f"no jar for {v}"
    path = found[0]
    name = os.path.basename(path)
    data = open(path, "rb").read()
    url = upload_url + "?name=" + name
    r = urllib.request.Request(url, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        a = json.loads(resp.read())
        print(f"  uploaded FIXED {name} ({len(data):,} bytes)")
print("DONE")
