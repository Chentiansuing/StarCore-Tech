#!/usr/bin/env python3
"""Beta 3 textures - nuclear + 80 company series. Pure stdlib PNG writer."""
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
WHITE=(240,240,240,255); ORANGE=(220,120,40,255); LIME=(140,200,80,255)
PALETTE=[IRON,BLUE,GOLD,GREEN,CYAN,RED,PURPLE,ORANGE,LIME,WHITE,BLUE,IRON_LT,STEEL,DARK,YELLOW,PURPLE]

def nuclear(accent,pattern):
    px=blank(*DARK)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%3==0: setp(px,x,y,IRON_DK)
    rect(px,1,1,14,14,STEEL); rect(px,2,2,13,13,accent)
    if pattern=='reactor':
        for r in (2,4,6):
            for a in range(16):
                x=7+int(r*math.cos(a*math.pi/8)); y=7+int(r*math.sin(a*math.pi/8))
                setp(px,x,y,LIME if r==4 else WHITE)
        setp(px,7,7,YELLOW)
    elif pattern=='cooling':
        for y in range(3,13):
            for x in range(3,13):
                if (x+y)%2==0: setp(px,x,y,WHITE)
        rect(px,6,6,9,9,BLUE)
    elif pattern=='rod':
        rect(px,6,1,9,14,IRON_LT)
        for y in range(2,14,3): rect(px,5,y,10,y,accent)
    elif pattern=='turbine':
        for a in range(8):
            x=7+int(5*math.cos(a*math.pi/4)); y=7+int(5*math.sin(a*math.pi/4))
            setp(px,x,y,WHITE)
        rect(px,6,6,9,9,IRON_DK)
    elif pattern=='detect':
        rect(px,4,4,11,11,GREEN); setp(px,7,7,RED)
    else:
        rect(px,4,4,11,11,IRON_LT); rect(px,5,5,10,10,accent)
    rect(px,0,0,15,0,IRON_LT); rect(px,0,15,15,15,IRON_DK)
    return px

def corp(name,idx,kind):
    """公司系列纹理：按类别+序号变化"""
    accent=PALETTE[idx%len(PALETTE)]
    px=blank(*STEEL)
    # 公司统一格子底纹
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%4==0: setp(px,x,y,IRON_DK)
    rect(px,0,0,15,1,IRON_LT); rect(px,0,14,15,15,IRON_DK)
    rect(px,0,0,1,15,IRON_LT); rect(px,14,0,15,15,IRON_DK)
    # 类别配色区
    rect(px,2,2,13,13,accent)
    if kind==0:  # 办公
        rect(px,4,4,11,6,WHITE); rect(px,4,9,11,11,IRON_DK)
    elif kind==1:  # 财务
        for x,y in [(5,5),(10,5),(5,10),(10,10)]: setp(px,x,y,GOLD)
        rect(px,6,7,9,8,WHITE)
    elif kind==2:  # 物流
        rect(px,3,6,12,9,WHITE)
        for x in (4,7,10): setp(px,x,7,accent)
    elif kind==3:  # 管理
        rect(px,4,4,11,11,IRON_DK)
        for x,y in [(5,5),(10,5),(7,7),(5,10),(10,10)]: setp(px,x,y,WHITE)
    else:  # 装饰
        for y in range(4,12):
            for x in range(4,12):
                if (x+y)%3==0: setp(px,x,y,WHITE)
    # 公司 logo 印记
    setp(px,2,2,GOLD); setp(px,13,13,GOLD)
    return px

def item(accent,symbol):
    px=blank(*DARK); rect(px,2,2,13,13,STEEL); rect(px,3,3,12,12,accent)
    if symbol=='coin':
        for r in (3,5):
            for a in range(12):
                x=7+int(r*math.cos(a*math.pi/6)); y=7+int(r*math.sin(a*math.pi/6))
                setp(px,x,y,GOLD)
        setp(px,7,7,WHITE)
    elif symbol=='rod':
        rect(px,7,2,8,13,LIME); rect(px,6,6,9,9,WHITE)
    elif symbol=='doc':
        rect(px,5,3,10,12,WHITE); rect(px,6,5,9,5,GOLD); rect(px,6,8,9,8,GOLD)
    else:
        rect(px,5,5,10,10,WHITE); setp(px,7,7,accent)
    return px

NUCLEAR={
 'reactor_core':(GREEN,'reactor'),'cooling_tower':(BLUE,'cooling'),'control_rod':(DARK,'rod'),
 'uranium_centrifuge':(LIME,'turbine'),'steam_turbine':(WHITE,'turbine'),
 'reactor_casing_b3':(STEEL,'default'),'fuel_rod':(LIME,'rod'),'radiation_detector':(YELLOW,'detect'),
 'corp_terminal':(GOLD,'reactor'),
}
CORP_NAMES=[
 "corp_desk","corp_chair","corp_cabinet","corp_bookshelf","corp_clock","corp_whiteboard","corp_printer","corp_scanner","corp_shredder","corp_stapler","corp_lamp","corp_carpet","corp_partition","corp_plant","corp_water_cooler","corp_nameplate",
 "corp_vault","corp_atm","corp_cash_register","corp_safe","corp_coin_stacker","corp_teller_window","corp_ledger","corp_calculator","corp_audit_terminal","corp_exchange_machine","corp_tax_office","corp_payroll_terminal","corp_invoice_printer","corp_gold_reserve","corp_accounting_desk","corp_financial_server",
 "corp_shipping_crate","corp_loading_dock","corp_forklift_dock","corp_warehouse_rack","corp_barcode_scanner","corp_conveyor_hub","corp_sorting_machine","corp_package_wrapper","corp_delivery_terminal","corp_cargo_lift","corp_dock_marker","corp_freight_elevator","corp_storage_pod","corp_logistics_beacon","corp_manifest_writer","corp_sealing_machine",
 "corp_boss_office","corp_meeting_table","corp_projector","corp_hr_terminal","corp_scheduler","corp_performance_board","corp_intercom","corp_access_control","corp_keycard_reader","corp_surveillance_camera","corp_security_desk","corp_announcement_system","corp_conference_room","corp_executive_chair","corp_strategy_map","corp_ceo_terminal",
 "corp_logo_block","corp_neon_sign","corp_floor_tile","corp_ceiling_light","corp_glass_wall","corp_marble_column","corp_reception_desk","corp_lounge_sofa","corp_coffee_machine","corp_vending_machine","corp_billboard","corp_banner","corp_potted_plant","corp_fountain","corp_statue","corp_roof_beacon",
]
ITEMS={
 'corp_coin':(GOLD,'coin'),'uranium_ore_item':(LIME,'default'),'enriched_uranium':(GREEN,'rod'),
 'fuel_rod_item':(LIME,'rod'),'corp_seal':(RED,'coin'),'corp_contract':(WHITE,'doc'),
 'corp_badge':(BLUE,'doc'),'corp_stock':(GREEN,'doc'),'corp_bond':(GOLD,'doc'),'corp_briefcase':((120,76,40,255),'default'),
}
EXTRA=['corp_pen','corp_notebook','corp_folder','corp_stamp','corp_ink','corp_calculator_item','corp_receipt','corp_check','corp_coupon','corp_gift_card']

def main():
    import sys
    root=sys.argv[1] if len(sys.argv)>1 else "."
    n=0
    for v in ('fabric-1.20.1',):
        d=os.path.join(root,v,'src/main/resources/assets/starcoretech/textures/block')
        for name,(a,p) in NUCLEAR.items(): png(os.path.join(d,name+'.png'),nuclear(a,p)); n+=1
        for i,name in enumerate(CORP_NAMES): png(os.path.join(d,name+'.png'),corp(name,i,i//16)); n+=1
        for name,(a,s) in ITEMS.items(): png(os.path.join(d,name+'.png'),item(a,s)); n+=1
        for i,name in enumerate(EXTRA): png(os.path.join(d,name+'.png'),item(PALETTE[i%16],'doc')); n+=1
    print(f"Generated {n} Beta3 textures ({(len(NUCLEAR)+len(CORP_NAMES)+len(ITEMS)+len(EXTRA))} x 2)")
if __name__=='__main__': main()
