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
    # Alpha 3 - 组合机械
    "auto_workbench", "combo_furnace", "pulverizer", "compressor", "assembler",
    "smelter", "crafter", "recycler", "presser", "cutter", "mixer", "separator",
    # Alpha 3 - 工具/轨道
    "trash", "collector", "magnet", "timer", "counter",
    "powered_rail", "detector_rail", "booster_rail", "cart_loader", "cart_unloader",
    # Alpha 3 - 功能方块
    "alloy_furnace", "quarry", "planter", "harvester", "water_pump", "liquid_tank",
    "silo", "redstone_clock", "industrial_light", "reinforced_glass", "machine_casing",
    "copper_block", "steel_block", "rubber_block", "circuit_board", "gearbox",
    "bearing", "flywheel", "clutch", "piston_head", "drill_bit", "saw_blade",
    "crusher_jaw", "heat_exchanger", "cooling_fin", "pressure_gauge", "valve_wheel",
    "filter_mesh", "intake_fan", "exhaust_pipe", "lubricant_tank", "redstone_battery",
    "solenoid", "capacitor", "transformer", "breaker",
    # Alpha 4
    "factory_core", "factory_casing", "robotic_arm", "vehicle_chassis",
    "auto_builder", "crusher_mk2", "refinery", "assembler_mk2",
    # Beta 1 (Future-Platform)
    "portal_core", "portal_frame", "upgrade_station", "quantum_storage", "auto_miner",
    "matter_converter", "time_accelerator", "network_relay", "hologram_projector",
    "redstone_programmer", "fusion_reactor", "energy_core_mk3", "item_teleporter",
    "industrial_furnace", "cryo_chamber", "reactor_casing", "quantum_circuit",
    "nanite_assembler", "data_bank", "power_junction", "signal_booster",
    "void_extractor", "star_forge", "gravity_generator",
    # Beta 2
    "eco_core", "boosted_processor", "dimension_anchor", "bio_reactor", "crop_tender",
    "auto_harvester", "irrigation_pump", "fertilizer_synth", "meat_synthesizer",
    "ore_enricher", "gem_cutter", "alloy_smelter", "part_assembler",
    "robot_arm_advanced", "conveyor_junction", "item_laser", "energy_laser",
    "security_terminal", "redstone_computer", "data_server", "holo_display",
    "climate_controller", "lightning_rod", "radiation_shield", "anti_gravity_platform",
    "portal_resonator", "dimension_stabilizer",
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
