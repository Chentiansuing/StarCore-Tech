#!/usr/bin/env python3
"""1.3 Prototype 1 — generate resources for greenstone + p13 blocks."""
import json, os, struct, zlib, sys, math

root = sys.argv[1] if len(sys.argv) > 1 else "."
AST = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = f"{root}/fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
SIZE = 16

def png(path, px):
    raw = b""
    for y in range(SIZE):
        raw += b"\x00" + b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def ch(t, d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    out = b"\x89PNG\r\n\x1a\n"+ch(b"IHDR",struct.pack(">IIBBBBB",SIZE,SIZE,8,6,0,0,0))+ch(b"IDAT",zlib.compress(raw,9))+ch(b"IEND",b"")
    os.makedirs(os.path.dirname(path),exist_ok=True)
    open(path,"wb").write(out)

def blank(c): return [c]*(SIZE*SIZE)
def sp(px,x,y,c):
    if 0<=x<SIZE and 0<=y<SIZE: px[y*SIZE+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): sp(px,x,y,c)

DARK=(20,18,32,255); STEEL=(150,156,170,255); WHITE=(240,242,248,255)
GREEN=(60,200,90,255); EMERALD=(30,230,140,255); LGREEN=(120,240,150,255)
ORANGE=(235,130,40,255); RED=(220,60,50,255); BLUE=(60,120,225,255)
CYAN=(70,210,225,255); GRAY=(110,116,128,255); SGRAY=(70,74,86,255)
GOLD=(235,195,75,255); PURPLE=(160,85,205,255)

def tex(acc, pat, i):
    px = blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if (x+y)%4==0: sp(px,x,y,(33,30,46,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,SGRAY)
    rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,SGRAY)
    if pat=='wire':
        rect(px,7,0,8,15,acc); rect(px,0,7,15,8,acc)
        for p in [(7,7),(7,8),(8,7),(8,8)]: sp(px,p[0],p[1],WHITE)
    elif pat=='torch':
        rect(px,7,6,8,14,STEEL); rect(px,5,2,10,6,acc); sp(px,7,3,WHITE); sp(px,8,4,WHITE)
    elif pat=='gear':
        for k in range(12):
            a=k*math.pi/6
            sp(px,8+int(7*math.cos(a)),8+int(7*math.sin(a)),acc)
            sp(px,8+int(6*math.cos(a)),8+int(6*math.sin(a)),acc)
        for r in (3,5):
            for k in range(20):
                a=k*math.pi/10
                sp(px,8+int(r*math.cos(a)),8+int(r*math.sin(a)),acc)
        sp(px,8,8,WHITE)
    elif pat=='screen':
        rect(px,2,2,13,13,DARK); rect(px,3,3,12,11,acc)
        for y in (5,8): rect(px,4,y,11,y,DARK)
        rect(px,5,12,10,13,STEEL)
    elif pat=='probe':
        sp(px,8,8,WHITE)
        for r in (3,5,7):
            for k in range(16):
                a=k*math.pi/8
                sp(px,8+int(r*math.cos(a)),8+int(r*math.sin(a)),acc if k%2==0 else STEEL)
    elif pat=='chip':
        rect(px,4,4,11,11,acc); rect(px,6,6,9,9,DARK)
        for x in (3,12):
            for y in range(5,11,2): rect(px,x,y,x,y+1,WHITE)
    elif pat=='frame':
        rect(px,2,2,13,13,acc); rect(px,4,4,11,11,DARK)
        for x in (3,12):
            for y in (3,12): sp(px,x,y,WHITE)
    elif pat=='ingot':
        rect(px,3,5,12,11,acc); rect(px,4,4,11,4,WHITE); rect(px,4,12,11,12,SGRAY)
    elif pat=='dust':
        for y in range(4,12):
            for x in range(4,12):
                if (x*3+y*7+i)%4 != 0: sp(px,x,y,acc)
    elif pat=='arm':
        rect(px,2,2,6,6,acc); rect(px,6,6,10,10,STEEL)
        rect(px,10,10,13,13,acc); sp(px,12,12,WHITE)
    elif pat=='belt':
        rect(px,0,5,15,10,SGRAY)
        for x in range(1,15,3): rect(px,x,6,x+1,9,acc)
    return px

# (id, cn, accent, pattern)
BLOCKS = [
    # greenstone
    ("greenstone_torch","绿石火把",EMERALD,'torch'),
    ("greenstone_wire","绿石线",GREEN,'wire'),
    ("greenstone_repeater","绿石中继器",LGREEN,'chip'),
    ("greenstone_comparator","绿石比较器",EMERALD,'chip'),
    ("greenstone_piston","绿石活塞",GREEN,'frame'),
    ("greenstone_lamp","绿石灯",LGREEN,'probe'),
    ("greenstone_plate","绿石压力板",GREEN,'gear'),
    ("greenstone_dust","绿石粉",LGREEN,'dust'),
    ("greenstone_ingot","绿石锭",EMERALD,'ingot'),
    ("greenstone_block","绿石块",GREEN,'frame'),
    # p13
    ("heat_torch","热度火把",ORANGE,'torch'),
    ("altimeter","海拔计",CYAN,'screen'),
    ("thermometer","温度计",RED,'probe'),
    ("drone","无人机",CYAN,'gear'),
    ("robot","机器人",GRAY,'frame'),
    ("p13_gearbox","传动盒",STEEL,'gear'),
    ("screen","屏幕",BLUE,'screen'),
    ("p13_conveyor","传送带",GRAY,'belt'),
    ("suction_arm","吸附式机械臂",CYAN,'arm'),
    ("heat_core","热能核心",ORANGE,'chip'),
    ("p13_sensor_array","传感器阵列",CYAN,'probe'),
    ("p13_servo_motor","伺服马达",STEEL,'gear'),
]

for i,(name,cn,acc,pat) in enumerate(BLOCKS):
    png(f"{AST}/textures/block/{name}.png", tex(acc,pat,i))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{AST}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{AST}/models/block/{name}.json","w"),indent=2)
    json.dump({"parent":f"starcoretech:block/{name}"},open(f"{AST}/models/item/{name}.json","w"),indent=2)
    # 绿石系用绿石锭合成，p13 用铁锭合成
    ingredient = "starcoretech:greenstone_ingot" if name.startswith("greenstone") else "minecraft:iron_ingot"
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":ingredient},{"item":"minecraft:redstone" if name.startswith("greenstone") else "minecraft:gold_ingot"}],"result":{"item":f"starcoretech:{name}","count":1}},open(f"{DATA}/{name}.json","w"),indent=2)

# 特殊：绿石粉→绿石锭、绿石块→9粉 的合成（覆盖上面的 shapeless）
json.dump({"type":"minecraft:crafting_shaped","pattern":"III","key":{"I":{"item":"starcoretech:greenstone_dust"}},"result":{"item":"starcoretech:greenstone_ingot"}},open(f"{DATA}/greenstone_ingot.json","w"),indent=2)

EN = {
 'greenstone_torch':'Greenstone Torch','greenstone_wire':'Greenstone Wire','greenstone_repeater':'Greenstone Repeater',
 'greenstone_comparator':'Greenstone Comparator','greenstone_piston':'Greenstone Piston','greenstone_lamp':'Greenstone Lamp',
 'greenstone_plate':'Greenstone Pressure Plate','greenstone_dust':'Greenstone Dust','greenstone_ingot':'Greenstone Ingot',
 'greenstone_block':'Greenstone Block','heat_torch':'Heat Torch','altimeter':'Altimeter','thermometer':'Thermometer',
 'drone':'Drone','robot':'Robot','p13_gearbox':'Gearbox','screen':'Screen','p13_conveyor':'Conveyor',
 'suction_arm':'Suction Arm','heat_core':'Heat Core','p13_sensor_array':'Sensor Array','p13_servo_motor':'Servo Motor',
}
CN = {n:cn for n,cn,_,_ in BLOCKS}
for lang in ['zh_cn','en_us','de_de','es_es','fr_fr','ja_jp','ko_kr','ru_ru']:
    p=f"{AST}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8'))
    for name,cn,acc,pat in BLOCKS:
        label = CN[name] if lang=='zh_cn' else EN[name]
        d.setdefault(f'block.starcoretech.{name}',label)
        d.setdefault(f'item.starcoretech.{name}',label)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"1.3-p1 resources: {len(BLOCKS)} blocks, 8 langs")
