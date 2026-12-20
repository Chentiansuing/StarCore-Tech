#!/usr/bin/env python3
"""build473b resources: 32 logistics/rail blocks, single version."""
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

DARK=(24,22,20,255); RED=(205,55,50,255); ORANGE=(230,135,45,255)
GOLD=(235,195,75,255); CYAN=(70,210,225,255); BLUE=(60,110,220,255)
LIME=(120,215,95,255); PURPLE=(150,70,195,255); MAGENTA=(205,80,175,255)
GRAY=(110,116,124,255); STEEL=(160,166,174,255); WHITE=(240,242,246,255)
BROWN=(120,75,40,255); LIGHTBLUE=(130,190,240,255)

NAMES={
 'cargo_station':'货运站','cargo_dispatcher':'货运调度器','logistics_sorter':'智能分拣机',
 'rail_booster_adv':'高级加速轨道','rail_loader':'自动装货轨道','rail_unloader':'自动卸货轨道',
 'logistics_hub':'物流枢纽','freight_controller':'货运控制器','rail_scale':'称重轨道',
 'logistics_monitor':'物流监视器','rail_junction':'轨道道岔','rail_brake':'制动轨道',
 'rail_signal':'轨道信号机','rail_switch':'轨道转辙器','rail_buffer':'轨道缓冲器',
 'rail_powered':'动力轨道','rail_detector':'探测轨道','rail_scale_part':'称重轨段',
 'cargo_terminal':'货运终端','cargo_loader':'货运装载机','cargo_unloader':'货运卸载机',
 'cargo_router':'货物路由器','logistics_conveyor_adv':'高级传送带','logistics_merger':'智能合流器',
 'logistics_elevator':'垂直升降机','logistics_bridge':'物流桥','dispatch_terminal':'调度终端',
 'route_sign':'路线标牌','loading_dock':'装载平台','unloading_dock':'卸载平台',
 'minecart_chest_adv':'高级运输矿车','minecart_tank':'罐式矿车','minecart_hopper':'漏斗矿车',
}
ACC={
 'cargo_station':BLUE,'cargo_dispatcher':PURPLE,'logistics_sorter':MAGENTA,'rail_booster_adv':GOLD,
 'rail_loader':ORANGE,'rail_unloader':LIME,'logistics_hub':CYAN,'freight_controller':BLUE,
 'rail_scale':STEEL,'logistics_monitor':CYAN,'rail_junction':STEEL,'rail_brake':RED,
 'rail_signal':LIME,'rail_switch':ORANGE,'rail_buffer':GRAY,'rail_powered':GOLD,
 'rail_detector':CYAN,'rail_scale_part':LIGHTBLUE,'cargo_terminal':BLUE,'cargo_loader':ORANGE,
 'cargo_unloader':LIME,'cargo_router':PURPLE,'logistics_conveyor_adv':GRAY,'logistics_merger':RED,
 'logistics_elevator':LIGHTBLUE,'logistics_bridge':STEEL,'dispatch_terminal':CYAN,'route_sign':GOLD,
 'loading_dock':GOLD,'unloading_dock':LIME,'minecart_chest_adv':BROWN,'minecart_tank':BLUE,
 'minecart_hopper':GRAY,
}
PAT={
 'cargo_station':'station','cargo_dispatcher':'signal','logistics_sorter':'sort','rail_booster_adv':'chevron',
 'rail_loader':'arrow','rail_unloader':'arrow','logistics_hub':'hub','freight_controller':'signal',
 'rail_scale':'scale','logistics_monitor':'screen','rail_junction':'rail','rail_brake':'rail',
 'rail_signal':'signal','rail_switch':'rail','rail_buffer':'rail','rail_powered':'rail',
 'rail_detector':'rail','rail_scale_part':'scale','cargo_terminal':'station','cargo_loader':'arrow',
 'cargo_unloader':'arrow','cargo_router':'sort','logistics_conveyor_adv':'belt','logistics_merger':'sort',
 'logistics_elevator':'belt','logistics_bridge':'rail','dispatch_terminal':'screen','route_sign':'sign',
 'loading_dock':'station','unloading_dock':'station','minecart_chest_adv':'cart','minecart_tank':'cart',
 'minecart_hopper':'cart',
}

def tex(a,p,i):
    px=blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if (x+y)%4==0: sp(px,x,y,(34,32,30,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,(60,56,52,255))
    rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,(60,56,52,255))
    if p=='station':
        rect(px,2,3,13,12,DARK); rect(px,3,4,12,11,a)
        for y in (6,9): rect(px,4,y,11,y,BROWN)
    elif p=='signal':
        rect(px,5,2,10,13,STEEL)
        sp(px,7,4,LIME); sp(px,7,7,GOLD); sp(px,7,10,RED)
    elif p=='sort':
        for x in (3,7,11): rect(px,x,3,x+1,12,a)
        rect(px,2,7,13,8,WHITE)
    elif p=='chevron':
        rect(px,2,7,13,8,a)
        for k in range(3): rect(px,4+k*3,5+k//2,5+k*3,10-k//2,WHITE)
    elif p=='arrow':
        rect(px,3,7,12,8,a)
        for k in range(4): sp(px,10-k//2,7-k,WHITE); sp(px,10-k//2,7+k,WHITE)
    elif p=='hub':
        sp(px,7,7,WHITE)
        for r in (3,5):
            for k in range(12):
                ang=k*3.14159/6; sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
    elif p=='scale':
        rect(px,2,2,13,13,DARK); rect(px,3,3,12,9,a)
        rect(px,5,10,10,12,STEEL); sp(px,7,6,WHITE)
    elif p=='screen':
        rect(px,2,2,13,13,DARK); rect(px,3,3,12,11,a)
        for y in (5,8): rect(px,4,y,11,y,DARK)
        rect(px,5,12,10,13,STEEL)
    elif p=='rail':
        rect(px,2,7,13,8,a); rect(px,3,6,4,9,STEEL); rect(px,11,6,12,9,STEEL)
        if i%3==0: rect(px,7,4,8,11,WHITE)
    elif p=='belt':
        rect(px,2,6,13,9,a)
        for x in (3,7,11): rect(px,x,7,x+1,8,WHITE)
    elif p=='sign':
        rect(px,2,3,13,12,a); rect(px,3,4,12,11,DARK)
        for y in (6,9): rect(px,4,y,11,y,WHITE)
    elif p=='cart':
        rect(px,2,4,13,11,a); rect(px,3,5,12,10,DARK)
        rect(px,2,12,4,13,STEEL); rect(px,11,12,13,13,STEEL)
    return px

for i,(name,cn) in enumerate(NAMES.items()):
    png(f"{tdir}/{name}.png",tex(ACC[name],PAT[name],i))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{assets}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{assets}/models/block/{name}.json","w"),indent=2)
    json.dump({"parent":f"starcoretech:block/{name}"},open(f"{assets}/models/item/{name}.json","w"),indent=2)
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:iron_ingot"},{"item":"minecraft:redstone"}],"result":{"item":f"starcoretech:{name}"}},open(f"{data}/{name}.json","w"),indent=2)
zh={f'block.starcoretech.{k}':cn for k,cn in NAMES.items()}; zh.update({f'item.starcoretech.{k}':cn for k,cn in NAMES.items()})
en={f'block.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES}; en.update({f'item.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES})
for lang,dm in [('zh_cn',zh),('en_us',en)]:
    p=f"{assets}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8')); d.update(dm)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"473b resources: {len(NAMES)} blocks")
