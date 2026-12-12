#!/usr/bin/env python3
"""Generate blockstates and block models for StarCore Tech Demo 3 blocks."""
import json
import os
import sys

BLOCKS = [
    "advanced_hopper", "fan", "conveyor", "cardboard", "pc_case",
    "wheel", "super_motor", "shared_chest", "teleporter", "axle",
    # Demo 4
    "large_chest", "battery_basic", "battery_advanced", "battery_ultimate",
    "fluid_tank", "auto_furnace",
    # Pre-Alpha 1
    "item_viewer", "advanced_furnace", "explosion_generator", "mid_pc_case",
    "cable", "pipe", "lamp", "parking_space", "bicycle", "mega_shared_chest",
    "lock", "power_station", "fast_redstone_repeater", "block_heater", "gear",
    "max_tnt", "explosion_suppressor", "pull_rope", "portable_teleporter",
    # Alpha 1
    "battery_tier1", "battery_tier2", "charger", "ponder", "steel_cable",
    "cart", "snowplow", "disc_star", "disc_note", "disc_sun", "factory_power",
    "connector", "large_gear", "gear_item", "excavator", "vacuum_hopper",
    "fast_redstone", "oil_drum", "steam_engine", "power_axle", "crusher_wheel",
    "water_wheel", "windmill_fan", "npc_worker",
    # Alpha 2
    "computer", "network_core", "network_cable", "energy_wire",
    "energy_distributor", "fluid_pipe", "fluid_pump", "fluid_valve",
    "machine_frame", "machine_core", "conveyor_v2", "item_splitter",
    "item_merger", "network_terminal", "logic_gate", "sensor", "charger_station",
]


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else "."
    for version in ("fabric-1.20.1", "fabric-1.20.4"):
        assets = os.path.join(root, version, "src/main/resources/assets/starcoretech")
        for name in BLOCKS:
            # blockstate: single variant
            state_path = os.path.join(assets, "blockstates", name + ".json")
            write(state_path, {
                "variants": {
                    "": { "model": "starcoretech:block/" + name }
                }
            })
            # model: cube with all six faces using the same texture
            model_path = os.path.join(assets, "models/block", name + ".json")
            tex = "starcoretech:block/" + name
            write(model_path, {
                "parent": "minecraft:block/cube_all",
                "textures": { "all": tex }
            })
            # item model: references the block model
            item_path = os.path.join(assets, "models/item", name + ".json")
            write(item_path, {
                "parent": "starcoretech:block/" + name
            })
    print(f"Generated blockstates/models for {len(BLOCKS)} blocks x 2 versions")


if __name__ == "__main__":
    main()
