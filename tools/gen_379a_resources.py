#!/usr/bin/env python3
"""build379a resources: 32 network blocks + 3 storage cell items, single version."""
import os, struct, zlib, json, sys, math
root = sys.argv[1] if len(sys.argv) > 1 else "."
assets = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"
data = f"{root}/fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
tdir = f"{assets}/textures/block"
SIZE = 16

def png(path, px):
    raw = b""
    for y in range(SIZE): raw += b"\x00" + b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def ch(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    out = b"\x89PNG\r\n\x1a\n"+ch(b"IHDR",struct.pack(">IIBBBBB",SIZE,SIZE,8,6,0,0,0))+ch(b"IDAT",zlib.compress(raw,9))+ch(b"IEND",b"")
    os.makedirs(os.path.dirname(path),exist_ok=True); open(path,"wb").write(out)

def blank(c): return [c]*(SIZE*SIZE)
def sp(px,x,y,c):
    if 0<=x<SIZE and 0<=y<SIZE: px[y*SIZE+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): sp(px,x,y,c)

DARK=(20,18,32,255); PURPLE=(140,70,200,255); CYAN=(70,210,225,255)
BLUE=(60,110,220,255); MAGENTA=(205,80,175,255); LIME=(120,215,95,255)
GOLD=(235,195,75,255); GRAY=(110,116,128,255); STEEL=(155,160,172,255)
WHITE=(240,240,250,255); ORANGE=(230,135,45,255); RED=(205,55,55,255)

NAMES={
 'net_storage_core':'网络存储核心','storage_drive':'存储驱动器','net_controller':'网络控制器',
 'net_craft_core':'自动合成核心','crafting_processor':'合成处理器','net_item_interface':'网络物品接口',
 'net_pattern_encoder':'模式编码器','net_channel_router':'频道路由器','net_terminal':'网络终端',
 'net_energy_cell':'网络能量单元','item_storage_bus':'物品存储总线','fluid_storage_bus':'流体存储总线',
 'net_cable_adv':'网络线缆','net_wireless_access':'无线接入点','net_relay':'网络中继器',
 'net_fluid_interface':'网络流体接口','net_item_export':'物品导出总线','net_item_import':'物品导入总线',
 'net_level_emitter':'等级发射器','net_security_terminal':'安全终端','net_crafting_terminal':'合成终端',
 'net_drive_bay':'驱动器仓','net_pattern_access':'模式访问终端','crafting_unit':'合成单元',
 'pattern_provider':'模式提供器','crafting_monitor':'合成监视器','crafting_accelerator':'合成加速器',
 'storage_monitor':'存储监视器','net_wireless_bridge':'无线网桥','network_node':'网络节点',
 'net_pattern_storage':'模式存储','net_cable_junction':'线缆节点',
 'storage_cell_4k':'4K存储单元','storage_cell_16k':'16K存储单元','storage_cell_64k':'64K存储单元',
}
ACC={
 'net_storage_core':CYAN,'storage_drive':GRAY,'net_controller':PURPLE,'net_craft_core':MAGENTA,
 'crafting_processor':BLUE,'net_item_interface':LIME,'net_pattern_encoder':PURPLE,
 'net_channel_router':BLUE,'net_terminal':CYAN,'net_energy_cell':GOLD,
 'item_storage_bus':CYAN,'fluid_storage_bus':BLUE,'net_cable_adv':PURPLE,'net_wireless_access':CYAN,
 'net_relay':STEEL,'net_fluid_interface':BLUE,'net_item_export':ORANGE,'net_item_import':LIME,
 'net_level_emitter':GOLD,'net_security_terminal':RED,'net_crafting_terminal':MAGENTA,
 'net_drive_bay':GRAY,'net_pattern_access':PURPLE,'crafting_unit':BLUE,'pattern_provider':PURPLE,
 'crafting_monitor':CYAN,'crafting_accelerator':GOLD,'storage_monitor':LIME,'net_wireless_bridge':CYAN,
 'network_node':STEEL,'net_pattern_storage':PURPLE,'net_cable_junction':PURPLE,
 'storage_cell_4k':CYAN,'storage_cell_16k':BLUE,'storage_cell_64k':PURPLE,
}
PAT={
 'net_storage_core':'core','storage_drive':'drive','net_controller':'core','net_craft_core':'gear',
 'crafting_processor':'chip','net_item_interface':'port','net_pattern_encoder':'chip',
 'net_channel_router':'node','net_terminal':'screen','net_energy_cell':'cell',
 'item_storage_bus':'bus','fluid_storage_bus':'bus','net_cable_adv':'cable','net_wireless_access':'signal',
 'net_relay':'node','net_fluid_interface':'port','net_item_export':'arrow','net_item_import':'arrow',
 'net_level_emitter':'bars','net_security_terminal':'screen','net_crafting_terminal':'screen',
 'net_drive_bay':'drive','net_pattern_access':'chip','crafting_unit':'gear','pattern_provider':'chip',
 'crafting_monitor':'screen','crafting_accelerator':'gear','storage_monitor':'bars','net_wireless_bridge':'signal',
 'network_node':'node','net_pattern_storage':'drive','net_cable_junction':'node',
 'storage_cell_4k':'cell','storage_cell_16k':'cell','storage_cell_64k':'cell',
}

def tex(a,p,i):
    px=blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if (x+y)%3==0: sp(px,x,y,(32,28,48,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,(45,42,60,255))
    rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,(45,42,60,255))
    if p=='core':
        for r in (3,5):
            for k in range(20):
                ang=k*3.14159/10; sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
        rect(px,5,5,10,10,DARK); sp(px,7,7,WHITE)
    elif p=='drive':
        rect(px,2,2,13,13,DARK)
        for j in range(3): rect(px,3,3+j*4,12,5+j*4,a)
        sp(px,11,4,LIME); sp(px,11,8,LIME)
    elif p=='gear':
        for k in range(8):
            ang=k*3.14159/4; sp(px,7+int(5*math.cos(ang)),7+int(5*math.sin(ang)),STEEL)
        rect(px,5,5,10,10,a); sp(px,7,7,DARK)
    elif p=='chip':
        rect(px,3,3,12,12,a); rect(px,5,5,10,10,DARK)
        for x in (6,9): sp(px,x,7,WHITE)
        for y in (4,11):
            for x in (5,7,9): sp(px,x,y,STEEL)
    elif p=='port':
        rect(px,3,3,12,12,DARK); rect(px,5,5,10,10,a); rect(px,6,6,9,9,DARK)
    elif p=='node':
        sp(px,7,7,WHITE)
        for r in (3,5):
            for k in range(8):
                ang=k*3.14159/4; sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
    elif p=='screen':
        rect(px,2,2,13,13,DARK); rect(px,3,3,12,11,a)
        for y in (5,8): rect(px,4,y,11,y,DARK)
        rect(px,5,12,10,13,STEEL)
    elif p=='cell':
        rect(px,4,2,11,13,STEEL); rect(px,5,4,10,11,a)
        for y in (5,7,9): rect(px,6,y,9,y,WHITE)
    elif p=='bus':
        rect(px,2,7,13,8,a)
        for x in (3,7,11): rect(px,x,6,x+1,9,WHITE)
    elif p=='cable':
        rect(px,7,2,8,13,a); rect(px,2,7,13,8,a); sp(px,7,7,WHITE)
    elif p=='signal':
        sp(px,7,9,WHITE)
        for r in (3,5):
            for k in range(10):
                ang=k*3.14159/5; sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
    elif p=='arrow':
        for y in range(4,12): sp(px,5,y,a)
        for k in range(5): rect(px,6+k//2,7-k,6+k//2,7+k,a)
    elif p=='bars':
        for i in range(4): rect(px,3+i*3,4,4+i*3,11,a if i<2 else DARK)
    return px

blocks={k:v for k,v in NAMES.items() if not k.startswith('storage_cell')}
items={k:v for k,v in NAMES.items() if k.startswith('storage_cell')}
for i,(name,cn) in enumerate(NAMES.items()):
    png(f"{tdir}/{name}.png",tex(ACC[name],PAT[name],i))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{assets}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{assets}/models/block/{name}.json","w"),indent=2)
    if name in items:
        json.dump({"parent":"minecraft:item/generated","textures":{"layer0":f"starcoretech:block/{name}"}},open(f"{assets}/models/item/{name}.json","w"),indent=2)
    else:
        json.dump({"parent":f"starcoretech:block/{name}"},open(f"{assets}/models/item/{name}.json","w"),indent=2)
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:redstone"},{"item":"minecraft:ender_pearl"}],"result":{"item":f"starcoretech:{name}"}},open(f"{data}/{name}.json","w"),indent=2)
zh={f'block.starcoretech.{k}':cn for k,cn in NAMES.items()}; zh.update({f'item.starcoretech.{k}':cn for k,cn in NAMES.items()})
en={f'block.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES}; en.update({f'item.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES})
for lang,dm in [('zh_cn',zh),('en_us',en)]:
    p=f"{assets}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8')); d.update(dm)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"379a resources: {len(NAMES)} entries ({len(blocks)} blocks + {len(items)} items)")
