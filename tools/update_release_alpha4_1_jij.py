#!/usr/bin/env python3
"""Replace the v1.3-alpha4.1 Release asset with the Jar-in-Jar enabled jar."""
import sys, json, os, urllib.request

TOKEN = sys.stdin.read().strip()
H = {"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json", "User-Agent": "StarCoreTech-Release"}
opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(opener)
BASE = "https://api.github.com/repos/Chentiansuing/StarCore-Tech"
VER = "1.3-alpha4.1"
JAR = f"fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-{VER}.jar"
JAR_NAME = os.path.basename(JAR)
BODY = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "release_body_alpha4_1.md"), encoding="utf-8").read()


def req(url, method="GET", data=None, headers=None):
    return urllib.request.Request(url, data=data, method=method, headers={**H, **(headers or {})})


def main():
    rel = json.loads(urllib.request.urlopen(req(BASE + "/releases/tags/v" + VER), timeout=60).read())
    patched = json.loads(urllib.request.urlopen(req(
        BASE + "/releases/" + str(rel["id"]), "PATCH",
        json.dumps({"body": BODY}, ensure_ascii=False).encode(),
        {"Content-Type": "application/json"}
    ), timeout=60).read())
    print("UPDATED BODY:", patched["html_url"])
    for a in rel.get("assets", []):
        if a["name"] == JAR_NAME:
            urllib.request.urlopen(req(BASE + "/releases/assets/" + str(a["id"]), "DELETE"), timeout=60).read()
            print("REMOVED OLD ASSET:", a["name"])
    data = open(JAR, "rb").read()
    upload = patched["upload_url"].split("{")[0]
    up = json.loads(urllib.request.urlopen(req(
        upload + "?name=" + JAR_NAME, "POST", data,
        {"Content-Type": "application/java-archive"}
    ), timeout=90).read())
    print("UPLOADED:", up["browser_download_url"], "|", len(data), "bytes")


if __name__ == "__main__":
    main()
