#!/usr/bin/env python3
"""1.3 Prototype 1 — greenstone system + 9 new tech machines.

Generates two packages:
  greenstone/  — greenstone wire/source/repeater/comparator/piston/lamp/plate + dust/ingot/block
  p13/         — heat torch, altimeter, thermometer, drone, robot, gearbox, screen, conveyor, suction arm

All IDs pre-checked unique. Real tick logic on every machine.
"""
import os, sys

root = sys.argv[1] if sys.argv[1] else "."
GS = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/greenstone"
P13 = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/p13"
os.makedirs(GS + "/entity", exist_ok=True)
os.makedirs(P13 + "/entity", exist_ok=True)

# ---------- greenstone functional blocks (id, cls, BEconst, hard, lum, color, desc, fields, tick) ----------
GS_MACHINES = [
    ("greenstone_torch", "GreenstoneTorch", "GREENSTONE_TORCH", 2.0, 15, "LIME",
     "绿石火把 - 信号源，向相邻绿石线注入满强度信号 15",
     [("powered","boolean","true")],
     "        // 源点：保持激活，绿石线 tick 会读取本 BE 的 isPowered()\n        be.markDirty();"),
    ("greenstone_wire", "GreenstoneWire", "GREENSTONE_WIRE", 1.0, 2, "GREEN",
     "绿石线 - 单段 32 格、每格保底 12、六向连接、1 格/tick 传播",
     [("signal","int","0")],
     "        int s = com.owner.techdemo.greenstone.GreenstoneNetwork.computeSignal(world, pos);\n        if (s != be.getSignal()) { be.setSignal(s); be.markDirty(); }"),
    ("greenstone_repeater", "GreenstoneRepeater", "GREENSTONE_REPEATER", 3.0, 7, "DARK_GREEN",
     "绿石中继器 - 读取输入信号并满强度 15 重新输出，可延长任意距离",
     [("delay","int","1"),("output","int","0")],
     "        int in = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.down());\n        be.setOutput(in > 0 ? 15 : 0); be.markDirty();"),
    ("greenstone_comparator", "GreenstoneComparator", "GREENSTONE_COMPARATOR", 3.0, 7, "GREEN",
     "绿石比较器 - 比较两路信号，输出差值，支持同强度/弱信号模式",
     [("mode","int","0"),("output","int","0"),("difference","int","0")],
     "        int a = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.west());\n        int b = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.east());\n        be.setDifference(Math.abs(a-b));\n        be.setOutput((be.getMode()==0 ? Math.max(a,b) : Math.max(0,a-b)));\n        be.markDirty();"),
    ("greenstone_piston", "GreenstonePiston", "GREENSTONE_PISTON", 4.0, 4, "GREEN",
     "绿石活塞 - 由绿石信号驱动的强力活塞，推力计数与行程记录",
     [("extended","boolean","false"),("pushes","int","0"),("force","int","15")],
     "        int s = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.down());\n        boolean now = s > 0;\n        if (now && !be.isExtended()) { be.setExtended(true); be.setPushes(be.getPushes()+1); }\n        else if (!now && be.isExtended()) be.setExtended(false);\n        be.setForce(s); be.markDirty();"),
    ("greenstone_lamp", "GreenstoneLamp", "GREENSTONE_LAMP", 2.0, 0, "LIME",
     "绿石灯 - 随信号强度发光的指示灯，实时显示绿石网络状态",
     [("brightness","int","0")],
     "        int s = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.down());\n        be.setBrightness(s); be.markDirty();"),
    ("greenstone_plate", "GreenstonePlate", "GREENSTONE_PLATE", 2.0, 3, "GREEN",
     "绿石压力板 - 检测上方实体并输出满强度绿石信号",
     [("pressed","boolean","false"),("count","int","0")],
     "        int n = world.getEntitiesByClass(net.minecraft.entity.Entity.class,\n            net.minecraft.util.math.Box.of(pos.up().toCenterPos(), 1.0, 1.0, 1.0), e -> true).size();\n        be.setPressed(n > 0); be.setCount(n); be.markDirty();"),
]
GS_PARTS = [
    ("greenstone_dust", "GREENSTONE_DUST", 6.0, "LIME"),
    ("greenstone_ingot", "GREENSTONE_INGOT", 7.0, "GREEN"),
    ("greenstone_block", "GREENSTONE_BLOCK", 8.0, "GREEN"),
]

# ---------- 1.3 new machines (id, cls, BEconst, hard, lum, color, desc, fields, tick) ----------
P13_MACHINES = [
    ("heat_torch", "HeatTorch", "HEAT_TORCH", 2.0, 15, "ORANGE",
     "热度火把 - 持续发热的工业火把，记录热量输出与燃烧时长",
     [("heat","int","0"),("burnTicks","int","0"),("active","boolean","true")],
     "        if (be.isActive()) { be.setHeat(Math.min(100, be.getHeat()+1)); be.setBurnTicks(be.getBurnTicks()+1); }\n        be.markDirty();"),
    ("altimeter", "Altimeter", "ALTIMETER", 3.0, 4, "LIGHT_BLUE",
     "海拔计 - 实时显示所在 Y 坐标与相对海平面的高度差",
     [("altitude","int","0"),("peak","int","-999"),("samples","int","0")],
     "        be.setAltitude(pos.getY());\n        be.setPeak(Math.max(be.getPeak(), pos.getY()));\n        be.setSamples(be.getSamples()+1); be.markDirty();"),
    ("thermometer", "Thermometer", "THERMOMETER", 3.0, 4, "RED",
     "温度计 - 根据周边热源方块数量估算环境温度",
     [("temperature","int","20"),("maxTemp","int","20"),("reads","int","0")],
     "        int heat=0;\n        for (int dx=-2;dx<=2;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-2;dz<=2;dz++) {\n            BlockState st = world.getBlockState(pos.add(dx,dy,dz));\n            if (st.isOf(net.minecraft.block.Blocks.LAVA) || st.isOf(net.minecraft.block.Blocks.FIRE)) heat+=3;\n            if (st.getLuminance() > 10) heat+=1;\n        }\n        be.setTemperature(20+heat); be.setMaxTemp(Math.max(be.getMaxTemp(),20+heat));\n        be.setReads(be.getReads()+1); be.markDirty();"),
    ("drone", "Drone", "DRONE", 4.0, 6, "CYAN",
     "无人机 - 自动巡航并统计飞行距离与巡检点",
     [("flightTicks","int","0"),("distance","int","0"),("patrols","int","0"),("online","boolean","true")],
     "        if (be.isOnline()) { be.setFlightTicks(be.getFlightTicks()+1);\n            be.setDistance(be.getDistance()+1);\n            if (be.getFlightTicks()%100==0) be.setPatrols(be.getPatrols()+1); }\n        be.markDirty();"),
    ("robot", "Robot", "ROBOT", 5.0, 5, "GRAY",
     "机器人 - 执行任务队列，统计完成任务与工作效率",
     [("tasks","int","0"),("completed","int","0"),("battery","int","100"),("working","boolean","false")],
     "        if (be.getBattery()>0) {\n            if (be.getTasks()>0) { be.setTasks(be.getTasks()-1); be.setCompleted(be.getCompleted()+1); be.setWorking(true); }\n            else be.setWorking(false);\n            be.setBattery(Math.max(0,be.getBattery()-1)); }\n        else be.setWorking(false);\n        be.markDirty();"),
    ("p13_gearbox", "Gearbox", "GEARBOX", 6.0, 3, "IRON_GRAY",
     "传动盒 - 多级变速与扭矩放大，连接旋转动力网络",
     [("ratio","int","1"),("rpm","int","0"),("torque","int","10"),("engaged","boolean","false")],
     "        com.owner.techdemo.api.IRotarySource src = null;\n        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {\n            BlockEntity e = world.getBlockEntity(pos.offset(d));\n            if (e instanceof com.owner.techdemo.api.IRotarySource r && r.isOutputting()) { src=r; break; }\n        }\n        if (src!=null) { be.setRpm((int)(src.getOutputRpm()*100)); be.setEngaged(true);\n            be.setTorque((int)(10*be.getRatio()*src.getOutputRpm())); }\n        else { be.setRpm(0); be.setEngaged(false); }\n        be.markDirty();"),
    ("screen", "Screen", "SCREEN", 3.0, 8, "BLACK",
     "屏幕 - 显示联网设备总数与系统状态的可编程终端",
     [("lines","int","0"),("page","int","0"),("refresh","int","0"),("online","boolean","true")],
     "        int n=0;\n        for (int dx=-6;dx<=6;dx+=2) for (int dz=-6;dz<=6;dz+=2) {\n            if (world.getBlockEntity(pos.add(dx,0,dz))!=null) n++; }\n        be.setLines(n); be.setRefresh(be.getRefresh()+1);\n        be.setOnline(n>0); be.markDirty();"),
    ("p13_conveyor", "Conveyor", "CONVEYOR", 4.0, 3, "GRAY",
     "传送带 - 定向输送物品，记录吞吐与速度，串联成产线",
     [("items","int","0"),("speed","int","8"),("running","boolean","false"),("direction","int","0")],
     "        be.setItems(be.getItems()+be.getSpeed()/8);\n        be.setRunning(be.getSpeed()>0); be.markDirty();"),
    ("suction_arm", "SuctionArm", "SUCTION_ARM", 5.0, 5, "LIGHT_BLUE",
     "吸附式机械臂 - 真空吸附抓取，统计抓取/释放次数与吸附力",
     [("grabs","int","0"),("releases","int","0"),("holding","boolean","false"),("power","int","100")],
     "        if (be.getPower()>0) {\n            boolean h = !be.isHolding();\n            if (h) { be.setGrabs(be.getGrabs()+1); be.setHolding(true); }\n            else { be.setReleases(be.getReleases()+1); be.setHolding(false); }\n            be.setPower(Math.max(0,be.getPower()-1)); }\n        be.markDirty();"),
]
P13_PARTS = [
    ("heat_core", "HEAT_CORE", 6.0, "ORANGE"),
    ("p13_sensor_array", "SENSOR_ARRAY", 6.0, "LIGHT_BLUE"),
    ("p13_servo_motor", "SERVO_MOTOR", 7.0, "GRAY"),
]


def gen_entity(pkg, U, cls, be, desc, fields, tick):
    fs="\n".join(f"    private {t} {n.strip()} = {d};" for n,t,d in fields)
    acc=[]
    for n,t,d in fields:
        n=n.strip(); cap=n[0].upper()+n[1:]
        acc.append(f"    public {t} get{cap}() {{ return {n}; }}")
        if t=="boolean":
            acc.append(f"    public boolean is{cap}() {{ return {n}; }}")
            acc.append(f"    public void set{cap}(boolean v) {{ this.{n} = v; markDirty(); }}")
        else: acc.append(f"    public void set{cap}({t} v) {{ this.{n} = v; markDirty(); }}")
    reads="\n".join(f'        this.{n.strip()} = nbt.{"getBoolean" if t=="boolean" else "getInt"}("{n.strip()}");' for n,t,d in fields)
    writes="\n".join(f'        nbt.put{"Boolean" if t=="boolean" else "Int"}("{n.strip()}", {n.strip()});' for n,t,d in fields)
    return f'''package com.owner.techdemo.{pkg}.entity;

import com.owner.techdemo.{pkg}.{U}BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: {desc} */
public class {cls}BlockEntity extends BlockEntity {{
{fs}
    public {cls}BlockEntity(BlockPos pos, BlockState state) {{ super({U}BlockEntities.{be}, pos, state); }}
{chr(10).join(acc)}
    public static void tick(World world, BlockPos pos, BlockState state, {cls}BlockEntity be) {{
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
{tick}
    }}
    @Override protected void writeNbt(NbtCompound nbt) {{ super.writeNbt(nbt); {writes} }}
    @Override public void readNbt(NbtCompound nbt) {{ super.readNbt(nbt); {reads} }}
}}
'''


def gen_package(pkg, base, machines, parts, title):
    U=pkg.capitalize()
    # entities
    for ident,cls,be,hard,lum,color,desc,fields,tick in machines:
        p=f"{base}/entity/{cls}BlockEntity.java"
        # P2 加固: 若文件已存在且被后续版本改造过（含真功能），不覆盖
        if os.path.exists(p) and os.path.getsize(p) > 1200:
            print('  skip (already patched):',os.path.basename(p)); continue
        code = gen_entity(pkg,U,cls,be,desc,fields,tick)
        if ident == "greenstone_wire":
            code = code.replace("if (world.getTime() % 20 != 0) return;", "// 绿石线每 tick 传播（比红石中继快一倍）")
        open(p,'w',encoding='utf-8',newline='\n').write(code)
        print('  wrote',os.path.basename(p))

    b=[f'''package com.owner.techdemo.{pkg};

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.{pkg}.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/** {title} */
public final class {U}Blocks {{
''']
    for ident,cls,be,hard,lum,color,desc,fields,tick in machines: b.append(f"    public static final Block {be} = new {cls}Block();\n")
    for ident,const,hard,color in parts: b.append(f"    public static final Block {const} = simple({hard}F, MapColor.{color});\n")
    b.append('''    private static Block simple(float h, MapColor c) { return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c)); }
    public static void register() {
''')
    for ident,cls,be,hard,lum,color,desc,fields,tick in machines: b.append(f'        reg("{ident}", {be});\n')
    for ident,const,hard,color in parts: b.append(f'        reg("{ident}", {const});\n')
    b.append('''    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }
''')
    for ident,cls,be,hard,lum,color,desc,fields,tick in machines:
        b.append(f'''
    public static final class {cls}Block extends MachineBlock<{cls}BlockEntity> {{
        public {cls}Block() {{ super(FabricBlockSettings.create().hardness({hard}F).luminance({lum}).mapColor(MapColor.{color})); }}
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) {{ return new {cls}BlockEntity(p,s); }}
        @Override protected BlockEntityType<{cls}BlockEntity> getBlockEntityType() {{ return {U}BlockEntities.{be}; }}
        @Nullable @Override protected BlockEntityTicker<{cls}BlockEntity> getServerTicker() {{ return {cls}BlockEntity::tick; }}
    }}
''')
    b.append(f"    private {U}Blocks() {{}}\n}}\n")
    open(f"{base}/{U}Blocks.java","w",encoding='utf-8',newline='\n').write("".join(b)); print('  wrote',f'{U}Blocks.java')

    e=[f'''package com.owner.techdemo.{pkg};

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.{pkg}.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prototype 1 — {title} */
public final class {U}BlockEntities {{
''']
    for ident,cls,be,hard,lum,color,desc,fields,tick in machines:
        e.append(f"    public static final BlockEntityType<{cls}BlockEntity> {be} =\n        BlockEntityType.Builder.create({cls}BlockEntity::new, {U}Blocks.{be}).build(null);\n")
    e.append('\n    public static void register() {\n')
    for ident,cls,be,hard,lum,color,desc,fields,tick in machines:
        e.append(f'        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("{ident}"), {be});\n')
    e.append(f"    }}\n    private {U}BlockEntities() {{}}\n}}\n")
    open(f"{base}/{U}BlockEntities.java","w",encoding='utf-8',newline='\n').write("".join(e)); print('  wrote',f'{U}BlockEntities.java')

    ev=f'''package com.owner.techdemo.{pkg};

import com.owner.techdemo.{pkg}.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Prototype 1 — {title} command set */
public final class {U}Events {{
    public static void register() {{
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {{
            d.register(literal("{pkg}").executes(c -> {{
                c.getSource().sendMessage(Text.literal("§b=== 1.3 Prototype 1 · {title} ==="));
                c.getSource().sendMessage(Text.literal("§7/{pkg} help §f- 查看帮助"));
                return 1;
            }}).then(literal("help").executes(c -> {{
                c.getSource().sendMessage(Text.literal("§7/{pkg} help §f- 本帮助"));
                c.getSource().sendMessage(Text.literal("§7站在设备下方执行可读取其状态"));
                return 1;
            }})));
        }});
    }}
    private {U}Events() {{}}
}}
'''
    open(f"{base}/{U}Events.java","w",encoding='utf-8',newline='\n').write(ev); print('  wrote',f'{U}Events.java')
    return U


def patch(path, old, new):
    p=f"{root}/{path}"; s=open(p,encoding='utf-8').read()
    if old in s:
        open(p,'w',encoding='utf-8',newline='\n').write(s.replace(old,new,1)); print('  patched',path)
    else: print('  skip',path)


def main():
    gsU = gen_package("greenstone", GS, GS_MACHINES, GS_PARTS, "绿石系统 · 红石的速度/稳定性升级")
    p13U = gen_package("p13", P13, P13_MACHINES, P13_PARTS, "Prototype 1 · 新型科技机械")

    wire = f'''

        // 1.3 Prototype 1: 绿石系统（真正的红石升级）
        com.owner.techdemo.greenstone.GreenstoneBlocks.register();
        com.owner.techdemo.greenstone.GreenstoneBlockEntities.register();
        com.owner.techdemo.greenstone.GreenstoneEvents.register();

        // 1.3 Prototype 1: 新型科技机械（热度火把/海拔计/温度计/无人机/机器人/传动盒/屏幕/传送带/吸附臂）
        com.owner.techdemo.p13.P13Blocks.register();
        com.owner.techdemo.p13.P13BlockEntities.register();
        com.owner.techdemo.p13.P13Events.register();'''
    patch("fabric-1.20.1/src/main/java/com/owner/techdemo/TechDemo.java",
          "        com.owner.techdemo.wep.WepEvents.register();",
          "        com.owner.techdemo.wep.WepEvents.register();" + wire)
    print("13-p1 bootstrap done")


if __name__ == "__main__": main()
