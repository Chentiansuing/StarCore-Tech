#!/usr/bin/env python3
"""Register mixins config in fabric.mod.json for both versions."""
import json, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
for v in ("fabric-1.20.1",):
    p = root + "/" + v + "/src/main/resources/fabric.mod.json"
    d = json.load(open(p, encoding="utf-8"))
    mixins = d.get("mixins", [])
    if "starcoretech.mixins.json" not in mixins:
        mixins.append("starcoretech.mixins.json")
    d["mixins"] = mixins
    json.dump(d, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
    open(p, "a").write("\n")
    print(v, "mixins registered:", mixins)
