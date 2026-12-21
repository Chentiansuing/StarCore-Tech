#!/usr/bin/env python3
"""Create GitHub Release for StarCore Tech v1.3-alpha-m1-interim-alpha2-build113a."""
import sys, json, os, urllib.request

TOKEN = sys.stdin.read().strip()
H = {"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json", "User-Agent": "WorkBuddy"}
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)
BASE = "https://api.github.com/repos/Chentiansuing/StarCore-Tech"
VER = "1.3-alpha-m1-interim-alpha2-build113a"
JAR = f"fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-{VER}.jar"
JAR_NAME = f"starcore-tech-fabric-1.20.1-{VER}.jar"
HERE = os.path.dirname(os.path.abspath(__file__))
BODY = open(os.path.join(HERE, "release_body_113a.md"), encoding="utf-8").read()


def main():
    r = urllib.request.Request(BASE + "/releases", data=json.dumps({
        "tag_name": "v" + VER,
        "name": "StarCore Tech 1.3 Alpha Milestone 1 (Interim Alpha 2) · Build 113a",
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
