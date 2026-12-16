#!/usr/bin/env python3
"""Pre-release 1: bump version and update mod metadata for both versions."""
import json, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
NEW_VERSION = "0.9.0-rc1"
for v in ("fabric-1.20.1",):
    # gradle.properties
    p = root + "/" + v + "/gradle.properties"
    s = open(p, encoding="utf-8").read()
    s = s.replace("mod_version=0.1.0", "mod_version=" + NEW_VERSION)
    open(p, "w", encoding="utf-8").write(s)
    # fabric.mod.json
    p2 = root + "/" + v + "/src/main/resources/fabric.mod.json"
    d = json.load(open(p2, encoding="utf-8"))
    d["version"] = "${version}"  # keep gradle expansion
    d["description"] = ("StarCore Tech - 科技与自动化大型模组 | Pre-release 1 | "
                        "282 方块/物品 + 320 配方 + 核电站 + 公司帝国 + 生态总线 + MixinExtras")
    json.dump(d, open(p2, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
    open(p2, "a").write("\n")
    print(v, "version ->", NEW_VERSION)
