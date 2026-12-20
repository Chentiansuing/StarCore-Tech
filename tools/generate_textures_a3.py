#!/usr/bin/env python3
"""Alpha 3 textures - 量大管饱。Pure stdlib PNG writer."""
import os, struct, zlib

SIZE=16
def png(path,px):
    raw=b""
    for y in range(SIZE): raw+=b"\x00"+b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def chunk(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    hdr=struct.pack(">IIBBBBB",SIZE,SIZE,8,6,0,0,0)
    out=b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",hdr)+chunk(b"IDAT",zlib.compress(raw,9))+chunk(b"IEND",b"")
    os.makedirs(os.path.dirname(path),exist_ok=True); open(path,"wb").write(out)
def blank(r=0,g=0,b=0,a=255): return [(r,g,b,a)]*(SIZE*SIZE)
def setp(px,x,y,c):
    if 0<=x<SIZE and 0<=y<SIZE: px[y*SIZE+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): setp(px,x,y,c)

IRON=(120,126,132,255); IRON_LT=(168,174,180,255); IRON_DK=(70,76,82,255)
STEEL=(96,104,112,255); COPPER=(184,112,64,255); GOLD=(220,180,72,255)
RED=(190,56,52,255); GREEN=(72,176,88,255); BLUE=(64,132,196,255)
CYAN=(80,208,216,255); DARK=(35,38,44,255); YELLOW=(230,200,60,255)
ORANGE=(220,120,40,255); WHITE=(240,240,240,255); BROWN=(120,76,40,255)
PURPLE=(140,80,200,255)

def machine(accent, glyph):
    px=blank(*STEEL)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%5==0: setp(px,x,y,IRON_DK)
    rect(px,1,1,14,14,DARK); rect(px,2,2,13,13,(50,54,60,255))
    rect(px,3,3,12,12,accent)
    # glyph mark
    if glyph=='gear':
        for x,y in [(5,5),(10,5),(5,10),(10,10),(7,7)]: setp(px,x,y,WHITE)
    elif glyph=='fire':
        rect(px,6,6,9,11,YELLOW); rect(px,7,8,8,10,ORANGE)
    elif glyph=='arrow':
        rect(px,4,7,11,8,WHITE); rect(px,9,5,11,10,WHITE)
    elif glyph=='grid':
        for x in (5,8,11):
            for y in (5,8,11): setp(px,x,y,WHITE)
    elif glyph=='cross':
        rect(px,7,4,8,11,WHITE); rect(px,4,7,11,8,WHITE)
    else:
        rect(px,5,5,10,10,WHITE)
    rect(px,0,0,15,0,IRON_LT); rect(px,0,15,15,15,IRON_DK)
    return px

def rail(kind):
    px=blank(*(0,0,0,0))
    rect(px,0,4,15,4,IRON_LT); rect(px,0,11,15,11,IRON_LT)  # rails
    for y in range(5,11,2): rect(px,2,y,13,y,BROWN)  # ties
    if kind=='powered': rect(px,6,6,9,9,GOLD)
    elif kind=='detector': rect(px,6,6,9,9,RED)
    elif kind=='booster': rect(px,6,6,9,9,CYAN)
    elif kind=='loader': rect(px,6,6,9,9,GREEN)
    else: rect(px,6,6,9,9,ORANGE)
    return px

def util(accent, mark):
    px=blank(*STEEL); rect(px,2,2,13,13,DARK); rect(px,3,3,12,12,accent)
    if mark=='hole': rect(px,5,5,10,10,DARK); setp(px,7,7,IRON_LT)
    elif mark=='magnet': rect(px,5,4,6,11,WHITE); rect(px,9,4,10,11,RED)
    elif mark=='clock': rect(px,7,4,8,8,WHITE); rect(px,7,7,11,8,WHITE)
    elif mark=='count': rect(px,4,5,11,5,WHITE); rect(px,4,8,11,8,WHITE)
    else: rect(px,6,6,9,9,WHITE)
    return px

def material(base, pattern):
    px=blank(*base)
    if pattern=='solid':
        for y in range(SIZE):
            for x in range(SIZE):
                if (x+y)%4==0: setp(px,x,y,tuple(max(0,c-20) for c in base[:3])+(255,))
    elif pattern=='plate':
        rect(px,2,2,13,13,base); rect(px,2,2,13,2,IRON_LT); rect(px,2,13,13,13,IRON_DK)
    elif pattern=='circuit':
        rect(px,3,3,12,12,(40,90,60,255))
        for x in (4,7,10): rect(px,x,4,x,11,GOLD)
    elif pattern=='gear':
        for x,y in [(4,4),(8,4),(12,4),(4,8),(8,8),(12,8),(4,12),(8,12),(12,12)]: setp(px,x,y,IRON_LT)
    elif pattern=='mesh':
        for y in range(SIZE):
            for x in range(SIZE):
                if x%2==0 or y%2==0: setp(px,x,y,IRON_DK)
    return px

TEXTURES={}
# 12 组合机械
for k,accent,glyph in [
 ('auto_workbench',CYAN,'grid'),('combo_furnace',ORANGE,'fire'),('pulverizer',IRON_LT,'gear'),
 ('compressor',BLUE,'arrow'),('assembler',GREEN,'grid'),('smelter',RED,'fire'),
 ('crafter',PURPLE,'gear'),('recycler',GREEN,'arrow'),('presser',GOLD,'cross'),
 ('cutter',WHITE,'arrow'),('mixer',CYAN,'cross'),('separator',YELLOW,'grid')]:
    TEXTURES[k]=lambda a=accent,g=glyph: machine(a,g)
# 5 工具
for k,accent,mark in [('trash',IRON_DK,'hole'),('collector',GREEN,'hole'),('magnet',RED,'magnet'),('timer',BLUE,'clock'),('counter',YELLOW,'count')]:
    TEXTURES[k]=lambda a=accent,m=mark: util(a,m)
# 5 轨道
for k in ['powered_rail','detector_rail','booster_rail','cart_loader','cart_unloader']:
    TEXTURES[k]=lambda kind=k: rail(kind.split('_')[0])
# 34 功能方块
materials={
 'alloy_furnace':(ORANGE,'fire'),'quarry':(IRON_DK,'gear'),'planter':(GREEN,'solid'),
 'harvester':(YELLOW,'grid'),'water_pump':(BLUE,'cross'),'liquid_tank':(CYAN,'plate'),
 'silo':(BROWN,'plate'),'industrial_light':(YELLOW,'solid'),'reinforced_glass':(CYAN,'mesh'),
 'machine_casing':(STEEL,'plate'),'copper_block':(COPPER,'solid'),'steel_block':(IRON,'solid'),
 'rubber_block':(DARK,'solid'),'circuit_board':(GREEN,'circuit'),'gearbox':(IRON_DK,'gear'),
 'bearing':(IRON_LT,'gear'),'flywheel':(IRON,'gear'),'clutch':(STEEL,'cross'),
 'piston_head':(IRON_LT,'plate'),'drill_bit':(IRON_DK,'gear'),'saw_blade':(IRON_LT,'gear'),
 'crusher_jaw':((128,128,128,255),'gear'),
 'heat_exchanger':(RED,'mesh'),'cooling_fin':(CYAN,'mesh'),'pressure_gauge':(WHITE,'solid'),
 'valve_wheel':(RED,'gear'),'filter_mesh':(STEEL,'mesh'),'intake_fan':((140,190,220,255),'gear'),
 'exhaust_pipe':(IRON_DK,'plate'),'lubricant_tank':(BROWN,'plate'),'redstone_battery':(RED,'plate'),
 'solenoid':(BLUE,'circuit'),'capacitor':(CYAN,'plate'),'transformer':(ORANGE,'circuit'),
 'breaker':((30,30,30,255),'cross'),
}
for k,(base,pat) in materials.items():
    TEXTURES[k]=lambda b=base,p=pat: material(b,p)
# redstone_clock 单独
TEXTURES['redstone_clock']=lambda: util(RED,'clock')

def main():
    import sys
    root=sys.argv[1] if len(sys.argv)>1 else "."
    n=0
    for v in ('fabric-1.20.1',):
        d=os.path.join(root,v,'src/main/resources/assets/starcoretech/textures/block')
        for name,gen in TEXTURES.items(): png(os.path.join(d,name+'.png'),gen()); n+=1
    print(f"Generated {n} Alpha3 textures ({len(TEXTURES)} x 2)")
if __name__=='__main__': main()
