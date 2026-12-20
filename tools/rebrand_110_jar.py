#!/usr/bin/env python3
"""Rebrand the 1.1 alpha1 build473b jar to official 1.1.0 version metadata.

Content (classes/textures/recipes) is byte-identical to build473b — only the
fabric.mod.json version string changes from 1.1.0-alpha1-build473b to 1.1.0.
"""
import zipfile, os, sys

src = sys.argv[1] if len(sys.argv) > 1 else "assets/starcore-tech-fabric-1.20.1-1.1.0.jar"
zin = zipfile.ZipFile(src)
out = src.replace("1.1.0.jar", "1.1.0-official.jar")
zout = zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED)
changed = 0
for item in zin.infolist():
    data = zin.read(item.filename)
    if item.filename == "fabric.mod.json":
        text = data.decode("utf-8")
        text2 = text.replace("1.1.0-alpha1-build473b", "1.1.0")
        if text2 != text:
            changed += 1
        data = text2.encode("utf-8")
    zout.writestr(item, data)
zout.close()
zin.close()
print(f"rebranded -> {out} ({os.path.getsize(out):,} bytes, version changes: {changed})")
