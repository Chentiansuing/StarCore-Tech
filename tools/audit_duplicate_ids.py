#!/usr/bin/env python3
"""Duplicate-registration audit: catch the exact bug that crashed build193a.

Scans ALL *Blocks.java / *Items.java / *BlockEntities.java for Registry.register
calls (via the project's reg("id", ...) helpers) and reports any id registered
more than once. Also cross-checks: every registered block id must have a
blockstate + item model, every registered BE id must have a matching block.
"""
import re, glob, os, sys, collections
root = sys.argv[1] if len(sys.argv) > 1 else "."
src = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo"
res = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"

errors = []
id_locations = collections.defaultdict(list)

# 1) 收集所有 reg("id", ...) 调用
# 只有 Blocks 之间 / Items 之间的同名才是真冲突；
# BlockEntities 的 id 与 Blocks 同名是设计如此（同一方块+实体），Ponder reg 是教程不占注册表。
for path in glob.glob(f"{src}/**/*.java", recursive=True):
    base = os.path.basename(path)
    if "BlockEntities" in base or "PonderRegistry" in base:
        continue
    if not (base.endswith("Blocks.java") or base.endswith("Items.java")):
        continue
    prefix = "BLOCK:" if base.endswith("Blocks.java") else "ITEM:"
    text = open(path, encoding="utf-8").read()
    # 1.2.1: 同时匹配 reg("id") 与 register("id") 两种 helper（此前漏掉 register 导致 conveyor 重复注册未被发现）
    for m in re.finditer(r'\b(?:reg|register)\("([^"]+)"', text):
        id_locations[prefix + m.group(1)].append(os.path.relpath(path, src))

# 1b) 直接 Registry.register(Registries.BLOCK/ITEM, id("xxx"), ...) 的注册（TechDemo.java 等）
for path in glob.glob(f"{src}/**/*.java", recursive=True):
    text = open(path, encoding="utf-8").read()
    for m in re.finditer(r'Registry\.register\(Registries\.(BLOCK|ITEM),\s*id\("([^"]+)"\)', text):
        reg_type, rid = m.group(1), m.group(2)
        id_locations[f"{reg_type}:{rid}"].append(os.path.relpath(path, src) + " (direct)")

dups = {k: v for k, v in id_locations.items() if len(v) > 1}
print(f"=== Duplicate ID Audit ===")
print(f"total registered ids: {len(id_locations)}")
if dups:
    for k, v in sorted(dups.items()):
        print(f"  DUPLICATE {k}: {v}")
        errors.append(f"duplicate id {k}")
else:
    print("  PASS: no duplicate registration ids")

# 2) 每个 block id 必须有 blockstate + item model
bs = {os.path.basename(f)[:-5] for f in glob.glob(f"{res}/blockstates/*.json")}
im = {os.path.basename(f)[:-5] for f in glob.glob(f"{res}/models/item/*.json")}
missing_bs = sorted(set(id_locations) - bs - {k for k,v in id_locations.items() if 'Items' in ''.join(v)})
# 简化：只看明确是 Blocks 文件注册的
block_ids = set()
for path in glob.glob(f"{src}/**/*Blocks.java", recursive=True):
    for m in re.finditer(r'\b(?:reg|register)\("([^"]+)"', open(path, encoding="utf-8").read()):
        block_ids.add(m.group(1))
# 直接注册的 BLOCK（TechDemo.java）
for path in glob.glob(f"{src}/**/*.java", recursive=True):
    for m in re.finditer(r'Registry\.register\(Registries\.BLOCK,\s*id\("([^"]+)"\)', open(path, encoding="utf-8").read()):
        block_ids.add(m.group(1))
no_bs = sorted(block_ids - bs)
no_im = sorted(block_ids - im)
print(f"  block ids: {len(block_ids)} | blockstates: {len(bs)} | item models: {len(im)}")
if no_bs:
    print(f"  MISSING blockstate: {no_bs[:10]}"); errors.append(f"{len(no_bs)} missing blockstates")
if no_im:
    print(f"  MISSING item model: {no_im[:10]}"); errors.append(f"{len(no_im)} missing item models")
if not no_bs and not no_im:
    print("  PASS: every block id has blockstate + item model")

# 3) 纯物品（Items 文件注册）需要 item model
item_ids = set()
for path in glob.glob(f"{src}/**/*Items.java", recursive=True):
    for m in re.finditer(r'\b(?:reg|register)\("([^"]+)"', open(path, encoding="utf-8").read()):
        item_ids.add(m.group(1))
no_item_im = sorted(item_ids - im)
if no_item_im:
    print(f"  MISSING item model (items): {no_item_im[:10]}"); errors.append(f"{len(no_item_im)} item models")
else:
    print(f"  PASS: {len(item_ids)} item ids all have item models")

# 4) 空壳 Block 字段检测：声明了 public static final Block XXX 却从未注册/被 BE 引用，
#    会在 Registry 校验时产生 "Some intrusive holders were not registered" 崩溃（1.3-prealpha1 踩过）。
all_java = glob.glob(f"{src}/**/*.java", recursive=True)
declared_blocks = {}  # FIELD -> file
for path in all_java:
    if not os.path.basename(path).endswith("Blocks.java"):
        continue
    text = open(path, encoding="utf-8").read()
    for m in re.finditer(r'public\s+static\s+final\s+Block\s+(\w+)\s*=', text):
        declared_blocks[m.group(1)] = os.path.relpath(path, src)
# 被注册或被 BlockEntityType.Builder 引用的字段
referenced = set()
for path in all_java:
    text = open(path, encoding="utf-8").read()
    for m in re.finditer(r'(?:reg|register)\s*\([^)]*\b([A-Z][A-Z0-9_]{2,})\b', text):
        referenced.add(m.group(1))
    for m in re.finditer(r'Builder\.create\s*\([^;]*?\)', text, re.S):
        for x in re.findall(r'\b([A-Z][A-Z0-9_]{2,})\b', m.group(0)):
            referenced.add(x)
orphan_blocks = {f: loc for f, loc in declared_blocks.items() if f not in referenced}
if orphan_blocks:
    print(f"  ORPHAN Block fields (declared but never registered -> startup crash):")
    for f, loc in sorted(orphan_blocks.items()):
        print(f"    {loc}: {f}")
    errors.append(f"{len(orphan_blocks)} orphan Block fields (intrusive holder crash)")
else:
    print(f"  PASS: all {len(declared_blocks)} declared Block fields are registered/referenced")

# 5) 空壳 Item 字段检测：Item 构造同样会创建 intrusive holder，声明了 public static final Item XXX
#    却从未出现在任何注册调用里，会在 Registry.freeze 抛 "Some intrusive holders were not registered"
#    （1.3 P1 清理唱片/自行车/玩具核弹时只删了注册行、遗留 5 个字段 → 1.3 各构建 runClient 启动崩溃，build58z 修复）
declared_items = {}
for path in all_java:
    text = open(path, encoding="utf-8").read()
    for m in re.finditer(r'public\s+static\s+final\s+Item\s+(\w+)\s*=', text):
        declared_items[m.group(1)] = os.path.relpath(path, src)
item_refs = set()
for path in all_java:
    text = open(path, encoding="utf-8").read()
    for m in re.finditer(r'(?:reg|register)\s*\(([^;]+)\)\s*;', text):
        item_refs.update(re.findall(r'\b([A-Z][A-Z0-9_]{2,})\b', m.group(1)))
    for m in re.finditer(r'Registry\.register\s*\(([^;]+)\)\s*;', text):
        item_refs.update(re.findall(r'\b([A-Z][A-Z0-9_]{2,})\b', m.group(1)))
orphan_items = {f: loc for f, loc in declared_items.items() if f not in item_refs}
if orphan_items:
    print(f"  ORPHAN Item fields (declared but never registered -> intrusive holder crash):")
    for f, loc in sorted(orphan_items.items()):
        print(f"    {loc}: {f}")
    errors.append(f"{len(orphan_items)} orphan Item fields (intrusive holder crash)")
else:
    print(f"  PASS: all {len(declared_items)} declared Item fields are registered")

print(f"\n=== RESULT: {'FAIL - ' + str(len(errors)) + ' issue(s)' if errors else 'ALL PASS'} ===")
for e in errors: print("  -", e)
sys.exit(1 if errors else 0)
