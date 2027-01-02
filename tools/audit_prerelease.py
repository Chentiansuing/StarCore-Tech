#!/usr/bin/env python3
"""Pre-release audit: verify every registered block has textures, models, recipes, translations."""
import json, os, sys
from collections import defaultdict

root = sys.argv[1] if len(sys.argv) > 1 else "."
versions = ("fabric-1.20.1",)

for v in versions:
    base = os.path.join(root, v, "src/main/resources")
    assets = os.path.join(base, "assets/starcoretech")
    data = os.path.join(base, "data/starcoretech")
    blockstates = set(f[:-5] for f in os.listdir(os.path.join(assets, "blockstates")) if f.endswith(".json"))
    textures = set(f[:-4] for f in os.listdir(os.path.join(assets, "textures/block")) if f.endswith(".png"))
    models_block = set(f[:-5] for f in os.listdir(os.path.join(assets, "models/block")) if f.endswith(".json"))
    recipes = set(f[:-5] for f in os.listdir(os.path.join(data, "recipes")) if f.endswith(".json"))
    zh = json.load(open(os.path.join(assets, "lang/zh_cn.json"), encoding="utf-8"))
    en = json.load(open(os.path.join(assets, "lang/en_us.json"), encoding="utf-8"))

    issues = defaultdict(list)
    for name in sorted(blockstates):
        if name not in textures: issues["missing_texture"].append(name)
        if name not in models_block: issues["missing_model"].append(name)
        if name not in recipes: issues["missing_recipe"].append(name)
        if f"block.starcoretech.{name}" not in zh: issues["missing_zh"].append(name)
        if f"block.starcoretech.{name}" not in en: issues["missing_en"].append(name)

    # 收集所有模型实际引用的纹理（支持 cube / cube_all / item 等）
    referenced = set()
    for sub in ("models/block", "models/item"):
        mdir = os.path.join(assets, sub)
        if not os.path.isdir(mdir): continue
        for fn in os.listdir(mdir):
            if not fn.endswith(".json"): continue
            try:
                tx = json.load(open(os.path.join(mdir, fn), encoding="utf-8")).get("textures", {})
            except Exception:
                continue
            for val in tx.values():
                if isinstance(val, str) and "#" not in val:
                    referenced.add(val.split("/")[-1])

    # 孤儿纹理（无 blockstate 且未被任何模型引用）
    for name in sorted(textures - blockstates - referenced):
        # labPBR / Iris 光追材质贴图由着色器按后缀自动加载，不出现在模型 JSON 中
        if name.endswith(("_s", "_n", "_e")):
            continue
        if name not in ("corp_coin","uranium_ore_item","enriched_uranium","fuel_rod_item","corp_seal",
                        "corp_contract","corp_badge","corp_stock","corp_bond","corp_briefcase",
                        "portal_key","nanite",
                        "corp_pen","corp_notebook","corp_folder","corp_stamp","corp_ink",
                        "cable_item","gear_item_a1","lock_item","rail","tech_core",
                        "toy_nuke","printed_document","aluminum_ingot","eco_fertilizer_item","github_card",
                        "moonstone_ingot","lunar_iron_ingot","rocket_fuel","spacesuit","star_chart",
                        "energy_chip",
                        "corp_calculator_item","corp_receipt","corp_check","corp_coupon","corp_gift_card"):
            issues["orphan_texture"].append(name)

    # mixin 配置
    mixin_ok = os.path.exists(os.path.join(base, "starcoretech.mixins.json"))
    modjson = json.load(open(os.path.join(base, "fabric.mod.json"), encoding="utf-8"))
    mixin_registered = "starcoretech.mixins.json" in modjson.get("mixins", [])

    print(f"\n=== {v} ===")
    print(f" blockstates={len(blockstates)} textures={len(textures)} models={len(models_block)} recipes={len(recipes)} lang_keys={len(zh)}")
    print(f" mixin_config={mixin_ok} registered={mixin_registered} client_entry={bool(modjson['entrypoints'].get('client'))}")
    total = 0
    for k, names in sorted(issues.items()):
        print(f"  {k}: {len(names)} -> {names[:8]}{'...' if len(names)>8 else ''}")
        total += len(names)
    print(f"  TOTAL ISSUES: {total}")
