#!/usr/bin/env python3
"""1.3 正式版 — 清理几乎没用的纳米系列方块（8 个）及对应实体/资源/配方/语言项。"""
import json
import re
import shutil
from pathlib import Path

ROOT = Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
J = ROOT / "fabric-1.20.1/src/main/java/com/owner/techdemo/nano1"
R = ROOT / "fabric-1.20.1/src/main/resources"
A = R / "assets/starcoretech"
D = R / "data/starcoretech"

REMOVE_IDS = [
    "nano_replicator", "nano_disassembler", "nano_fabricator", "nano_injector",
    "nano_synthesizer", "nano_catalyst", "nano_molecular_bond", "circuit_nanocompute",
]
REMOVE_CLASSES = [
    "NanoReplicator", "NanoDisassembler", "NanoFabricator", "NanoInjector", "NanoSynthesizer",
]
REMOVE_FIELDS = ["NANO_" + c.replace("Nano", "").upper() for c in REMOVE_CLASSES] + [
    "NANO_CATALYST", "NANO_MOLECULAR_BOND"
]

# 1) Java 字段 / 注册 / 事件分支
p = J / "Nano1Blocks.java"
s = p.read_text(encoding="utf-8")
for f in REMOVE_FIELDS:
    s = re.sub(r"^.*\b" + f + r"\b.*\n", "", s, flags=re.M)
    s = re.sub(r"^.*reg\(\"[^\"]*\",\s*" + f + r"\);.*\n", "", s, flags=re.M)
p.write_text(s, encoding="utf-8")

p = J / "Nano1BlockEntities.java"
s = p.read_text(encoding="utf-8")
for f in REMOVE_FIELDS[:5]:
    s = re.sub(r"^.*\b" + f + r"\b.*\n", "", s, flags=re.M)
p.write_text(s, encoding="utf-8")

p = J / "Nano1Events.java"
s = p.read_text(encoding="utf-8")
for c in REMOVE_CLASSES:
    s = re.sub(r"^import .*\b" + c + r"BlockEntity;\n", "", s, flags=re.M)
    s = re.sub(r"\} else if \(be instanceof " + c + r"BlockEntity\) \{.*?\n(?=\s*\} else if|\s*\})",
               "", s, flags=re.S)
p.write_text(s, encoding="utf-8")

for c in REMOVE_CLASSES:
    f = J / "entity" / (c + "BlockEntity.java")
    if f.exists(): f.unlink()

# 2) 资源 / 配方 / 掉落表 / 语言项
removed = 0
for ident in REMOVE_IDS:
    candidates = [
        A / "blockstates" / (ident + ".json"),
        A / "models/block" / (ident + ".json"),
        A / "models/item" / (ident + ".json"),
        A / "textures/block" / (ident + ".png"),
        A / "textures/block" / (ident + "_side.png"),
        A / "textures/block" / (ident + "_top.png"),
        A / "textures/block" / (ident + "_bottom.png"),
        D / "recipes" / (ident + ".json"),
        D / "loot_tables/blocks" / (ident + ".json"),
    ]
    for c in candidates:
        if c.exists():
            c.unlink()
            removed += 1
    for lp in (A / "lang").glob("*.json"):
        d = json.loads(lp.read_text(encoding="utf-8"))
        changed = False
        for k in ("block.starcoretech." + ident, "item.starcoretech." + ident):
            if k in d:
                del d[k]
                changed = True
        if changed:
            lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

print("removed nano ids:", len(REMOVE_IDS), "resource files:", removed)
