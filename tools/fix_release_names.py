#!/usr/bin/env python3
"""Fix mislabeled GitHub Release titles (build15a/51a/103a were all named 110a).

Token read from stdin (never stored/logged). Patches release metadata only.
"""
import sys, json, urllib.request, urllib.error

TOKEN = sys.stdin.read().strip()
if not TOKEN:
    print("ERROR: token not provided via stdin"); sys.exit(1)

API = "https://api.github.com/repos/Chentiansuing/StarCore-Tech/releases"
H = {"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json",
     "User-Agent": "WorkBuddy", "Content-Type": "application/json"}
opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(opener)

FIXES = {
    484710389: "StarCore Tech v1.2.0-alpha2 (build 15a) — 先进发电与智能电网",
    486200313: "StarCore Tech v1.2.0-alpha2 (build 51a) — 计算机与数据处理",
    488585576: "StarCore Tech v1.2.0-alpha2 (build 103a) — 量子存储与物质压缩",
}

for rid, name in FIXES.items():
    body = json.dumps({"name": name}).encode()
    req = urllib.request.Request(f"{API}/{rid}", data=body, method="PATCH", headers=H)
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            out = json.loads(r.read())
        print(f"  fixed {rid}: {out['name']}")
    except urllib.error.HTTPError as e:
        print(f"  FAILED {rid}: HTTP {e.code} {e.read()[:200].decode('utf-8','ignore')}")

print("release name fixes done.")
