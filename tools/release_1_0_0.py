#!/usr/bin/env python3
"""1.0.0: version bump + documentation for the first stable release."""
import json, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."

for v in ("fabric-1.20.1",):
    # gradle.properties
    p = f"{root}/{v}/gradle.properties"
    s = open(p, encoding="utf-8").read()
    s = s.replace("mod_version=0.9.0-rc2-hotfix3", "mod_version=1.0.0")
    open(p, "w", encoding="utf-8").write(s)
    # fabric.mod.json 描述
    p2 = f"{root}/{v}/src/main/resources/fabric.mod.json"
    d = json.load(open(p2, encoding="utf-8"))
    d["description"] = ("StarCore Tech - 科技与自动化大型模组 | v1.0.0 正式版 | "
                        "282 方块/物品 + 320 配方 + 核电站 + 公司帝国 + 生态总线 + MixinExtras")
    json.dump(d, open(p2, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
    open(p2, "a").write("\n")
    print(v, "-> 1.0.0")

# TechDemo 启动日志
for v in ("fabric-1.20.1",):
    p = f"{root}/{v}/src/main/java/com/owner/techdemo/TechDemo.java"
    s = open(p, encoding="utf-8").read()
    import re
    s = re.sub(r"Beta 3 / Future-Platform, MixinExtras", "v1.0.0 STABLE / Future-Platform, MixinExtras", s)
    open(p, "w", encoding="utf-8").write(s)
    print(v, "TechDemo log -> v1.0.0")
