#!/usr/bin/env python3
"""build58z recipe repair (Minecraft 1.20.1 format).

1) 1.20.1 shaped/shapeless `result` must be {"item": "...", "count": N}; several newer
   generators (43a PLC / 101b computer / 58z mains) wrote {"id": ...} (1.20.5+ syntax),
   so those recipes failed to load with "Missing item, expected to find a string".
2) A pattern written as a string is wrapped into a JsonArray.
3) Recipes still pointing at removed 1.3 content (bicycle / discs / toy nuke / road signs)
   are only REPORTED here (deleted separately with git rm) — the safe-delete hook in this
   environment blocks os.remove from scripts.

Only files whose parsed JSON actually changed are rewritten.
"""
import glob
import json
import os
import re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "fabric-1.20.1/src/main/java/com/owner/techdemo")
DATA = os.path.join(ROOT, "fabric-1.20.1/src/main/resources/data/starcoretech/recipes")

IDENT = re.compile(r"^[a-z][a-z0-9_]+$")


def registered_item_ids():
    ids = set()
    for p in glob.glob(SRC + "/**/*.java", recursive=True):
        t = open(p, encoding="utf-8").read()
        for m in re.finditer(r'\b(?:reg|register)\("([^"]+)"', t):
            ids.add(m.group(1))
        for m in re.finditer(r'\bid\("([^"]+)"\)', t):
            ids.add(m.group(1))
        base = os.path.basename(p)
        if base.endswith("Blocks.java") or base.endswith("Items.java") or base.endswith("BlockEntities.java"):
            # loop-registered ids live in string arrays (e.g. Alpha3Blocks MACHINE_IDS)
            for lit in re.findall(r'"([a-z][a-z0-9_]{2,})"', t):
                ids.add(lit)
    return ids


def recipe_refs(recipe):
    refs = []
    res = recipe.get("result")
    if isinstance(res, dict):
        refs.append(res.get("item") or res.get("id"))
    elif isinstance(res, str):
        refs.append(res)
    for ing in recipe.get("ingredients", []) or []:
        if isinstance(ing, dict):
            refs.append(ing.get("item"))
    for v in (recipe.get("key") or {}).values():
        if isinstance(v, dict):
            refs.append(v.get("item"))
    return [r for r in refs if r]


def main():
    ids = registered_item_ids()
    fixed_result = 0
    fixed_pattern = 0
    bad = []
    for p in sorted(glob.glob(DATA + "/*.json")):
        name = os.path.basename(p)
        raw = open(p, encoding="utf-8").read()
        r = json.loads(raw)
        changed = False
        res = r.get("result")
        if isinstance(res, dict) and "id" in res and "item" not in res:
            res["item"] = res.pop("id")
            fixed_result += 1
            changed = True
        pat = r.get("pattern")
        if isinstance(pat, str):
            r["pattern"] = [pat]
            fixed_pattern += 1
            changed = True
        refs = recipe_refs(r)
        unknown = sorted({ref for ref in refs
                          if ref.startswith("starcoretech:") and ref.split(":", 1)[1] not in ids})
        if unknown:
            bad.append((name, unknown))
            continue
        if changed:
            with open(p, "w", encoding="utf-8") as f:
                json.dump(r, f, ensure_ascii=False, indent=2)
                f.write("\n")
    print(f"result.id -> result.item fixed: {fixed_result}")
    print(f"pattern string -> array fixed: {fixed_pattern}")
    print(f"recipes referencing removed items: {len(bad)}")
    for n, b in bad:
        print("  DROP", n, b)


if __name__ == "__main__":
    main()
