#!/usr/bin/env python3
"""1.3 Prototype 2 — resources for greenstone logic + quantum blocks."""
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
GREEN=(60,200,90,255); EMER=(30,230,140,255); PURPLE=(160,85,205,255)
MAGENTA=(215,90,200,255); BLUE=(60,120,225,255); CYAN=(70,210,225,255); GRAY=(110,116,128,255); SGRAY=(70,74,86,255)
def tex(acc,pat,i):
    px=blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if (x+y)%4==0: sp(px,x,y,(33,30,46,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,SGRAY); rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,SGRAY)
    if pat=='gate':
        rect(px,2,2,13,13,acc); rect(px,5,5,10,10,DARK)
        rect(px,7,3,8,12,WHITE); sp(px,4,8,WHITE); sp(px,11,8,WHITE)
    elif pat=='chip':
        rect(px,4,4,11,11,acc); rect(px,6,6,9,9,DARK)
        for x in (3,12):
            for y in range(5,11,2): rect(px,x,y,x,y+1,WHITE)
    elif pat=='core':
        for r in (3,5,7):
            for k in range(24):
                a=k*math.pi/12
                sp(px,8+int(r*math.cos(a)),8+int(r*math.sin(a)),acc if k%2==0 else WHITE)
        rect(px,7,7,9,9,WHITE)
    elif pat=='probe':
        sp(px,8,8,WHITE)
        for r in (3,5,7):
            for k in range(16):
                a=k*math.pi/8
                sp(px,8+int(r*math.cos(a)),8+int(r*math.sin(a)),acc if k%2==0 else STEEL)
    elif pat=='frame':
        rect(px,2,2,13,13,acc); rect(px,4,4,11,11,DARK)
        for x in (3,12):
            for y in (3,12): sp(px,x,y,WHITE)
    elif pat=='ingot':
        rect(px,3,5,12,11,acc); rect(px,4,4,11,4,WHITE); rect(px,4,12,11,12,SGRAY)
    elif pat=='dust':
        for y in range(4,12):
            for x in range(4,12):
                if (x*3+y*7+i)%4!=0: sp(px,x,y,acc)
    return px
BLOCKS=[
    ("greenstone_diode","绿石二极管",GREEN,'gate'),
    ("greenstone_latch","绿石锁存器",EMER,'chip'),
    ("greenstone_splitter","绿石信号分配器",GREEN,'gate'),
    ("greenstone_relay_array","绿石中继阵列",EMER,'chip'),
    ("greenstone_and_gate","绿石与门",GREEN,'gate'),
    ("greenstone_or_gate","绿石或门",EMER,'gate'),
    ("quantum_core","量子核心",PURPLE,'core'),
    ("q13_quantum_processor","量子处理器",MAGENTA,'chip'),
    ("entanglement_generator","纠缠对生成器",BLUE,'core'),
    ("q13_matter_compressor","物质压缩器",GRAY,'frame'),
    ("quantum_scanner","量子隧道扫描仪",CYAN,'probe'),
    ("q13_quantum_storage","量子存储阵列",PURPLE,'frame'),
    ("quantum_dust","量子粉",PURPLE,'dust'),
    ("quantum_ingot","量子锭",MAGENTA,'ingot'),
    ("quantum_lens","量子透镜",CYAN,'probe'),
]
EN={n:(n.replace('_',' ').title()) for n,_,_,_ in BLOCKS}
CN={n:cn for n,cn,_,_ in BLOCKS}
for i,(name,cn,acc,pat) in enumerate(BLOCKS):
    png(f"{AST}/textures/block/{name}.png",tex(acc,pat,i))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{AST}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{AST}/models/block/{name}.json","w"),indent=2)
    json.dump({"parent":f"starcoretech:block/{name}"},open(f"{AST}/models/item/{name}.json","w"),indent=2)
    ing="starcoretech:greenstone_ingot" if name.startswith("greenstone") else ("starcoretech:quantum_ingot" if name.startswith("quantum") else "minecraft:iron_ingot")
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":ing},{"item":"minecraft:redstone" if name.startswith("greenstone") else "minecraft:gold_ingot"}],"result":{"item":f"starcoretech:{name}"}},open(f"{DATA}/{name}.json","w"),indent=2)
for lang in ['zh_cn','en_us','de_de','es_es','fr_fr','ja_jp','ko_kr','ru_ru']:
    p=f"{AST}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8'))
    for name,cn,acc,pat in BLOCKS:
        label=CN[name] if lang=='zh_cn' else EN[name]
        d.setdefault(f'block.starcoretech.{name}',label); d.setdefault(f'item.starcoretech.{name}',label)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"13-p2 resources: {len(BLOCKS)} blocks, 8 langs")
