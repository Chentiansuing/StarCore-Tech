#!/usr/bin/env python3
"""Alpha 2 textures for StarCore Tech. Pure stdlib PNG writer."""
import os, struct, zlib, math

SIZE=16
def png(path,px):
    raw=b""
    for y in range(SIZE):
        raw+=b"\x00"+b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def chunk(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    hdr=struct.pack(">IIBBBBB",SIZE,SIZE,8,6,0,0,0)
    out=b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",hdr)+chunk(b"IDAT",zlib.compress(raw,9))+chunk(b"IEND",b"")
    os.makedirs(os.path.dirname(path),exist_ok=True)
    open(path,"wb").write(out)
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
ORANGE=(220,120,40,255); WHITE=(240,240,240,255); PURPLE=(140,80,200,255)

def computer():
    px=blank(*DARK); rect(px,1,1,14,14,STEEL); rect(px,2,2,13,13,(20,26,34,255))
    rect(px,3,3,12,10,(40,90,70,255))  # screen green
    rect(px,4,4,10,5,GREEN); rect(px,4,7,11,8,CYAN); rect(px,4,10,8,11,YELLOW)
    rect(px,3,11,12,12,IRON_DK); rect(px,6,13,9,14,IRON_LT)  # keyboard/stand
    return px

def network_core():
    px=blank(*DARK); rect(px,2,2,13,13,STEEL)
    for x,y in [(7,7),(3,3),(11,3),(3,11),(11,11)]:
        for dx,dy in [(-1,0),(1,0),(0,-1),(0,1)]: setp(px,x+dx,y+dy,CYAN)
        setp(px,x,y,WHITE)
    # connections
    rect(px,7,3,7,11,BLUE); rect(px,3,7,11,7,BLUE)
    return px

def network_cable():
    px=blank(*(0,0,0,0))
    rect(px,6,0,9,15,IRON_DK); rect(px,0,6,15,9,IRON_DK)
    rect(px,7,0,8,15,CYAN); rect(px,0,7,15,8,CYAN)
    rect(px,6,6,9,9,BLUE)
    return px

def energy_wire():
    px=blank(*(0,0,0,0))
    rect(px,6,0,9,15,COPPER); rect(px,0,6,15,9,COPPER)
    rect(px,7,0,8,15,YELLOW); rect(px,0,7,15,8,YELLOW)
    rect(px,6,6,9,9,GOLD)
    return px

def energy_distributor():
    px=blank(*STEEL); rect(px,1,1,14,14,DARK)
    rect(px,6,6,9,9,GOLD)
    for d in [(6,2),(6,12),(2,6),(12,6)]: setp(px,*d,YELLOW)
    rect(px,3,3,5,5,ORANGE); rect(px,10,3,12,5,ORANGE)
    rect(px,3,10,5,12,ORANGE); rect(px,10,10,12,12,ORANGE)
    return px

def fluid_pipe():
    px=blank(*(0,0,0,0))
    rect(px,5,0,10,15,IRON_DK); rect(px,0,5,15,10,IRON_DK)
    rect(px,6,0,9,15,IRON); rect(px,0,6,15,9,IRON)
    rect(px,7,0,8,15,BLUE); rect(px,0,7,15,8,BLUE)
    return px

def fluid_pump():
    px=blank(*STEEL); rect(px,2,2,13,13,IRON_DK)
    rect(px,4,4,11,11,BLUE)
    for a in range(4):
        x=7+int(3*math.cos(a*math.pi/2)); y=7+int(3*math.sin(a*math.pi/2)); setp(px,x,y,WHITE)
    rect(px,6,6,9,9,CYAN)
    return px

def fluid_valve():
    px=blank(*IRON_DK); rect(px,3,3,12,12,STEEL)
    rect(px,5,5,10,10,BLUE)
    rect(px,7,2,8,13,GOLD); rect(px,2,7,13,8,GOLD)  # cross handle
    return px

def machine_frame():
    px=blank(*IRON_DK)
    rect(px,0,0,15,1,IRON_LT); rect(px,0,14,15,15,IRON_LT)
    rect(px,0,0,1,15,IRON_LT); rect(px,14,0,15,15,IRON_LT)
    for x,y in [(2,2),(13,2),(2,13),(13,13)]: setp(px,x,y,GOLD)
    rect(px,4,4,11,11,(50,54,60,255))
    return px

def machine_core():
    px=blank(*DARK); rect(px,1,1,14,14,IRON_DK)
    for x in range(2,14):
        for y in range(2,14):
            if (x+y)%3==0: setp(px,x,y,IRON)
    rect(px,5,5,10,10,CYAN); rect(px,6,6,9,9,WHITE)
    for x,y in [(2,2),(13,2),(2,13),(13,13)]: setp(px,x,y,GOLD)
    return px

def conveyor_v2():
    px=blank(*IRON_DK); rect(px,0,0,15,15,(55,60,66,255))
    for x in range(1,15,4): rect(px,x,2,x,13,IRON_LT)  # rollers
    rect(px,2,6,13,9,ORANGE); rect(px,3,7,12,8,YELLOW)  # chevrons
    rect(px,0,0,15,1,IRON); rect(px,0,14,15,15,IRON)
    return px

def item_splitter():
    px=blank(*STEEL); rect(px,1,1,14,14,DARK)
    rect(px,6,6,9,9,GOLD)
    for y in (2,4,11,13): rect(px,3, y,12,y,IRON_LT)
    rect(px,7,2,8,13,ORANGE)  # split arrow
    return px

def item_merger():
    px=blank(*STEEL); rect(px,1,1,14,14,DARK)
    rect(px,6,6,9,9,GREEN)
    for y in (2,4,11,13): rect(px,3,y,12,y,IRON_LT)
    rect(px,2,7,13,8,CYAN)
    return px

def network_terminal():
    px=blank(*DARK); rect(px,2,2,13,13,STEEL)
    rect(px,3,3,12,9,(30,70,110,255))
    rect(px,4,4,11,8,CYAN)
    rect(px,3,10,12,12,IRON_DK); rect(px,5,11,10,11,GREEN)
    setp(px,7,13,CYAN)
    return px

def logic_gate():
    px=blank(*STEEL); rect(px,2,2,13,13,DARK)
    rect(px,3,4,6,11,RED); rect(px,10,4,13,11,BLUE)
    rect(px,7,5,9,10,GOLD)
    setp(px,7,5,YELLOW); setp(px,8,5,YELLOW)
    return px

def sensor():
    px=blank(*STEEL); rect(px,3,3,12,12,DARK)
    for y in range(SIZE):
        for x in range(SIZE):
            dx,dy=x-7.5,y-7.5; r=dx*dx+dy*dy
            if 4<r<20: setp(px,x,y,CYAN)
            elif r<=4: setp(px,x,y,WHITE)
    for cx,cy in [(2,2),(13,2),(2,13),(13,13)]: setp(px,cx,cy,GOLD)
    return px

def charger_station():
    px=blank(*DARK); rect(px,1,1,14,14,STEEL)
    rect(px,3,3,12,12,(30,40,50,255))
    rect(px,5,5,10,10,CYAN); rect(px,6,6,9,9,WHITE)
    rect(px,6,11,9,13,GOLD)  # charging pad
    return px

TEXTURES={
 'computer':computer,'network_core':network_core,'network_cable':network_cable,
 'energy_wire':energy_wire,'energy_distributor':energy_distributor,
 'fluid_pipe':fluid_pipe,'fluid_pump':fluid_pump,'fluid_valve':fluid_valve,
 'machine_frame':machine_frame,'machine_core':machine_core,'conveyor_v2':conveyor_v2,
 'item_splitter':item_splitter,'item_merger':item_merger,'network_terminal':network_terminal,
 'logic_gate':logic_gate,'sensor':sensor,'charger_station':charger_station,
}
def main():
    import sys
    root=sys.argv[1] if len(sys.argv)>1 else "."
    n=0
    for v in ('fabric-1.20.1',):
        d=os.path.join(root,v,'src/main/resources/assets/starcoretech/textures/block')
        for name,gen in TEXTURES.items():
            png(os.path.join(d,name+'.png'),gen()); n+=1
    print(f"Generated {n} Alpha2 textures ({len(TEXTURES)} x 2)")
if __name__=='__main__': main()
