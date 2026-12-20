#!/usr/bin/env python3
"""Generate survival crafting recipes for all StarCore Tech blocks. Pure stdlib."""
import json, os, sys

# 方块分类 → 配方材料（让配方有逻辑性）
CATEGORIES = {
    # 电力/能源 - 铁+红石+金
    'power': ['battery_basic','battery_advanced','battery_ultimate','battery_tier1','battery_tier2',
              'power_station','factory_power','charger','charger_station','energy_distributor',
              'redstone_battery','capacitor','transformer','breaker','solenoid','charge_control'],
    # 传动/机械 - 铁锭+齿轮
    'kinetic': ['axle','gear','gear_item','large_gear','power_axle','crusher_wheel','water_wheel',
                'windmill_fan','steam_engine','gearbox','bearing','flywheel','clutch','piston_head',
                'drill_bit','saw_blade','crusher_jaw','machine_frame','machine_core','super_motor',
                'wheel','industrial_light','machine_casing'],
    # 物流/存储 - 木板+铁
    'storage': ['large_chest','mega_shared_chest','shared_chest','fluid_tank','fluid_pipe','oil_drum',
                'silo','liquid_tank','cart','advanced_hopper','vacuum_hopper','conveyor','conveyor_v2',
                'item_splitter','item_merger','collector','trash','magnet','filter_mesh','intake_fan',
                'exhaust_pipe','lubricant_tank'],
    # 功能机器 - 铁+红石
    'machine': ['auto_furnace','advanced_furnace','explosion_generator','auto_workbench','combo_furnace',
                'pulverizer','compressor','assembler','smelter','crafter','recycler','presser','cutter',
                'mixer','separator','crusher_mk2','refinery','assembler_mk2','alloy_furnace','quarry',
                'planter','harvester','water_pump','excavator','block_heater','item_viewer','npc_worker',
                'auto_builder','robotic_arm','vehicle_chassis'],
    # 红石/逻辑 - 红石+金
    'redstone': ['fast_redstone','fast_redstone_repeater','fast_redstone_dust','pull_rope','logic_gate',
                 'sensor','redstone_clock','detector_rail','explosion_suppressor','max_tnt'],
    # 轨道 - 铁+木
    'rail': ['powered_rail','booster_rail','cart_loader','cart_unloader'],
    # 网络/电脑 - 金+红石
    'network': ['computer','network_core','network_cable','network_terminal','steel_cable','cable',
                'connector','cable_item','circuit_board'],
    # 建筑/装饰 - 石头/木板
    'building': ['tech_core','advanced_hopper_base','cardboard','pc_case','mid_pc_case','lamp',
                 'parking_space','lock','lock_item','bicycle','portable_teleporter','reinforced_glass',
                 'copper_block','steel_block','rubber_block','pressure_gauge','valve_wheel',
                 'heat_exchanger','cooling_fin','disc_star','disc_note','disc_sun'],
    # 宇宙/特殊
    'special': ['ponder','gear','max_tnt','explosion_suppressor'],
}

# 材料配方：(主键材料, 副键材料, 数量)
MATERIALS = {
    'power':    ('minecraft:iron_ingot', 'minecraft:redstone', 1),
    'kinetic':  ('minecraft:iron_ingot', 'starcoretech:steel_cable', 1),
    'storage':  ('minecraft:oak_planks', 'minecraft:iron_ingot', 2),
    'machine':  ('minecraft:iron_ingot', 'starcoretech:circuit_board', 1),
    'redstone': ('minecraft:redstone', 'minecraft:gold_ingot', 2),
    'rail':     ('minecraft:iron_ingot', 'minecraft:oak_planks', 4),
    'network':  ('minecraft:gold_ingot', 'minecraft:redstone', 2),
    'building': ('minecraft:stone', 'minecraft:iron_ingot', 4),
    'special':  ('minecraft:diamond', 'minecraft:redstone', 1),
}

# 不生成配方（已有或特殊）
SKIP = {'energy_chip'}  # 已有 shaped 配方

def category_of(name):
    for cat, names in CATEGORIES.items():
        if name in names: return cat
    # 默认按名字猜测
    if any(k in name for k in ('battery','power','charger','energy')): return 'power'
    if any(k in name for k in ('gear','axle','wheel','motor','casing')): return 'kinetic'
    if any(k in name for k in ('chest','tank','hopper','conveyor','cart')): return 'storage'
    if any(k in name for k in ('furnace','crusher','assembler','refinery','builder')): return 'machine'
    if any(k in name for k in ('redstone','rail','signal')): return 'redstone'
    return 'building'

def make_recipe(name, cat):
    a, b, count = MATERIALS[cat]
    # shaped 3x3: A A A / A B A / A A A 环绕式（省材料版用 shapeless）
    return {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [
            {"item": a}, {"item": b}
        ],
        "result": {"item": "starcoretech:" + name, "count": count}
    }

def main():
    root = sys.argv[1] if len(sys.argv) > 1 else "."
    # 收集所有方块（从 blockstates 文件）
    assets = os.path.join(root, "fabric-1.20.1", "src/main/resources/assets/starcoretech")
    blockstates = os.path.join(assets, "blockstates")
    names = sorted(f[:-5] for f in os.listdir(blockstates) if f.endswith('.json'))
    total = 0
    for version in ('fabric-1.20.1',):
        data_dir = os.path.join(root, version, "src/main/resources/data/starcoretech/recipes")
        os.makedirs(data_dir, exist_ok=True)
        for name in names:
            if name in SKIP: continue
            cat = category_of(name)
            recipe = make_recipe(name, cat)
            with open(os.path.join(data_dir, name + ".json"), "w", encoding="utf-8") as f:
                json.dump(recipe, f, indent=2, ensure_ascii=False)
                f.write("\n")
            total += 1
    print(f"Generated {total} survival recipes ({len(names)} blocks x 2 versions)")

if __name__ == "__main__": main()
