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
    # Beta 3 - nuclear + company (80)
    "reactor_core", "cooling_tower", "control_rod", "uranium_centrifuge", "steam_turbine",
    "reactor_casing_b3", "fuel_rod", "radiation_detector", "corp_terminal",
    "corp_desk", "corp_chair", "corp_cabinet", "corp_bookshelf", "corp_clock", "corp_whiteboard",
    "corp_printer", "corp_scanner", "corp_shredder", "corp_stapler", "corp_lamp", "corp_carpet",
    "corp_partition", "corp_plant", "corp_water_cooler", "corp_nameplate",
    "corp_vault", "corp_atm", "corp_cash_register", "corp_safe", "corp_coin_stacker", "corp_teller_window",
    "corp_ledger", "corp_calculator", "corp_audit_terminal", "corp_exchange_machine", "corp_tax_office",
    "corp_payroll_terminal", "corp_invoice_printer", "corp_gold_reserve", "corp_accounting_desk", "corp_financial_server",
    "corp_shipping_crate", "corp_loading_dock", "corp_forklift_dock", "corp_warehouse_rack", "corp_barcode_scanner",
    "corp_conveyor_hub", "corp_sorting_machine", "corp_package_wrapper", "corp_delivery_terminal", "corp_cargo_lift",
    "corp_dock_marker", "corp_freight_elevator", "corp_storage_pod", "corp_logistics_beacon", "corp_manifest_writer", "corp_sealing_machine",
    "corp_boss_office", "corp_meeting_table", "corp_projector", "corp_hr_terminal", "corp_scheduler",
    "corp_performance_board", "corp_intercom", "corp_access_control", "corp_keycard_reader", "corp_surveillance_camera",
    "corp_security_desk", "corp_announcement_system", "corp_conference_room", "corp_executive_chair", "corp_strategy_map", "corp_ceo_terminal",
    "corp_logo_block", "corp_neon_sign", "corp_floor_tile", "corp_ceiling_light", "corp_glass_wall",
    "corp_marble_column", "corp_reception_desk", "corp_lounge_sofa", "corp_coffee_machine", "corp_vending_machine",
    "corp_billboard", "corp_banner", "corp_potted_plant", "corp_fountain", "corp_statue", "corp_roof_beacon",
    # 1.1 Alpha 1
    "smart_farm", "ai_core", "drone_pad", "hydroponics_bed", "irrigation_sprinkler", "greenhouse_glass", "compost_tumbler", "biogas_generator", "mushroom_farm", "apiary", "seed_analyzer", "crop_scanner", "fertilizer_mixer", "auto_planter", "harvester_mk2", "robot_platform", "robot_arm_mk3", "robot_charger", "robot_programmer", "sensor_array", "servo_motor", "hydraulic_piston", "ai_server", "drone_launcher", "robot_storage", "signal_tower", "maintenance_bay",
    # build 110a
    "redstone_randomizer", "redstone_repeater", "iron_chest", "nuke_factory", "fast_fan", "printer", "nuclear_reactor_mk2", "nuclear_cooling_pump", "nuclear_fuel_refinery", "nuclear_waste_barrel", "nuclear_control_panel", "nuclear_turbine_housing", "transmission_shaft", "transmission_gear", "transmission_clutch", "transmission_bearing", "transmission_joint", "joystick", "pulley_block", "pulley_rope", "pulley_winch", "pulley_anchor", "aluminum_ore", "aluminum_block", "aluminum_ingot_block", "aluminum_plate", "aluminum_foil", "roadsign", "eco_fertilizer", "github_portal", "toy_nuke_display",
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
