#!/usr/bin/env python3
"""1.2 Demo 1 — generate 15 block resources (textures/models/recipes/lang)."""
import json, os, struct, zlib, sys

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
BLUE=(60,120,225,255); CYAN=(70,210,225,255); LBLUE=(135,195,245,255)
GOLD=(235,195,75,255); GRAY=(110,116,128,255); SGRAY=(70,74,86,255)
PURPLE=(155,75,205,255); GREEN=(80,195,100,255); ORANGE=(230,135,45,255)
LIME=(125,220,100,255); RED=(210,55,50,255)

import math
def tex(acc, pat, i):
    px = blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if (x+y)%4==0: sp(px,x,y,(33,30,46,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,SGRAY)
    rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,SGRAY)
    if pat=='motor':
        rect(px,3,3,12,12,acc); rect(px,5,5,10,10,DARK)
        for k in range(12):
            a=k*math.pi/6
            sp(px,7+int(3*math.cos(a)),7+int(3*math.sin(a)),WHITE)
        rect(px,6,1,9,2,STEEL); rect(px,6,13,9,14,STEEL)
    elif pat=='gear':
        for k in range(12):
            a=k*math.pi/6
            sp(px,8+int(7*math.cos(a)),8+int(7*math.sin(a)),acc)
            sp(px,8+int(6*math.cos(a)),8+int(6*math.sin(a)),acc)
        for r in (3,5):
            for k in range(20):
                a=k*math.pi/10
                sp(px,8+int(r*math.cos(a)),8+int(r*math.sin(a)),acc)
        sp(px,8,8,WHITE); rect(px,7,7,9,9,DARK)
    elif pat=='shaft':
        rect(px,6,1,9,14,acc); rect(px,7,2,8,13,STEEL)
        for y in (3,8,13): rect(px,5,y,10,y,WHITE)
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
    return px

NAMES = {
 'demo_factory_core':('智能工厂核心',CYAN,'chip'), 'demo_assembly_machine':('自动装配机',LBLUE,'gear'),
 'demo_quality_scanner':('质量检测站',GREEN,'screen'), 'demo_laser_cutter':('激光切割机',RED,'probe'),
 'demo_cnc_machine':('CNC加工中心',GOLD,'motor'), 'demo_conveyor_hub':('传送枢纽',GRAY,'gear'),
 'demo_robot_arm':('工业机器人臂',ORANGE,'shaft'), 'demo_agv_dispatcher':('AGV调度器',PURPLE,'chip'),
 'demo_predictive_maintenance':('预测性维护',LIME,'screen'), 'demo_central_system':('中央控制系统',(210,85,180,255),'frame'),
 'demo_sensor_node':('传感器节点',CYAN,'probe'), 'demo_servo':('伺服电机',ORANGE,'motor'),
 'demo_precision_bearing':('精密轴承',(160,166,180,255),'gear'), 'demo_control_panel':('控制面板',BLUE,'screen'),
 'demo_power_converter':('电源转换器',GOLD,'chip'),
}
for i,(name,(cn,acc,pat)) in enumerate(NAMES.items()):
    png(f"{AST}/textures/block/{name}.png", tex(acc,pat,i))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{AST}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{AST}/models/block/{name}.json","w"),indent=2)
    json.dump({"parent":f"starcoretech:block/{name}"},open(f"{AST}/models/item/{name}.json","w"),indent=2)
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:redstone"},{"item":"minecraft:iron_ingot"}],"result":{"item":f"starcoretech:{name}"}},open(f"{DATA}/{name}.json","w"),indent=2)

for lang in ['zh_cn','en_us','de_de','es_es','fr_fr','ja_jp','ko_kr','ru_ru']:
    p=f"{AST}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8'))
    for name,(cn,acc,pat) in NAMES.items():
        label = cn if lang=='zh_cn' else name.replace('_',' ').title()
        d.setdefault(f'block.starcoretech.{name}',label)
        d.setdefault(f'item.starcoretech.{name}',label)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"dev1 resources: {len(NAMES)} blocks, 8 langs")
