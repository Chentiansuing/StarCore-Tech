#!/usr/bin/env python3
"""Beta 2 textures. Pure stdlib PNG writer."""
import os,struct,zlib,math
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
STEEL=(96,104,112,255); GOLD=(220,180,72,255); RED=(190,56,52,255)
GREEN=(72,176,88,255); BLUE=(64,132,196,255); CYAN=(80,208,216,255)
DARK=(35,38,44,255); YELLOW=(230,200,60,255); PURPLE=(140,80,200,255)
WHITE=(240,240,240,255); ORANGE=(220,120,40,255); BROWN=(120,76,40,255)

def gen(accent,pattern):
    px=blank(*STEEL)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%5==0: setp(px,x,y,IRON_DK)
    rect(px,1,1,14,14,DARK); rect(px,2,2,13,13,accent)
    if pattern=='eco':
        # 同心共振环
        for r in (2,4,6):
            for a in range(16):
                x=7+int(r*math.cos(a*math.pi/8)); y=7+int(r*math.sin(a*math.pi/8))
                setp(px,x,y,WHITE if r==4 else CYAN)
        setp(px,7,7,GOLD)
    elif pattern=='processor':
        rect(px,4,4,11,11,IRON_LT); rect(px,5,5,10,10,accent)
        for x in (5,7,9): setp(px,x,7,WHITE)
        rect(px,3,13,12,13,GOLD)  # upgrade slot
    elif pattern=='dimension':
        for a in range(12):
            x=7+int(6*math.cos(a*math.pi/6)); y=7+int(6*math.sin(a*math.pi/6))
            setp(px,x,y,PURPLE)
        for a in range(8):
            x=7+int(3*math.cos(a*math.pi/4)); y=7+int(3*math.sin(a*math.pi/4))
            setp(px,x,y,WHITE)
        setp(px,7,7,CYAN)
    elif pattern=='crop':
        rect(px,4,11,11,13,BROWN)
        for x in (5,8,11): rect(px,x,5,x,10,GREEN)
    elif pattern=='fluid':
        rect(px,4,3,11,12,accent)
        rect(px,6,5,9,10,WHITE)
    elif pattern=='laser':
        rect(px,7,2,8,13,accent); rect(px,2,7,13,8,accent)
        setp(px,7,7,WHITE); setp(px,8,7,WHITE)
    elif pattern=='robot':
        rect(px,7,3,8,8,IRON_LT); rect(px,4,8,11,10,accent)
        setp(px,4,9,GOLD); setp(px,11,9,GOLD)
    elif pattern=='shield':
        for y in range(2,14):
            for x in range(2,14):
                if x in (2,13) or y in (2,13) or (x+y)%4==0: setp(px,x,y,accent)
        rect(px,6,6,9,9,WHITE)
    elif pattern=='energy':
        rect(px,7,2,8,13,YELLOW); rect(px,2,7,13,8,YELLOW); rect(px,6,6,9,9,WHITE)
    else:
        rect(px,4,4,11,11,IRON_LT); rect(px,5,5,10,10,accent)
    rect(px,0,0,15,0,IRON_LT); rect(px,0,15,15,15,IRON_DK)
    return px

BLOCKS={
 'eco_core':(CYAN,'eco'),'boosted_processor':(GOLD,'processor'),'dimension_anchor':(PURPLE,'dimension'),
 'bio_reactor':(GREEN,'eco'),'crop_tender':(GREEN,'crop'),'auto_harvester':(YELLOW,'crop'),
 'irrigation_pump':(BLUE,'fluid'),'fertilizer_synth':(BROWN,'fluid'),
 'meat_synthesizer':(RED,'fluid'),'ore_enricher':(GOLD,'energy'),'gem_cutter':(CYAN,'laser'),
 'alloy_smelter':(ORANGE,'energy'),'part_assembler':(IRON,'processor'),
 'robot_arm_advanced':(BLUE,'robot'),'conveyor_junction':(ORANGE,'processor'),
 'item_laser':(RED,'laser'),'energy_laser':(CYAN,'laser'),
 'security_terminal':(DARK,'shield'),'redstone_computer':(RED,'processor'),
 'data_server':(BLUE,'processor'),'holo_display':(CYAN,'dimension'),
 'climate_controller':(BLUE,'fluid'),'lightning_rod':(YELLOW,'laser'),
 'radiation_shield':(STEEL,'shield'),'anti_gravity_platform':(PURPLE,'dimension'),
 'portal_resonator':(PURPLE,'eco'),'dimension_stabilizer':(CYAN,'dimension'),
}
def main():
    import sys
    root=sys.argv[1] if len(sys.argv)>1 else "."
    n=0
    for v in ('fabric-1.20.1',):
        d=os.path.join(root,v,'src/main/resources/assets/starcoretech/textures/block')
        for name,(a,p) in BLOCKS.items(): png(os.path.join(d,name+'.png'),gen(a,p)); n+=1
    print(f"Generated {n} Beta2 textures ({len(BLOCKS)} x 2)")
if __name__=='__main__': main()
