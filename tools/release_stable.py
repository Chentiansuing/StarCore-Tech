#!/usr/bin/env python3
"""Create the STABLE v1.0.0 GitHub Release (prerelease=False) and upload both jars."""
import json, os, sys, urllib.request, glob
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

try:
    existing = req(API + "/releases/tags/v1.0.0")
    print("Release already exists:", existing["html_url"])
    sys.exit(0)
except urllib.error.HTTPError as e:
    if e.code != 404: raise

notes = open(os.path.join(root, "RELEASE_NOTES.md"), encoding="utf-8").read()
rel = req(API + "/releases", "POST", {
    "tag_name": "v1.0.0",
    "target_commitish": "Future-Platform",
    "name": "StarCore Tech v1.0.0 — 正式版 🎉",
    "body": notes,
    "draft": False,
    "prerelease": False,   # 正式版！
})
print("CREATED STABLE RELEASE:", rel["html_url"])
print("prerelease:", rel["prerelease"])
upload_url = rel["upload_url"].split("{")[0]

for v in ("fabric-1.20.1",):
    found = [f for f in glob.glob(f"{root}/{v}/build/libs/*1.0.0.jar") if "sources" not in f]
    assert found, "no jar for " + v
    path = found[0]
    name = os.path.basename(path)
    data = open(path, "rb").read()
    url = upload_url + "?name=" + name
    r = urllib.request.Request(url, data=data, method="POST",
                               headers={**H, "Content-Type": "application/java-archive"})
    with urllib.request.urlopen(r, timeout=120) as resp:
        a = json.loads(resp.read())
        print(f"  uploaded {name} ({len(data):,} bytes)")
print("DONE")
