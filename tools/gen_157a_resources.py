#!/usr/bin/env python3
"""build157a resources: textures + models + recipes + lang (single version 1.20.1)."""
import os, struct, zlib, json, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
v = f"{root}/fabric-1.20.1"
assets = f"{v}/src/main/resources/assets/starcoretech"
data = f"{v}/src/main/resources/data/starcoretech/recipes"
SIZE = 16

def png(path, px):
    raw = b""
    for y in range(SIZE): raw += b"\x00" + b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def chunk(t, d): return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t+d) & 0xffffffff)
    out = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", SIZE, SIZE, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "wb").write(out)

def blank(c): return [c] * (SIZE*SIZE)
def setp(px, x, y, c):
    if 0 <= x < SIZE and 0 <= y < SIZE: px[y*SIZE+x] = c
def rect(px, x0, y0, x1, y1, c):
    for y in range(y0, y1+1):
        for x in range(x0, x1+1): setp(px, x, y, c)

STEEL=(96,104,112,255); IRON=(168,174,180,255); DARK=(26,28,36,255)
WHITE=(240,242,248,255); RED=(196,52,48,255); BLUE=(48,120,200,255)
CYAN=(96,216,224,255); PURPLE=(150,80,210,255); GOLD=(228,186,72,255)
GRAY=(120,126,134,255); LIGHT=(200,205,212,255); ORANGE=(224,140,48,255)

BLOCKS = {
 'rocket_pad':(STEEL,'pad'),'oxygen_generator':(CYAN,'tank'),'space_station_core':(WHITE,'core'),
 'deep_space_radar':(LIGHT,'dish'),'lunar_extractor':(BLUE,'drill'),
 'rocket_body':(WHITE,'body'),'rocket_fin':(RED,'fin'),'rocket_engine':(GRAY,'engine'),
 'rocket_nose':(RED,'nose'),'launch_tower':(IRON,'tower'),'fuel_tank':(GOLD,'tank'),
 'fuel_refinery':(ORANGE,'core'),'space_station_hull':(WHITE,'panel'),
 'space_station_window':(CYAN,'window'),'solar_panel':(BLUE,'solar'),
 'gravity_generator':(PURPLE,'core'),'airlock_door':(IRON,'door'),'docking_port':(GOLD,'pad'),
 'satellite_dish':(LIGHT,'dish'),'signal_relay':(CYAN,'antenna'),
 'quantum_antenna':(PURPLE,'antenna'),'star_map_table':(BLUE,'table'),
 'lunar_ore':(LIGHT,'ore'),'lunar_regolith':(GRAY,'regolith'),
 'moonstone_block':(CYAN,'panel'),'lunar_iron_ore':(IRON,'ore'),
 'lunar_rover':(WHITE,'rover'),'cargo_rocket':(RED,'body'),
 'space_elevator_base':(STEEL,'tower'),'teleport_gate':(PURPLE,'portal'),
 'vacuum_sealant':(CYAN,'tank'),
}
ITEMS = {
 'moonstone_ingot':(CYAN,'ingot'),'lunar_iron_ingot':(IRON,'ingot'),
 'rocket_fuel':(ORANGE,'bottle'),'spacesuit':(WHITE,'suit'),'star_chart':(BLUE,'chart'),
}

def tex(accent, pattern, i):
    px = blank(DARK)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y) % 4 == 0: setp(px, x, y, STEEL)
    rect(px, 1, 1, 14, 14, accent)
    if pattern == 'pad':
        rect(px, 3, 3, 12, 12, IRON)
        for x in (5, 10): rect(px, x, 5, x, 11, RED)
    elif pattern == 'tank':
        rect(px, 4, 2, 11, 13, IRON); rect(px, 5, 4, 10, 12, accent)
        setp(px, 7, 3, WHITE)
    elif pattern == 'core':
        for r in (3, 5):
            for a in range(16): setp(px, 7+int(r*(a*3.14159/8)), 7+int(r*(a*3.14159/8)), WHITE)
        setp(px, 7, 7, accent)
    elif pattern == 'dish':
        for a in range(16):
            setp(px, 7+int(6*(a*3.14159/8)), 7+int(3*(a*3.14159/8)), LIGHT)
        rect(px, 6, 7, 8, 13, IRON)
    elif pattern == 'drill':
        rect(px, 5, 2, 10, 9, IRON); rect(px, 6, 9, 9, 13, accent)
        setp(px, 7, 13, GOLD)
    elif pattern == 'body':
        rect(px, 6, 2, 9, 13, WHITE); rect(px, 6, 10, 9, 13, accent)
    elif pattern == 'fin':
        rect(px, 6, 2, 9, 13, WHITE); rect(px, 2, 9, 5, 13, RED); rect(px, 10, 9, 13, 13, RED)
    elif pattern == 'engine':
        rect(px, 4, 3, 11, 10, GRAY); rect(px, 5, 11, 10, 13, ORANGE)
    elif pattern == 'nose':
        for y in range(2, 13):
            wdt = (y-2)//3
            rect(px, 7-wdt, y, 7+wdt, y, accent)
    elif pattern == 'tower':
        rect(px, 3, 2, 5, 13, IRON); rect(px, 10, 2, 12, 13, IRON)
        for y in (4, 7, 10): rect(px, 5, y, 10, y, accent)
    elif pattern == 'panel':
        rect(px, 2, 2, 13, 13, WHITE)
        for y in range(3, 13, 3): rect(px, 3, y, 12, y, STEEL)
    elif pattern == 'window':
        rect(px, 2, 2, 13, 13, IRON); rect(px, 4, 4, 11, 11, CYAN)
        setp(px, 5, 5, WHITE)
    elif pattern == 'solar':
        rect(px, 1, 4, 14, 11, BLUE)
        for x in (4, 7, 10): rect(px, x, 4, x, 11, WHITE)
    elif pattern == 'door':
        rect(px, 3, 2, 12, 13, IRON); rect(px, 7, 2, 8, 13, accent)
    elif pattern == 'antenna':
        rect(px, 7, 5, 8, 13, IRON); setp(px, 7, 3, accent); setp(px, 8, 4, accent)
        rect(px, 5, 11, 10, 12, IRON)
    elif pattern == 'table':
        rect(px, 2, 6, 13, 11, IRON); rect(px, 4, 3, 11, 7, BLUE)
        setp(px, 6, 5, WHITE); setp(px, 9, 4, GOLD)
    elif pattern == 'ore':
        for x, y in [(4,4),(9,5),(6,10),(11,11),(7,7)]: setp(px, x, y, WHITE)
    elif pattern == 'regolith':
        for y in range(3, 13, 3):
            for x in range(3, 13, 3): setp(px, x, y, LIGHT)
    elif pattern == 'rover':
        rect(px, 2, 6, 13, 9, WHITE); setp(px, 4, 11, DARK); setp(px, 11, 11, DARK)
        rect(px, 5, 4, 10, 6, CYAN)
    elif pattern == 'portal':
        for r in (5, 6):
            for a in range(20): setp(px, 7+int(r*(a*3.14159/10)), 7+int(r*(a*3.14159/10)), PURPLE)
        setp(px, 7, 7, WHITE)
    elif pattern == 'ingot':
        rect(px, 3, 6, 12, 10, accent); rect(px, 4, 5, 11, 6, WHITE)
    elif pattern == 'bottle':
        rect(px, 5, 4, 10, 12, ORANGE); rect(px, 6, 2, 9, 4, IRON)
    elif pattern == 'suit':
        rect(px, 4, 4, 11, 12, WHITE); rect(px, 5, 2, 10, 5, CYAN)
        setp(px, 6, 6, DARK); setp(px, 9, 6, DARK)
    elif pattern == 'chart':
        rect(px, 3, 3, 12, 12, WHITE)
        for x in (5, 8, 11): setp(px, x, 6, BLUE)
        setp(px, 7, 9, GOLD)
    else:
        rect(px, 4, 4, 11, 11, IRON)
    rect(px, 0, 0, 15, 0, IRON); rect(px, 0, 15, 15, 15, STEEL)
    return px

# textures
tdir = f"{assets}/textures/block"
n = 0
for i, (name, (a, p)) in enumerate(BLOCKS.items()):
    png(f"{tdir}/{name}.png", tex(a, p, i)); n += 1
for i, (name, (a, p)) in enumerate(ITEMS.items()):
    png(f"{tdir}/{name}.png", tex(a, p, i+30)); n += 1
print(f"textures: {n}")

# models (blockstates + block model + item model)
for name in BLOCKS:
    os.makedirs(f"{assets}/blockstates", exist_ok=True)
    os.makedirs(f"{assets}/models/block", exist_ok=True)
    os.makedirs(f"{assets}/models/item", exist_ok=True)
    json.dump({"variants": {"": {"model": f"starcoretech:block/{name}"}}},
              open(f"{assets}/blockstates/{name}.json", "w"), indent=2)
    json.dump({"parent": "minecraft:block/cube_all", "textures": {"all": f"starcoretech:block/{name}"}},
              open(f"{assets}/models/block/{name}.json", "w"), indent=2)
    json.dump({"parent": f"starcoretech:block/{name}"},
              open(f"{assets}/models/item/{name}.json", "w"), indent=2)
for name in ITEMS:
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"starcoretech:block/{name}"}},
              open(f"{assets}/models/item/{name}.json", "w"), indent=2)
print(f"models: {len(BLOCKS)} blockstates + {len(BLOCKS)+len(ITEMS)} item models")

# recipes (shaped-ish shapeless for simplicity)
os.makedirs(data, exist_ok=True)
for name in BLOCKS:
    obj = {"type": "minecraft:crafting_shapeless",
           "ingredients": [{"item": "minecraft:iron_ingot"}, {"item": "minecraft:redstone"}],
           "result": {"item": f"starcoretech:{name}"}}
    json.dump(obj, open(f"{data}/{name}.json", "w"), indent=2)
for name in ITEMS:
    obj = {"type": "minecraft:crafting_shapeless",
           "ingredients": [{"item": "starcoretech:lunar_regolith" if name != 'rocket_fuel' else 'minecraft:coal'}, {"item": "minecraft:stick"}],
           "result": {"item": f"starcoretech:{name}"}}
    json.dump(obj, open(f"{data}/{name}.json", "w"), indent=2)
print(f"recipes: {len(BLOCKS)+len(ITEMS)}")

# lang
zh = {}; en = {}
zh_names = {
 'rocket_pad':'火箭发射台','oxygen_generator':'氧气发生器','space_station_core':'空间站核心',
 'deep_space_radar':'深空雷达','lunar_extractor':'月球提取器','rocket_body':'火箭箭体',
 'rocket_fin':'火箭尾翼','rocket_engine':'火箭引擎','rocket_nose':'火箭头锥','launch_tower':'发射塔',
 'fuel_tank':'燃料箱','fuel_refinery':'燃料精炼机','space_station_hull':'空间站舱壁',
 'space_station_window':'空间站舷窗','solar_panel':'太阳能板','gravity_generator':'重力发生器',
 'airlock_door':'气闸舱门','docking_port':'对接端口','satellite_dish':'卫星天线','signal_relay':'信号中转器',
 'quantum_antenna':'量子天线','star_map_table':'星图桌','lunar_ore':'月球矿石',
 'lunar_regolith':'月壤','moonstone_block':'月石方块','lunar_iron_ore':'月球铁矿',
 'lunar_rover':'月球车','cargo_rocket':'货运火箭','space_elevator_base':'太空电梯基座',
 'teleport_gate':'传送门','vacuum_sealant':'真空密封剂','moonstone_ingot':'月石锭',
 'lunar_iron_ingot':'月球铁锭','rocket_fuel':'火箭燃料','spacesuit':'太空服','star_chart':'星图',
}
for k, cn in zh_names.items():
    zh[f'block.starcoretech.{k}'] = cn; zh[f'item.starcoretech.{k}'] = cn
    en[f'block.starcoretech.{k}'] = k.replace('_',' ').title()
    en[f'item.starcoretech.{k}'] = k.replace('_',' ').title()
for lang, data_map in [('zh_cn', zh), ('en_us', en)]:
    p = f"{assets}/lang/{lang}.json"
    d = json.load(open(p, encoding='utf-8')); d.update(data_map)
    json.dump(d, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
    open(p, 'a').write('\n')
print(f"lang: {len(zh_names)} names x2")
