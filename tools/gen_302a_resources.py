#!/usr/bin/env python3
"""build302a: 32 chemical blocks + 4 items resources (single version 1.20.1)."""
import os, struct, zlib, json, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
assets=f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"
data=f"{root}/fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
tdir=f"{assets}/textures/block"
SZ=16
def png(path,px):
    raw=b""
    for y in range(SZ): raw+=b"\x00"+b"".join(bytes(px[y*SZ+x]) for x in range(SZ))
    def ch(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    os.makedirs(os.path.dirname(path),exist_ok=True)
    open(path,"wb").write(b"\x89PNG\r\n\x1a\n"+ch(b"IHDR",struct.pack(">IIBBBBB",SZ,SZ,8,6,0,0,0))+ch(b"IDAT",zlib.compress(raw,9))+ch(b"IEND",b""))
def blank(c): return [c]*(SZ*SZ)
def sp(px,x,y,c):
    if 0<=x<SZ and 0<=y<SZ: px[y*SZ+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): sp(px,x,y,c)

DARK=(28,30,36,255); STEEL=(160,166,174,255); WALL=(64,68,74,255)
BROWN=(120,80,50,255); CYAN=(70,200,215,255); GREEN=(80,180,100,255)
YELLOW=(236,200,80,255); LBLUE=(140,200,240,255); BLUE=(52,110,210,255)
PURPLE=(150,70,195,255); RED=(200,60,50,255); ORANGE=(230,140,50,255)
WHITE=(240,242,246,255); LIGHT=(200,206,212,255); DGRAY=(48,52,58,255)

BLOCKS={
 'ore_washer':(BROWN,'washer'),'ore_sifter':(LIGHT,'sieve'),'ore_enricher_mk2':(YELLOW,'enricher'),
 'crystallizer':(CYAN,'crystal'),'solution_tank':(CYAN,'tank'),'chemical_reactor':(GREEN,'reactor'),
 'distillation_tower':(LBLUE,'tower'),'fluid_mixer':(BLUE,'mixer'),'gas_liquefier':(PURPLE,'gas'),
 'purification_column_adv':(WHITE,'column'),
 'processing_frame':(STEEL,'frame'),'reaction_vessel':(STEEL,'vessel'),'catalyst_bed':(GREEN,'catalyst'),
 'filter_media':(LIGHT,'filter'),'slurry_pipe':(BROWN,'pipe'),'brine_tank':(CYAN,'tank'),
 'crystal_grower':(LBLUE,'crystal'),'ore_chute':(GRAY if (GRAY:=(110,116,124,255)) else STEEL,'chute'),
 'concentrate_block':(YELLOW,'block'),'chemical_pipe_adv':(PURPLE,'pipe'),
 'sealed_valve':(RED,'valve'),'pressure_gauge_adv':(LIME_C if (LIME_C:=(120,210,90,255)) else GREEN,'gauge'),
 'industrial_sieve':(LIGHT,'sieve'),'leaching_vat':(GREEN,'vat'),'electrolyzer':(BLUE,'electro'),
 'smelter_core':(ORANGE,'smelter'),'slag_block':(DGRAY,'block'),'purified_ingot_block':(LBLUE,'block'),
}
ITEMS={
 'ore_concentrate':(YELLOW,'powder'),'crystal_shard':(CYAN,'shard'),
 'chemical_catalyst':(GREEN,'catalyst'),'purified_ingot':(LBLUE,'ingot'),
}
ZH={
 'ore_washer':'洗矿机','ore_sifter':'振动筛','ore_enricher_mk2':'矿石富集机MK2','crystallizer':'结晶器',
 'solution_tank':'溶液槽','chemical_reactor':'化学反应釜','distillation_tower':'蒸馏塔',
 'fluid_mixer':'流体混合器','gas_liquefier':'气体液化器','purification_column_adv':'净化塔ADV',
 'processing_frame':'加工框架','reaction_vessel':'反应容器','catalyst_bed':'催化剂床','filter_media':'过滤介质',
 'slurry_pipe':'矿浆管道','brine_tank':'卤水储罐','crystal_grower':'晶体生长器','ore_chute':'矿石溜槽',
 'concentrate_block':'精矿方块','chemical_pipe_adv':'化工管道','sealed_valve':'密封阀',
 'pressure_gauge_adv':'压力表ADV','industrial_sieve':'工业筛网','leaching_vat':'浸出槽',
 'electrolyzer':'电解槽','smelter_core':'冶炼核心','slag_block':'矿渣方块','purified_ingot_block':'提纯锭块',
 'ore_concentrate':'精矿粉','crystal_shard':'晶体碎片','chemical_catalyst':'化学催化剂','purified_ingot':'提纯锭',
}
import math
def tex(a,p):
    px=blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if x%4==0 or y%4==0: sp(px,x,y,WALL)
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,WALL)
    rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,WALL)
    if p in ('washer','sieve','mixer','reactor','enricher','tower','column','gas','crystal','electro','vat','smelter'):
        # 机器通用：外壳 + 圆形视窗
        rect(px,2,2,13,13,a); rect(px,4,4,11,11,DARK)
        for k in range(16):
            ang=k*math.pi/8; sp(px,7+int(3*math.cos(ang)),7+int(3*math.sin(ang)),a)
        sp(px,7,7,WHITE)
        if p=='washer': rect(px,4,12,11,13,BROWN)
        if p=='sieve':
            for x in (5,7,9,11): sp(px,x,5,WHITE)
        if p=='mixer':
            rect(px,6,3,6,11,BLUE); rect(px,9,3,9,11,CYAN)
        if p=='tower' or p=='column':
            for y in (3,6,9,12): rect(px,3,y,12,y,WHITE)
        if p=='gas':
            for x in (4,7,10): sp(px,x,3,PURPLE)
        if p=='smelter': rect(px,5,11,10,13,ORANGE)
    elif p=='tank':
        rect(px,3,1,12,14,STEEL); rect(px,4,3,11,13,a); rect(px,4,3,11,5,WHITE)
    elif p in ('frame','vessel'):
        rect(px,2,2,13,13,a)
        for x in (2,13): rect(px,x,2,x,13,DARK)
        rect(px,4,4,11,11,DARK)
    elif p=='catalyst' or p=='filter':
        for y in range(2,14,3):
            for x in range(2,14,3): rect(px,x,y,x+1,y+1,a)
    elif p=='pipe':
        rect(px,2,6,13,9,a); rect(px,6,2,9,13,a); sp(px,7,7,DARK)
    elif p=='valve':
        rect(px,2,7,13,8,a); rect(px,6,3,9,12,STEEL); sp(px,7,7,WHITE)
    elif p=='gauge':
        rect(px,2,2,13,13,DGRAY)
        for k in range(12):
            ang=k*math.pi/6; sp(px,7+int(5*math.cos(ang)),7+int(5*math.sin(ang)),a)
        rect(px,7,4,7,7,WHITE)
    elif p=='chute':
        rect(px,3,2,12,5,a); rect(px,4,6,11,9,DARK); rect(px,5,10,10,13,a)
    elif p=='block':
        rect(px,2,2,13,13,a); rect(px,3,3,6,6,WHITE); rect(px,9,9,12,12,WHITE)
    elif p=='powder':
        for x,y in [(4,5),(7,4),(10,6),(5,9),(8,10),(11,9)]:
            rect(px,x,y,x+1,y+1,a)
    elif p=='shard':
        for y in range(3,13):
            w=2 if y<6 or y>10 else 4
            rect(px,7-w,y,7+w,y,a)
        sp(px,7,4,WHITE)
    elif p=='ingot':
        rect(px,3,6,12,10,a); rect(px,4,5,11,6,WHITE)
    return px

allmap={**BLOCKS,**ITEMS}
for i,(name,(a,p)) in enumerate(allmap.items()):
    png(f"{tdir}/{name}.png",tex(a,p))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{assets}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{assets}/models/block/{name}.json","w"),indent=2)
    json.dump({"parent":f"starcoretech:block/{name}"},open(f"{assets}/models/item/{name}.json","w"),indent=2)
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:iron_ingot"},{"item":"minecraft:redstone"}],"result":{"item":f"starcoretech:{name}"}},open(f"{data}/{name}.json","w"),indent=2)
for lang in ('zh_cn','en_us'):
    dm={}
    for k,cn in ZH.items():
        dm[f'block.starcoretech.{k}']=cn if lang=='zh_cn' else k.replace('_',' ').title()
        dm[f'item.starcoretech.{k}']=cn if lang=='zh_cn' else k.replace('_',' ').title()
    p=f"{assets}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8')); d.update(dm)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"302a resources: {len(BLOCKS)} blocks + {len(ITEMS)} items")
