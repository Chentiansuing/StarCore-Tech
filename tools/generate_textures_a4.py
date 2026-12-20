#!/usr/bin/env python3
"""Alpha 4 textures - multiblock/arms/vehicles. Pure stdlib PNG writer."""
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
STEEL=(96,104,112,255); COPPER=(184,112,64,255); GOLD=(220,180,72,255)
RED=(190,56,52,255); GREEN=(72,176,88,255); BLUE=(64,132,196,255)
CYAN=(80,208,216,255); DARK=(35,38,44,255); YELLOW=(230,200,60,255)
ORANGE=(220,120,40,255); WHITE=(240,240,240,255)

def factory_core():
    px=blank(*DARK); rect(px,1,1,14,14,STEEL)
    for x,y in [(3,3),(12,3),(3,12),(12,12)]: rect(px,x-1,y-1,x+1,y+1,GOLD)
    rect(px,5,5,10,10,CYAN); rect(px,6,6,9,9,WHITE)
    rect(px,7,2,8,13,BLUE); rect(px,2,7,13,8,BLUE)
    return px

def factory_casing():
    px=blank(*STEEL)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%4==0: setp(px,x,y,IRON_DK)
    rect(px,0,0,15,1,IRON_LT); rect(px,0,14,15,15,IRON_DK)
    rect(px,0,0,1,15,IRON_LT); rect(px,14,0,15,15,IRON_DK)
    for x,y in [(3,3),(12,3),(3,12),(12,12)]: setp(px,x,y,GOLD)
    return px

def robotic_arm():
    px=blank(*(0,0,0,0))
    rect(px,7,2,8,7,IRON_LT)      # vertical arm
    rect(px,2,7,13,8,IRON)        # horizontal
    rect(px,3,5,5,10,STEEL)       # claw left
    rect(px,10,5,12,10,STEEL)     # claw right
    rect(px,7,7,8,8,CYAN)         # joint
    setp(px,4,7,GOLD); setp(px,11,7,GOLD)
    return px

def vehicle_chassis():
    px=blank(*DARK); rect(px,1,4,14,11,IRON_DK)
    rect(px,2,5,13,10,STEEL)
    for cx in (4,11):
        for y in range(SIZE):
            for x in range(SIZE):
                dx,dy=x-cx,y-9; r=dx*dx+dy*dy
                if 4<r<12: setp(px,x,y,IRON_LT)
    rect(px,6,5,9,8,BLUE)
    return px

def auto_builder():
    px=blank(*STEEL); rect(px,2,2,13,13,DARK)
    rect(px,4,4,11,8,GOLD)        # blueprint
    rect(px,5,5,10,7,(60,110,140,255))
    rect(px,6,10,9,13,IRON_LT)    # nozzle
    setp(px,7,11,CYAN); setp(px,8,11,CYAN)
    return px

def processor(accent, glyph):
    px=blank(*STEEL)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%5==0: setp(px,x,y,IRON_DK)
    rect(px,1,1,14,14,DARK); rect(px,2,2,13,13,accent)
    if glyph=='crush':
        rect(px,4,5,11,7,IRON_LT); rect(px,4,9,11,11,IRON_LT)
        for x in (5,8,11): setp(px,x,8,WHITE)
    elif glyph=='refine':
        rect(px,5,4,10,11,ORANGE); rect(px,6,5,9,9,YELLOW)
    else:
        for x,y in [(5,5),(10,5),(5,10),(10,10),(7,7)]: setp(px,x,y,WHITE)
    rect(px,0,0,15,0,IRON_LT); rect(px,0,15,15,15,IRON_DK)
    return px

TEXTURES={
 'factory_core':factory_core,'factory_casing':factory_casing,
 'robotic_arm':robotic_arm,'vehicle_chassis':vehicle_chassis,
 'auto_builder':auto_builder,
 'crusher_mk2':lambda:processor((128,128,128,255),'crush'),
 'refinery':lambda:processor(RED,'refine'),
 'assembler_mk2':lambda:processor(CYAN,'assemble'),
}
def main():
    import sys
    root=sys.argv[1] if len(sys.argv)>1 else "."
    n=0
    for v in ('fabric-1.20.1',):
        d=os.path.join(root,v,'src/main/resources/assets/starcoretech/textures/block')
        for name,gen in TEXTURES.items(): png(os.path.join(d,name+'.png'),gen()); n+=1
    print(f"Generated {n} Alpha4 textures ({len(TEXTURES)} x 2)")
if __name__=='__main__': main()
