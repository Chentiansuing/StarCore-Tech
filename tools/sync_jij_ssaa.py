#!/usr/bin/env python3
"""把 SSAA 独立仓库的最新生产 jar 同步为 SCT 的 Jar-in-Jar 内嵌前置。

用法: python tools/sync_jij_ssaa.py
SSAA 仓库仍独立维护，供其它模组作为前置库使用；本脚本只负责把已 remap 的
release jar 复制进 fabric-1.20.1/libs/ 并更新 build.gradle 的内嵌文件名。
"""
import glob
import os
import re
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SSAA_LIBS = os.path.join(ROOT, "ssaa", "build", "libs")
SCT_LIBS = os.path.join(ROOT, "fabric-1.20.1", "libs")
BUILD_GRADLE = os.path.join(ROOT, "fabric-1.20.1", "build.gradle")
MOD_JSON = os.path.join(ROOT, "fabric-1.20.1", "src", "main", "resources", "fabric.mod.json")
PATTERN = "smtp-server-api-addon-fabric-1.20.1-*.jar"


def main():
    candidates = [p for p in glob.glob(os.path.join(SSAA_LIBS, PATTERN))
                  if "-sources" not in p and "-dev" not in p]
    if not candidates:
        raise SystemExit("未找到 SSAA 生产 jar，请先构建 ssaa 仓库的 remapJar")
    src = max(candidates, key=os.path.getmtime)
    name = os.path.basename(src)
    os.makedirs(SCT_LIBS, exist_ok=True)

    for old in glob.glob(os.path.join(SCT_LIBS, "smtp-server-api-addon-fabric-1.20.1-*.jar")):
        if os.path.basename(old) != name:
            os.remove(old)

    dst = os.path.join(SCT_LIBS, name)
    shutil.copy2(src, dst)

    gradle = open(BUILD_GRADLE, encoding="utf-8").read()
    gradle, n = re.subn(
        r'def embeddedSsaa = file\("libs/[^"]+"\)',
        'def embeddedSsaa = file("libs/' + name + '")',
        gradle,
    )
    if n != 1:
        raise SystemExit("build.gradle 中未找到 embeddedSsaa 定义")
    open(BUILD_GRADLE, "w", encoding="utf-8").write(gradle)

    meta = open(MOD_JSON, encoding="utf-8").read()
    meta, n = re.subn(
        r'"file": "META-INF/jars/[^"]+"',
        '"file": "META-INF/jars/' + name + '"',
        meta,
    )
    if n != 1:
        raise SystemExit("fabric.mod.json 中未找到 jars 声明")
    open(MOD_JSON, "w", encoding="utf-8").write(meta)
    print("已同步 Jar-in-Jar 前置:", name, os.path.getsize(dst), "bytes")


if __name__ == "__main__":
    main()
