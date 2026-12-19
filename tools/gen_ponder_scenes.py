#!/usr/bin/env python3
"""Alpha2 build171a — generate Ponder scene definitions as JSON (Create-style).

Scans PonderRegistry(+Extra) registrations and emits data/starcoretech/ponder/
scenes.json. Each scene has 3 steps; each step places item "blocks" on an
isometric stage with a caption. PonderScreen renders them like Create Ponder.

JSON (not Java) avoids the JVM 64KB <clinit> limit.
"""
import re, json, os, sys, glob

root = sys.argv[1] if len(sys.argv) > 1 else "."
SRC = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/ponder"
OUT = f"{root}/fabric-1.20.1/src/main/resources/data/starcoretech/ponder/scenes.json"

CATEGORY_LAYOUT = {
    "机械动力源/Kinetic Sources": ("water_wheel", ["steel_cable", "battery_tier1"], ["charger", "advanced_furnace"]),
    "机械传动/Kinetic Blocks": ("large_gear", ["power_axle", "axle"], ["steel_cable", "connector"]),
    "机械器具/Kinetic Appliances": ("crusher_wheel", ["power_axle", "conveyor"], ["advanced_hopper", "large_chest"]),
    "流体系统/Fluid Manipulators": ("fluid_tank", ["pipe", "oil_drum"], ["advanced_furnace", "pipe"]),
    "物品运输/Item Transportation": ("conveyor", ["advanced_hopper", "conveyor"], ["vacuum_hopper", "large_chest"]),
    "红石逻辑/Logic Components": ("logic_processor", ["fast_redstone", "fast_redstone_repeater"], ["pull_rope", "charger"]),
    "电力系统/Power System": ("battery_tier1", ["steel_cable", "charger"], ["battery_tier2", "advanced_furnace"]),
    "物品存储/Storage": ("large_chest", ["mega_shared_chest", "advanced_hopper"], ["conveyor", "large_chest"]),
    "太空工程/Space Engineering": ("rocket_launcher", ["oxygen_generator", "space_station"], ["deep_space_radar", "moon_extractor"]),
    "核电系统/Nuclear Power": ("reactor_core", ["control_rod", "cooling_tower"], ["steam_turbine", "radiation_detector"]),
    "智慧农业与机器人": ("smart_farm", ["ai_core", "drone_platform"], ["bio_reactor", "composter"]),
    "聚变与粒子/Fusion & Particles": ("tokamak_reactor", ["magnetic_coil", "magnetic_coil"], ["fusion_generator", "particle_detector"]),
    "量子存储/Quantum Storage": ("quantum_storage_core", ["quantum_cell_4m", "quantum_drive"], ["matter_compressor", "quantum_terminal"]),
    "计算与数据处理/Computing": ("compute_core", ["compute_cpu", "compute_memory"], ["compute_gpu", "data_processor"]),
}
DEFAULT = ("tech_core", ["steel_cable", "energy_chip"], ["battery_tier1", "advanced_furnace"])


def sanitize(s):
    return s.replace("/", "_").replace("&", "and").replace(" ", "_").replace("-", "_")

# Load the set of REAL registered item ids (from item models) so scene pieces
# never render as the missing-texture red block fallback.
REAL_ITEMS = set(os.path.basename(f)[:-5] for f in glob.glob(
    f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech/models/item/*.json"))
FALLBACK_STAR = "tech_core"


def real(id):
    """Map a tutorial/entry id to a real registered item id."""
    return id if id in REAL_ITEMS else FALLBACK_STAR


entries = []
pat = re.compile(r'PonderRegistry\.regPublic\("([^"]+)",\s*"([^"]+)",\s*"([^"]+)"')
for fname in ("PonderRegistry.java", "PonderRegistryExtra.java"):
    p = f"{SRC}/{fname}"
    s = open(p, encoding="utf-8").read()
    for m in pat.finditer(s):
        entries.append((m.group(1), m.group(2), m.group(3)))
    for m in re.finditer(r'\breg\("([^"]+)",\s*([A-Z_]+),\s*"([^"]+)"', s):
        name, catconst, title = m.groups()
        for cm in re.finditer(r'public static final String (\w+) = "([^"]+)";', s):
            if cm.group(1) == catconst:
                entries.append((name, cm.group(2), title))
                break

seen, uniq = set(), []
for e in entries:
    if e[0] not in seen:
        seen.add(e[0]); uniq.append(e)
entries = uniq

scenes = {}
for name, cat, title in entries:
    core, support, build = CATEGORY_LAYOUT.get(cat, DEFAULT)
    star = name if name not in ("", "ponder") else core
    s1 = {
        "caption": f"§b§l步骤 1/3§0 —— 认识 §e{title}§0\n\n把这个方块放在工作台上。它是整个系统的核心。",
        "pieces": [{"id": real(star), "x": 0, "y": 0, "z": 0, "h": True}],
    }
    s2 = {
        "caption": "§b§l步骤 2/3§0 —— 连接配套部件\n\n围绕核心布置相关部件，让能量/物料可以流动。",
        "pieces": [
            {"id": real(star), "x": 0, "y": 0, "z": 0, "h": True},
            {"id": real(support[0]), "x": -2, "y": 0, "z": 0, "h": False},
            {"id": real(support[1] if len(support) > 1 else core), "x": 2, "y": 0, "z": 0, "h": False},
        ],
    }
    s3 = {
        "caption": "§b§l步骤 3/3§0 —— 建成完整系统\n\n接上输出与存储，系统即可自动运转。§n按 A/D 切换步骤§0，拖动鼠标旋转视角。",
        "pieces": [
            {"id": real(star), "x": 0, "y": 0, "z": 0, "h": False},
            {"id": real(build[0]), "x": -2, "y": 0, "z": -1, "h": False},
            {"id": real(build[1] if len(build) > 1 else core), "x": 2, "y": 0, "z": 1, "h": False},
            {"id": real(support[0]), "x": 0, "y": 0, "z": 2, "h": True},
        ],
    }
    scenes[sanitize(name)] = {"title": title, "steps": [s1, s2, s3]}

os.makedirs(os.path.dirname(OUT), exist_ok=True)
json.dump(scenes, open(OUT, "w", encoding="utf-8"), ensure_ascii=False)
empty = sum(1 for v in scenes.values() for s in v["steps"] if not s["pieces"])
print(f"generated {OUT}: {len(scenes)} scenes, empty-step-pieces={empty}")
