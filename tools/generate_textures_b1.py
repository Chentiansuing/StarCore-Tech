#!/usr/bin/env python3
"""Beta 1 textures for Future-Platform. Pure stdlib PNG writer."""
import os,struct,zlib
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
WHITE=(240,240,240,255); ORANGE=(220,120,40,255)

def themed(accent, pattern):
    px=blank(*STEEL)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%5==0: setp(px,x,y,IRON_DK)
    rect(px,1,1,14,14,DARK); rect(px,2,2,13,13,accent)
    if pattern=='portal':
        for r in (3,5):
            for a in range(12):
                x=7+int(r*__import__('math').cos(a*3.14159/6))
                y=7+int(r*__import__('math').sin(a*3.14159/6))
                setp(px,x,y,WHITE)
        setp(px,7,7,BLUE)
    elif pattern=='upgrade':
        rect(px,4,4,11,11,GOLD); rect(px,6,6,9,9,WHITE)
        rect(px,7,3,8,12,accent)
    elif pattern=='storage':
        for x in (4,7,10):
            for y in (4,7,10): setp(px,x,y,WHITE)
        rect(px,6,6,9,9,PURPLE)
    elif pattern=='energy':
        rect(px,7,2,8,13,YELLOW); rect(px,2,7,13,8,YELLOW)
        rect(px,6,6,9,9,WHITE)
    elif pattern=='circuit':
        for x in (3,6,9,12): rect(px,x,3,x,12,GOLD)
        for y in (5,8,11): rect(px,3,y,12,y,accent)
    elif pattern=='reactor':
        for a in range(8):
            x=7+int(5*__import__('math').cos(a*3.14159/4))
            y=7+int(5*__import__('math').sin(a*3.14159/4))
            setp(px,x,y,GOLD)
        rect(px,5,5,10,10,WHITE)
    elif pattern=='machine':
        rect(px,4,4,11,11,IRON_LT); rect(px,5,5,10,10,accent)
    rect(px,0,0,15,0,IRON_LT); rect(px,0,15,15,15,IRON_DK)
    return px

def portal_frame():
    px=blank(*CYAN)
    rect(px,0,0,15,2,IRON_LT); rect(px,0,13,15,15,IRON_LT)
    rect(px,0,0,2,15,IRON_LT); rect(px,13,0,15,15,IRON_LT)
    for y in range(3,13):
        for x in range(3,13):
            if (x+y)%3==0: setp(px,x,y,BLUE)
    return px

def upgrade_card(color, mark):
    px=blank(*DARK); rect(px,2,2,13,13,STEEL); rect(px,3,3,12,12,color)
    if mark=='speed':
        rect(px,5,5,10,6,WHITE); rect(px,8,6,11,9,WHITE); rect(px,5,10,10,11,WHITE)
    elif mark=='energy':
        rect(px,7,3,8,12,YELLOW); rect(px,4,6,11,9,GOLD)
    elif mark=='range':
        for x,y in [(4,4),(11,4),(4,11),(11,11),(7,7)]: setp(px,x,y,WHITE)
    elif mark=='key':
        rect(px,5,4,10,9,GOLD); rect(px,6,6,9,7,DARK)
        rect(px,7,9,8,13,GOLD)
    else: # nanite
        for x,y in [(3,3),(7,3),(11,3),(3,7),(7,7),(11,7),(3,11),(7,11),(11,11)]: setp(px,x,y,CYAN)
    return px

BLOCKS={
 'portal_core':(CYAN,'portal'),'portal_frame':None,'upgrade_station':(GOLD,'upgrade'),
 'quantum_storage':(PURPLE,'storage'),'auto_miner':(IRON_DK,'machine'),
 'matter_converter':(PURPLE,'circuit'),'time_accelerator':(GOLD,'energy'),
 'network_relay':(CYAN,'circuit'),'hologram_projector':(BLUE,'portal'),
 'redstone_programmer':(RED,'circuit'),'fusion_reactor':(CYAN,'reactor'),
 'energy_core_mk3':(GOLD,'energy'),'item_teleporter':(PURPLE,'portal'),
 'industrial_furnace':(ORANGE,'machine'),'cryo_chamber':(BLUE,'storage'),
 'reactor_casing':(IRON,'machine'),'quantum_circuit':(PURPLE,'circuit'),
 'nanite_assembler':(CYAN,'machine'),'data_bank':(BLUE,'storage'),
 'power_junction':(YELLOW,'energy'),'signal_booster':(RED,'energy'),
 'void_extractor':(DARK,'reactor'),'star_forge':(GOLD,'reactor'),
 'gravity_generator':(IRON,'reactor'),
}
ITEMS={'speed_upgrade':(GREEN,'speed'),'energy_upgrade':(YELLOW,'energy'),
       'range_upgrade':(BLUE,'range'),'portal_key':(GOLD,'key'),'nanite':(CYAN,'nanite')}

def main():
    import sys
    root=sys.argv[1] if len(sys.argv)>1 else "."
    n=0
    for v in ('fabric-1.20.1',):
        d=os.path.join(root,v,'src/main/resources/assets/starcoretech/textures/block')
        for name,cfg in BLOCKS.items():
            px=portal_frame() if cfg is None else themed(cfg[0],cfg[1])
            png(os.path.join(d,name+'.png'),px); n+=1
        for name,(color,mark) in ITEMS.items():
            png(os.path.join(d,name+'.png'),upgrade_card(color,mark)); n+=1
    print(f"Generated {n} Beta1 textures ({(len(BLOCKS)+len(ITEMS))} x 2)")
if __name__=='__main__': main()
