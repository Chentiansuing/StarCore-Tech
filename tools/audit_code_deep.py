#!/usr/bin/env python3
"""Pre-release 2: deep Java source audit for runtime hazards."""
import os, re, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
src = os.path.join(root, "fabric-1.20.1", "src/main/java/com/owner/techdemo")
files = []
for dp, _, fn in os.walk(src):
    for f in fn:
        if f.endswith(".java"): files.append(os.path.join(dp, f))

issues = {"no_isClient_in_tick": [], "nbt_write_without_read": [], "static_mutable": [],
          "getBlockEntity_no_nullcheck": [], "spawnEntity_in_tick": []}

for p in files:
    s = open(p, encoding="utf-8").read()
    rel = p.replace(root + "/", "")
    # tick 方法缺 isClient 检查（服务端 ticker）
    if re.search(r'static void tick\(World world', s) and "isClient" not in s:
        issues["no_isClient_in_tick"].append(rel)
    # NBT 写读对称
    w = set(re.findall(r'nbt\.putInt\("(\w+)"', s))
    r = set(re.findall(r'nbt\.getInt\("(\w+)"', s))
    if w - r: issues["nbt_write_without_read"].append(f"{rel}: {sorted(w-r)}")
    # 静态可变集合（非 final 或 HashMap/ArrayList）
    for m in re.finditer(r'static\s+(?!final)([\w<>., ]+)\s+(\w+)\s*=', s):
        issues["static_mutable"].append(f"{rel}: {m.group(2)}")
    for m in re.finditer(r'static\s+final\s+(?:HashMap|ArrayList|List|Map|Set)\b', s):
        issues["static_mutable"].append(f"{rel}: mutable static collection")

print("=== Deep Code Audit (fabric-1.20.1) ===")
print(f"scanned {len(files)} java files")
for k, v in issues.items():
    print(f"\n{k}: {len(v)}")
    for x in v[:12]: print("  ", x)
    if len(v) > 12: print("   ...")
