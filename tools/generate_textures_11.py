#!/usr/bin/env python3
"""1.1 Alpha 1 textures: smart farming + robotics."""
import os,struct,zlib
SIZE=16
def png(path,px):
    raw=b""
    for y in range(SIZE): raw+=b"\x00"+b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def chunk(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    out=b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",struct.pack(">IIBBBBB",SIZE,SIZE,8,6,0,0,0))+chunk(b"IDAT",zlib.compress(raw,9))+chunk(b"IEND",b"")
    os.makedirs(os.path.dirname(path),exist_ok=True); open(path,"wb").write(out)
def blank(c): return [c]*(SIZE*SIZE)
def setp(px,x,y,c):
    if 0<=x<SIZE and 0<=y<SIZE: px[y*SIZE+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): setp(px,x,y,c)
STEEL=(96,104,112,255); IRON=(168,174,180,255); DARK=(35,38,44,255)
GREEN=(72,176,88,255); LIME=(140,200,80,255); BLUE=(64,132,196,255)
CYAN=(80,208,216,255); GOLD=(220,180,72,255); PURPLE=(140,80,200,255)
WHITE=(240,240,240,255); RED=(190,56,52,255); BROWN=(120,76,40,255)
YELLOW=(230,200,60,255); GRAY=(120,126,132,255)

def tex(accent,pattern,i):
    px=blank(DARK)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%4==0: setp(px,x,y,STEEL)
    rect(px,1,1,14,14,accent)
    if pattern=='farm':
        rect(px,3,11,12,13,BROWN)
        for x in (5,8,11): rect(px,x,4,x,10,LIME)
    elif pattern=='robot':
        rect(px,6,3,9,8,IRON); rect(px,3,9,12,11,accent)
        setp(px,3,10,GOLD); setp(px,12,10,GOLD)
    elif pattern=='ai':
        for r in (3,5):
            for a in range(12):
                setp(px,7+int(r*(a*3.14159/6)),7+int(r*(a*3.14159/6)),WHITE if r==5 else accent)
        setp(px,7,7,RED)
    elif pattern=='drone':
        rect(px,2,7,13,8,IRON); rect(px,7,2,8,13,IRON)
        for x,y in [(2,2),(13,2),(2,13),(13,13)]: setp(px,x,y,accent)
    elif pattern=='glass':
        for y in range(2,14):
            for x in range(2,14):
                if (x+y)%3==0: setp(px,x,y,WHITE)
    elif pattern=='crop':
        rect(px,4,4,11,11,LIME)
        for x in (5,7,9): setp(px,x,6,accent)
    else:
        rect(px,4,4,11,11,IRON); rect(px,5,5,10,10,accent)
    rect(px,0,0,15,0,IRON); rect(px,0,15,15,15,STEEL)
    return px

BLOCKS={
 'smart_farm':(GREEN,'farm'),'ai_core':(CYAN,'ai'),'drone_pad':(BLUE,'drone'),
 'hydroponics_bed':(GREEN,'crop'),'irrigation_sprinkler':(BLUE,'drone'),'greenhouse_glass':(CYAN,'glass'),
 'compost_tumbler':(BROWN,'crop'),'biogas_generator':(LIME,'ai'),'mushroom_farm':(PURPLE,'crop'),
 'apiary':(YELLOW,'farm'),'seed_analyzer':(GREEN,'ai'),'crop_scanner':(CYAN,'ai'),
 'fertilizer_mixer':(BROWN,'robot'),'auto_planter':(GREEN,'farm'),'harvester_mk2':(GOLD,'robot'),
 'robot_platform':(GRAY,'robot'),'robot_arm_mk3':(BLUE,'robot'),'robot_charger':(YELLOW,'ai'),
 'robot_programmer':(PURPLE,'ai'),'sensor_array':(CYAN,'drone'),'servo_motor':(GRAY,'robot'),
 'hydraulic_piston':(IRON,'robot'),'ai_server':(BLUE,'ai'),'drone_launcher':(LIGHT_BLUE if (LIGHT_BLUE:=(140,190,240,255)) else BLUE,'drone'),
 'robot_storage':(GRAY,'robot'),'signal_tower':(RED,'drone'),'maintenance_bay':(IRON,'robot'),
}
def main():
    import sys
    root=sys.argv[1] if len(sys.argv)>1 else "."
    n=0
    for v in ('fabric-1.20.1',):
        d=os.path.join(root,v,'src/main/resources/assets/starcoretech/textures/block')
        for i,(name,(a,p)) in enumerate(BLOCKS.items()): png(os.path.join(d,name+'.png'),tex(a,p,i)); n+=1
    print(f"Generated {n} 1.1 textures ({len(BLOCKS)} x 2)")
if __name__=='__main__': main()
