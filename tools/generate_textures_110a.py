#!/usr/bin/env python3
"""build110a textures: 34 blocks + 5 items, pure stdlib PNG."""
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
YELLOW=(230,200,60,255); GRAY=(120,126,132,255); PINK=(240,150,190,255)

BLOCKS={
 # 功能
 'redstone_randomizer':(RED,'dot'),'redstone_repeater':(RED,'wave'),'iron_chest':(IRON,'chest'),
 'nuke_factory':(RED,'nuke'),'fast_fan':(CYAN,'fan'),'printer':(WHITE,'printer'),
 # 核电
 'nuclear_reactor_mk2':(GREEN,'reactor'),'nuclear_cooling_pump':(BLUE,'fan'),'nuclear_fuel_refinery':(LIME,'gear'),
 'nuclear_waste_barrel':(YELLOW,'barrel'),'nuclear_control_panel':(CYAN,'dot'),'nuclear_turbine_housing':(WHITE,'fan'),
 # 传动
 'transmission_shaft':(GRAY,'shaft'),'transmission_gear':(GRAY,'gear'),'transmission_clutch':(GOLD,'gear'),
 'transmission_bearing':(IRON,'dot'),'transmission_joint':(GRAY,'shaft'),
 # 摇杆滑轮
 'joystick':(RED,'joystick'),'pulley_block':(BROWN,'gear'),'pulley_rope':(YELLOW,'shaft'),
 'pulley_winch':(IRON,'gear'),'pulley_anchor':(GRAY,'chest'),
 # 铝
 'aluminum_ore':(LIGHT_GRAY if (LIGHT_GRAY:=(200,205,210,255)) else WHITE,'ore'),'aluminum_block':(WHITE,'plain'),
 'aluminum_ingot_block':(IRON,'plain'),'aluminum_plate':(LIGHT_BLUE if (LIGHT_BLUE:=(170,210,240,255)) else CYAN,'shaft'),
 'aluminum_foil':(WHITE,'plain'),
 # 其他
 'roadsign':(BLUE,'sign'),'eco_fertilizer':(GREEN,'crop'),'github_portal':(DARK,'github'),'toy_nuke_display':(RED,'nuke'),
}
ITEMS={'toy_nuke':(RED,'nuke'),'printed_document':(WHITE,'doc'),'aluminum_ingot':(IRON,'plain'),
       'eco_fertilizer_item':(GREEN,'crop'),'github_card':(DARK,'github')}

def tex(accent,pattern,i):
    px=blank(DARK)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%4==0: setp(px,x,y,STEEL)
    rect(px,1,1,14,14,accent)
    if pattern=='dot':
        for x,y in [(4,4),(11,4),(4,11),(11,11),(7,7)]: setp(px,x,y,RED if accent!=CYAN else WHITE)
    elif pattern=='wave':
        for x in range(3,13): setp(px,x,6 if x%2 else 9,WHITE)
    elif pattern=='chest':
        rect(px,2,4,13,12,BROWN); rect(px,2,7,13,9,GOLD); setp(px,7,8,IRON)
    elif pattern=='nuke':
        rect(px,4,3,11,12,IRON); rect(px,5,2,10,3,RED); setp(px,7,7,RED)
    elif pattern=='fan':
        for a in range(4):
            cx,cy=7,7
            for r in range(1,5): setp(px,cx+(r if a==0 else -r if a==1 else 0),cy+(r if a==2 else -r if a==3 else 0),WHITE)
        setp(px,7,7,accent)
    elif pattern=='printer':
        rect(px,3,6,12,11,IRON); rect(px,5,2,10,5,WHITE); rect(px,5,9,10,9,accent)
    elif pattern=='reactor':
        for r in (2,4,6):
            for a in range(16): setp(px,7+int(r*(a*3.14159/8)),7+int(r*(a*3.14159/8)),LIME if r==4 else WHITE)
        setp(px,7,7,YELLOW)
    elif pattern=='gear':
        for a in range(8): setp(px,7+int(5*(a*3.14159/4)),7+int(5*(a*3.14159/4)),IRON)
        rect(px,5,5,10,10,accent); setp(px,7,7,DARK)
    elif pattern=='barrel':
        rect(px,3,2,12,13,accent); rect(px,3,5,12,5,IRON); rect(px,3,10,12,10,IRON)
    elif pattern=='shaft':
        rect(px,2,6,13,9,IRON); rect(px,2,7,13,8,accent)
    elif pattern=='joystick':
        rect(px,5,9,10,13,IRON); rect(px,7,3,8,9,RED); setp(px,7,3,WHITE)
    elif pattern=='ore':
        for x,y in [(4,4),(9,5),(6,10),(11,11)]: setp(px,x,y,WHITE)
    elif pattern=='sign':
        rect(px,2,3,13,12,BROWN); rect(px,3,4,12,11,BLUE); rect(px,5,6,10,9,WHITE)
    elif pattern=='github':
        # 简化猫爪/G 标记
        rect(px,3,3,12,12,DARK)
        for x,y in [(5,6),(10,6),(5,10),(10,10),(7,8)]: setp(px,x,y,WHITE)
        rect(px,6,11,9,12,PINK)
    elif pattern=='crop':
        rect(px,4,4,11,11,LIME)
        for x in (5,7,9): setp(px,x,6,accent)
    elif pattern=='doc':
        rect(px,4,2,11,13,WHITE); rect(px,5,5,10,5,GRAY); rect(px,5,8,10,8,GRAY)
    else:
        rect(px,3,3,12,12,accent)
    rect(px,0,0,15,0,IRON); rect(px,0,15,15,15,STEEL)
    return px

def main():
    import sys
    root=sys.argv[1] if len(sys.argv)>1 else "."
    n=0
    for v in ('fabric-1.20.1',):
        d=os.path.join(root,v,'src/main/resources/assets/starcoretech/textures/block')
        for i,(name,(a,p)) in enumerate(BLOCKS.items()): png(os.path.join(d,name+'.png'),tex(a,p,i)); n+=1
        for i,(name,(a,p)) in enumerate(ITEMS.items()): png(os.path.join(d,name+'.png'),tex(a,p,i+20)); n+=1
    print(f"Generated {n} build110a textures ({(len(BLOCKS)+len(ITEMS))} x 2)")
if __name__=='__main__': main()
