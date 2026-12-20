#!/usr/bin/env python3
"""Upload gallery showcase images to a Modrinth project.

Token is read from stdin (never stored/logged). Requires the project to be
public (approved); if it is still under review the API returns 404 and the
script exits with a clear message so you can retry after approval.

Usage:
    printf '%s' "$MODRINTH_TOKEN" | python tools/upload_modrinth_gallery.py <project_id|slug> [gallery_dir]
"""
import sys, os, json, uuid, urllib.request, urllib.error

TOKEN = sys.stdin.read().strip()
if not TOKEN.startswith("mrp_"):
    print("ERROR: Modrinth token not provided via stdin (expected mrp_...)")
    sys.exit(1)

PROJECT = sys.argv[1] if len(sys.argv) > 1 else "starcore-technology"
GDIR = sys.argv[2] if len(sys.argv) > 2 else os.path.join(os.path.dirname(__file__), "..", "assets", "gallery")
GDIR = os.path.abspath(GDIR)

API = "https://api.modrinth.com/v2"
H = {"Authorization": TOKEN, "User-Agent": "WorkBuddy/1.0 (StarCore Tech gallery)"}
opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(opener)


def api(path, method="GET", data=None, headers=None):
    h = dict(H)
    if headers: h.update(headers)
    req = urllib.request.Request(API + path, data=data, method=method, headers=h)
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            body = r.read()
            return json.loads(body) if body else {}
    except urllib.error.HTTPError as e:
        detail = e.read()[:500].decode("utf-8", "ignore")
        if e.code == 404:
            print("HTTP 404: project not public yet (still under review / private / wrong id).")
            print("       -> Gallery cannot be uploaded until Modrinth approves the project.")
        else:
            print(f"HTTP {e.code} on {method} {path}: {detail}")
        raise


# 1) sanity: is the project public?
try:
    proj = api(f"/project/{PROJECT}")
    print(f"project OK: {proj.get('title')} ({proj.get('slug')})")
except urllib.error.HTTPError as e:
    if e.code == 404:
        print("ABORT: project is not public yet. Re-run this script after approval.")
    sys.exit(2)

images = sorted(f for f in os.listdir(GDIR) if f.lower().endswith((".png", ".jpg", ".jpeg", ".webp")))
if not images:
    print("No gallery images found in", GDIR); sys.exit(1)
print("uploading", len(images), "images from", GDIR)

for name in images:
    path = os.path.join(GDIR, name)
    raw = open(path, "rb").read()
    ext = name.rsplit(".", 1)[-1].lower()
    boundary = "----wb" + uuid.uuid4().hex
    parts = []
    # featured=false, optional title; gallery endpoint is multipart with 'file'
    parts.append(f"--{boundary}\r\nContent-Disposition: form-data; name=\"file\"; filename=\"{name}\"\r\n"
                 f"Content-Type: image/{'jpeg' if ext in ('jpg','jpeg') else ext}\r\n\r\n".encode())
    parts.append(raw)
    parts.append(f"\r\n--{boundary}--\r\n".encode())
    body = b"".join(parts)
    try:
        res = api(f"/project/{proj['id']}/gallery", "POST", body,
                  {"Content-Type": f"multipart/form-data; boundary={boundary}"})
        print(f"  uploaded {name}: {res.get('id', 'ok')}")
    except urllib.error.HTTPError:
        print(f"  FAILED {name}; continuing with next image")

print("gallery upload done.")
