#!/usr/bin/env python3
"""1.3 Pre-Alpha 1 build 11a resources."""
import json, os, struct, zlib, sys, math
root = sys.argv[1] if len(sys.argv) > 1 else "."
AST = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = f"{root}/fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
S=16
def png(path,px):
    raw=b""
    for y in range(S): raw += b"\x00"+b"".join(bytes(px[y*S+x]) for x in range(S))
    def ch(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    out=b"\x89PNG\r\n\x1a\n"+ch(b"IHDR",struct.pack(">IIBBBBB",S,S,8,6,0,0,0))+ch(b"IDAT",zlib.compress(raw,9))+ch(b"IEND",b"")
    os.makedirs(os.path.dirname(path),exist_ok=True); open(path,"wb").write(out)
def blank(c): return [c]*(S*S)
def sp(px,x,y,c):
    if 0<=x<S and 0<=y<S: px[y*S+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): sp(px,x,y,c)
DARK=(20,18,32,255); STEEL=(150,156,170,255); WHITE=(240,242,248,255)
BLUE=(60,120,225,255); CYAN=(70,210,225,255); GREEN=(80,195,100,255)
ORANGE=(230,135,45,255); MAGENTA=(200,80,190,255); GRAY=(110,116,128,255); SGRAY=(70,74,86,255)
def tex(acc,pat,i):
    px=blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if (x+y)%4==0: sp(px,x,y,(33,30,46,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,SGRAY); rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,SGRAY)
    if pat=='shaft':
        rect(px,6,1,9,14,acc); rect(px,7,2,8,13,STEEL)
        for y in (3,8,13): rect(px,5,y,10,y,STEEL)
    elif pat=='screen':
        rect(px,2,2,13,13,DARK); rect(px,3,3,12,11,acc)
        for y in (5,8): rect(px,4,y,11,y,DARK)
        rect(px,5,12,10,13,STEEL)
    elif pat=='lens':
        for r in (3,5,7):
            for k in range(20):
                a=k*math.pi/10
                sp(px,8+int(r*math.cos(a)),8+int(r*math.sin(a)),acc if k%2==0 else WHITE)
        rect(px,7,7,9,9,WHITE)
    elif pat=='chip':
        rect(px,4,4,11,11,acc); rect(px,6,6,9,9,DARK)
        for x in (3,12):
            for y in range(5,11,2): rect(px,x,y,x,y+1,WHITE)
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
    elif pat=='frame':
        rect(px,2,2,13,13,acc); rect(px,4,4,11,11,DARK)
        for x in (3,12):
            for y in (3,12): sp(px,x,y,WHITE)
    elif pat=='disc':
        for r in (2,4,6):
            for k in range(24):
                a=k*math.pi/12
                sp(px,8+int(r*math.cos(a)),8+int(r*math.sin(a)),acc)
        sp(px,8,8,WHITE)
    return px
BLOCKS=[
    ("pa1x_drive_shaft","传动杆",STEEL,'shaft'),
    ("pa1x_step_recorder","步骤记录器",CYAN,'screen'),
    ("pa1x_camera","摄像机",GRAY,'lens'),
    ("pa1x_mid_case","中级机箱",BLUE,'frame'),
    ("pa1x_game_console","游戏机",MAGENTA,'screen'),
    ("pa1x_assembly_machine_tool","组装机床",ORANGE,'gear'),
    ("pa1x_assembler","组装机器",CYAN,'frame'),
    ("pa1x_transistor","晶体管",GREEN,'chip'),
    ("pa1x_transistor_array","晶体管阵列",GREEN,'chip'),
    ("pa1x_optical_disc","光盘",CYAN,'disc'),
    ("pa1x_servo_gear","伺服齿轮",STEEL,'gear'),
    ("pa1x_precision_circuit","精密电路板",CYAN,'chip'),
    ("pa1x_lens_pack","镜头组",BLUE,'lens'),
]
EN={n:n.replace('pa1x_','').replace('_',' ').title() for n,_,_,_ in BLOCKS}
CN={n:cn for n,cn,_,_ in BLOCKS}
for i,(name,cn,acc,pat) in enumerate(BLOCKS):
    png(f"{AST}/textures/block/{name}.png",tex(acc,pat,i))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{AST}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{AST}/models/block/{name}.json","w"),indent=2)
    json.dump({"parent":f"starcoretech:block/{name}"},open(f"{AST}/models/item/{name}.json","w"),indent=2)
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:iron_ingot"},{"item":"minecraft:redstone"}],"result":{"item":f"starcoretech:{name}"}},open(f"{DATA}/{name}.json","w"),indent=2)
for lang in ['zh_cn','en_us','de_de','es_es','fr_fr','ja_jp','ko_kr','ru_ru']:
    p=f"{AST}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8'))
    for name,cn,acc,pat in BLOCKS:
        label=CN[name] if lang=='zh_cn' else EN[name]
        d.setdefault(f'block.starcoretech.{name}',label); d.setdefault(f'item.starcoretech.{name}',label)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"prealpha1 11a resources: {len(BLOCKS)} blocks, 8 langs")
