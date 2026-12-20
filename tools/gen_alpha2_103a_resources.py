#!/usr/bin/env python3
"""Alpha2 build51a resources: 32 computing blocks."""
import os, struct, zlib, json, sys, math
root = sys.argv[1] if len(sys.argv) > 1 else "."
assets = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"
data = f"{root}/fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
tdir = f"{assets}/textures/block"
SIZE = 16

def png(path, px):
    raw = b""
    for y in range(SIZE):
        raw += b"\x00" + b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def ch(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    out = b"\x89PNG\r\n\x1a\n"+ch(b"IHDR",struct.pack(">IIBBBBB",SIZE,SIZE,8,6,0,0,0))+ch(b"IDAT",zlib.compress(raw,9))+ch(b"IEND",b"")
    os.makedirs(os.path.dirname(path),exist_ok=True)
    open(path,"wb").write(out)

def blank(c): return [c]*(SIZE*SIZE)
def sp(px,x,y,c):
    if 0<=x<SIZE and 0<=y<SIZE: px[y*SIZE+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): sp(px,x,y,c)

DARK=(20,18,32,255); BROWN=(120,75,40,255); RED=(210,55,50,255); ORANGE=(230,135,45,255)
GOLD=(235,195,75,255); CYAN=(75,215,230,255); BLUE=(60,115,225,255)
LIME=(125,220,100,255); PURPLE=(155,75,205,255); MAGENTA=(210,85,180,255)
GRAY=(110,116,128,255); STEEL=(160,166,180,255); WHITE=(240,242,248,255)
GREEN=(70,190,110,255); LIGHTBLUE=(135,195,245,255); BLACK=(18,18,24,255)

NAMES={
 'quantum_storage_core':'量子存储核心','quantum_drive':'量子驱动器','quantum_entangler':'量子纠缠器',
 'void_compressor':'虚空压缩机','singularity_core':'奇点核心','spatial_anchor':'空间锚点',
 'matter_compressor':'物质压缩机','dimensional_silo':'维度筒仓','phase_regulator':'相位调节器',
 'quantum_terminal':'量子终端','quantum_cell_1m':'1M量子单元','quantum_cell_4m':'4M量子单元',
 'quantum_cell_16m':'16M量子单元','quantum_relay':'量子中继','quantum_interface':'量子接口',
 'quantum_lock':'量子锁','void_storage':'虚空存储仓','void_extractor_mk2':'虚空提取器MK2',
 'compression_chamber':'压缩室','compression_matrix':'压缩矩阵','dense_block':'致密方块',
 'compression_field':'压缩力场','matter_decompressor':'物质解压机','matter_scanner':'物质扫描仪',
 'singularity_containment':'奇点约束场','singularity_generator':'奇点发电机','spatial_storage':'空间存储器',
 'spatial_locker':'空间锁定器','infinite_chest':'无限箱','infinite_tank':'无限罐',
 'phase_shift_core':'相移核心','phase_storage':'相位存储','mainframe_core':'主机核心',
}
ACC={k:[CYAN,BLUE,MAGENTA,BLACK,PURPLE,CYAN,ORANGE,BLUE,MAGENTA,CYAN,
        CYAN,BLUE,PURPLE,MAGENTA,LIGHTBLUE,CYAN,BLACK,GRAY,GRAY,STEEL,GRAY,
        CYAN,ORANGE,LIME,BLACK,PURPLE,CYAN,BLUE,BROWN,BLUE,MAGENTA,PURPLE,GRAY][i] for i,k in enumerate(NAMES)}
PAT={
 'quantum_storage_core':'core','quantum_drive':'drive','quantum_entangler':'brain',
 'void_compressor':'core','singularity_core':'quantum','spatial_anchor':'signal',
 'matter_compressor':'core','dimensional_silo':'drive','phase_regulator':'wave','quantum_terminal':'screen',
 'quantum_cell_1m':'cell','quantum_cell_4m':'cell','quantum_cell_16m':'cell','quantum_relay':'signal',
 'quantum_interface':'chip','quantum_lock':'core','void_storage':'drive','void_extractor_mk2':'core',
 'compression_chamber':'frame','compression_matrix':'chip','dense_block':'frame','compression_field':'wave',
 'matter_decompressor':'core','matter_scanner':'eye','singularity_containment':'frame',
 'singularity_generator':'quantum','spatial_storage':'drive','spatial_locker':'core',
 'infinite_chest':'drive','infinite_tank':'cell','phase_shift_core':'quantum','phase_storage':'cell',
 'mainframe_core':'core',
}

def tex(a,p,i):
    px=blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if (x+y)%4==0: sp(px,x,y,(33,30,46,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,(60,56,70,255))
    rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,(60,56,70,255))
    if p=='core':
        for r in (3,5):
            for k in range(20):
                ang=k*3.14159/10
                sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
        rect(px,5,5,10,10,DARK); sp(px,7,7,WHITE)
    elif p=='chip':
        rect(px,3,3,12,12,a); rect(px,5,5,10,10,DARK)
        for x in (6,9): sp(px,x,7,WHITE)
        for y in (4,11):
            for x in (5,7,9): sp(px,x,y,STEEL)
    elif p=='gpu':
        rect(px,2,3,13,12,a); rect(px,3,4,12,11,DARK)
        for x in (4,7,10): rect(px,x,5,x+1,10,a)
        rect(px,3,12,12,13,STEEL)
    elif p=='cell':
        rect(px,4,2,11,13,STEEL); rect(px,5,4,10,11,a)
        for y in (5,7,9): rect(px,6,y,9,y,WHITE)
    elif p=='screen':
        rect(px,2,2,13,13,DARK); rect(px,3,3,12,11,a)
        for y in (5,8): rect(px,4,y,11,y,DARK)
        rect(px,5,12,10,13,STEEL)
    elif p=='brain':
        for k in range(10):
            ang=k*3.14159/5
            sp(px,6+int(3*math.cos(ang)),6+int(3*math.sin(ang)),a)
            sp(px,10+int(3*math.cos(ang)),10+int(3*math.sin(ang)),a)
        rect(px,5,5,11,11,DARK); sp(px,7,7,WHITE); sp(px,10,10,WHITE)
    elif p=='quantum':
        for r in (2,4,6):
            for k in range(24):
                ang=k*3.14159/12
                sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a if k%2==0 else BLUE)
        sp(px,7,7,WHITE)
    elif p=='bus':
        rect(px,2,7,13,8,a)
        for x in (3,7,11): rect(px,x,6,x+1,9,WHITE)
    elif p=='wave':
        for x in range(2,14): sp(px,x,7+int(3*math.sin(x*0.8)),a)
        rect(px,2,7,13,7,DARK)
    elif p=='card':
        rect(px,3,2,12,13,a); rect(px,4,3,11,9,DARK)
        for x in (5,7,9): rect(px,x,11,x,12,WHITE)
    elif p=='drive':
        rect(px,2,3,13,12,DARK); rect(px,3,4,12,11,a)
        rect(px,10,5,11,6,WHITE)
    elif p=='board':
        rect(px,2,2,13,13,a)
        for y in (4,7,10): rect(px,3,y,12,y,DARK)
        for x in (5,9): sp(px,x,12,WHITE)
    elif p=='arm':
        rect(px,3,7,9,8,STEEL); rect(px,9,5,10,10,a); rect(px,5,3,7,5,a)
        sp(px,3,7,WHITE)
    elif p=='signal':
        sp(px,7,9,WHITE)
        for r in (3,5):
            for k in range(10):
                ang=k*3.14159/5
                sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
    elif p=='eye':
        rect(px,2,4,13,11,DARK); rect(px,4,5,11,10,a); sp(px,7,7,WHITE)
    elif p=='bars':
        for i in range(4): rect(px,3+i*3,4,4+i*3,11,a if i<2 else DARK)
    elif p=='frame':
        rect(px,2,2,13,13,a); rect(px,4,4,11,11,DARK)
        for x in (3,12):
            for y in (3,12): sp(px,x,y,STEEL)
    return px

for i,(name,cn) in enumerate(NAMES.items()):
    png(f"{tdir}/{name}.png",tex(ACC[name],PAT[name],i))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{assets}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{assets}/models/block/{name}.json","w"),indent=2)
    json.dump({"parent":f"starcoretech:block/{name}"},open(f"{assets}/models/item/{name}.json","w"),indent=2)
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:redstone"},{"item":"minecraft:ender_pearl"}],"result":{"item":f"starcoretech:{name}"}},open(f"{data}/{name}.json","w"),indent=2)
zh={f'block.starcoretech.{k}':cn for k,cn in NAMES.items()}; zh.update({f'item.starcoretech.{k}':cn for k,cn in NAMES.items()})
en={f'block.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES}; en.update({f'item.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES})
for lang,dm in [('zh_cn',zh),('en_us',en)]:
    p=f"{assets}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8')); d.update(dm)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"103a resources: {len(NAMES)} blocks")
