#!/usr/bin/env python3
"""Create GitHub Release for SMTP Server API Addon v1.1-alpha3."""
import sys, json, os, urllib.request

TOKEN = sys.stdin.read().strip()
H = {"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json", "User-Agent": "WorkBuddy"}
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)
BASE = "https://api.github.com/repos/Chentiansuing/SMTP-Server-API-Addon"
VER = "1.1-alpha3"
JAR = f"ssaa/build/libs/smtp-server-api-addon-fabric-1.20.1-{VER}.jar"
JAR_NAME = f"smtp-server-api-addon-fabric-1.20.1-{VER}.jar"
HERE = os.path.dirname(os.path.abspath(__file__))
BODY = open(os.path.join(HERE, "release_body_ssaa_a3.md"), encoding="utf-8").read()


def main():
    r = urllib.request.Request(BASE + "/releases", data=json.dumps({
        "tag_name": "v" + VER,
        "name": "SMTP Server API Addon 1.1-alpha3",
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
