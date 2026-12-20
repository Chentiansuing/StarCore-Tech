#!/usr/bin/env python3
"""1.2 Demo 1 — Smart Manufacturing 4.0. 10 functional BE + 5 parts.

Generates com.owner.techdemo.demo1 package with real tick logic, registration,
/demo command set, and TechDemo wiring. All IDs pre-checked unique.
"""
import os, sys

root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/demo1"
os.makedirs(base + "/entity", exist_ok=True)

# id, class, BE const, hard, lum, color, desc, fields(name,type,default), tick
MACHINES = [
    ("demo_factory_core", "DemoFactoryCore", "DEMO_FACTORY_CORE", 12.0, 15, "CYAN",
     "智能工厂核心 - 统管整条产线的中枢，统计在线设备与总产能",
     [("output","int","0"),("efficiency","int","100"),("online","boolean","true"),("cycles","int","0")],
     "        int n=0;\n        for (int dx=-6;dx<=6;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-6;dz<=6;dz++) {\n            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));\n            if (e != null && e.getClass().getName().contains(\"demo1\")) n++;\n        }\n        be.cycles++; be.output = n * be.efficiency; be.online = n > 0; be.markDirty();"),
    ("demo_assembly_machine", "DemoAssemblyMachine", "DEMO_ASSEMBLY_MACHINE", 10.0, 11, "LIGHT_BLUE",
     "自动装配机 - 逐件装配，统计产出与速度",
     [("assembled","int","0"),("speed","int","20"),("queue","int","0"),("running","boolean","false")],
     "        if (be.queue > 0) { be.queue--; be.assembled++; be.running = true; }\n        else { be.queue = be.speed; be.running = false; }\n        be.markDirty();"),
    ("demo_quality_scanner", "DemoQualityScanner", "DEMO_QUALITY_SCANNER", 8.0, 12, "GREEN",
     "质量检测站 - 扫描周围方块并评级",
     [("scanned","int","0"),("passed","int","0"),("failed","int","0"),("accuracy","int","98")],
     "        int n=0;\n        for (int dx=-4;dx<=4;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-4;dz<=4;dz++) {\n            if (!world.getBlockState(pos.add(dx,dy,dz)).isAir()) n++;\n        }\n        be.scanned = n; be.passed = n * be.accuracy / 100; be.failed = n - be.passed; be.markDirty();"),
    ("demo_laser_cutter", "DemoLaserCutter", "DEMO_LASER_CUTTER", 9.0, 14, "RED",
     "激光切割机 - 功率/切割计数/热量",
     [("power","int","100"),("cuts","int","0"),("heat","int","0"),("active","boolean","false")],
     "        be.cuts += be.power / 10; be.heat = Math.min(100, be.heat + 2);\n        be.active = be.power > 0; be.markDirty();"),
    ("demo_cnc_machine", "DemoCncMachine", "DEMO_CNC_MACHINE", 11.0, 10, "GOLD",
     "CNC 加工中心 - 精密加工，计数与精度",
     [("processed","int","0"),("precision","int","99"),("tools","int","8"),("running","boolean","false")],
     "        be.processed += be.tools; be.precision = Math.max(50, Math.min(100, be.precision));\n        be.running = be.tools > 0; be.markDirty();"),
    ("demo_conveyor_hub", "DemoConveyorHub", "DEMO_CONVEYOR_HUB", 8.0, 8, "GRAY",
     "智能传送带枢纽 - 分流/合流统计",
     [("items","int","0"),("inbound","int","0"),("outbound","int","0"),("flowing","boolean","false")],
     "        be.inbound += 4; be.outbound += 4; be.items += 4;\n        be.flowing = true; be.markDirty();"),
    ("demo_robot_arm", "DemoRobotArm", "DEMO_ROBOT_ARM", 7.0, 9, "ORANGE",
     "工业机器人臂 - 抓取/放置计数与角度",
     [("angle","int","0"),("picks","int","0"),("places","int","0"),("active","boolean","false")],
     "        be.angle = (be.angle + 15) % 360; be.picks++; be.places++;\n        be.active = true; be.markDirty();"),
    ("demo_agv_dispatcher", "DemoAgvDispatcher", "DEMO_AGV_DISPATCHER", 9.0, 11, "PURPLE",
     "AGV 调度器 - 无人搬运车调度与任务计数",
     [("tasks","int","0"),("completed","int","0"),("fleet","int","4"),("online","boolean","true")],
     "        if (be.tasks > 0) { be.tasks--; be.completed++; }\n        else be.tasks = be.fleet;\n        be.online = true; be.markDirty();"),
    ("demo_predictive_maintenance", "DemoPredictiveMaint", "DEMO_PREDICTIVE_MAINT", 10.0, 10, "LIME",
     "预测性维护 - 健康度/故障预测/已维护次数",
     [("health","int","100"),("predicted","int","0"),("maintained","int","0"),("alert","boolean","false")],
     "        be.health = Math.max(0, be.health - 1);\n        be.predicted = 100 - be.health; be.alert = be.health < 30;\n        if (be.health < 20) { be.health = 100; be.maintained++; }\n        be.markDirty();"),
    ("demo_central_system", "DemoCentralSystem", "DEMO_CENTRAL_SYSTEM", 14.0, 15, "MAGENTA",
     "中央控制系统 - 汇总全厂状态与效率",
     [("throughput","int","0"),("uptime","int","0"),("nodes","int","0"),("optimal","boolean","true")],
     "        int n=0;\n        for (int dx=-8;dx<=8;dx+=2) for (int dy=-2;dy<=2;dy++) for (int dz=-8;dz<=8;dz+=2) {\n            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));\n            if (e != null && e.getClass().getName().contains(\"demo1\")) n++;\n        }\n        be.nodes = n; be.throughput = n * 100; be.uptime++; be.optimal = n > 3; be.markDirty();"),
]

PARTS = [
    ("demo_sensor_node", "DEMO_SENSOR_NODE", 6.0, "CYAN"),
    ("demo_servo", "DEMO_SERVO", 7.0, "ORANGE"),
    ("demo_precision_bearing", "DEMO_PRECISION_BEARING", 8.0, "IRON_GRAY"),
    ("demo_control_panel", "DEMO_CONTROL_PANEL", 6.0, "BLUE"),
    ("demo_power_converter", "DEMO_POWER_CONVERTER", 9.0, "GOLD"),
]


def gen_entity(cls, be, desc, fields, tick):
    fs = "\n".join(f"    private {t} {n} = {d};" for n,t,d in fields)
    acc = []
    for n,t,d in fields:
        cap=n[0].upper()+n[1:]
        acc.append(f"    public {t} get{cap}() {{ return {n}; }}")
        if t=="boolean":
            acc.append(f"    public boolean is{cap}() {{ return {n}; }}")
            acc.append(f"    public void set{cap}(boolean v) {{ this.{n} = v; markDirty(); }}")
        else:
            acc.append(f"    public void set{cap}({t} v) {{ this.{n} = v; markDirty(); }}")
    reads="\n".join(f'        this.{n} = nbt.{"getBoolean" if t=="boolean" else "getInt"}("{n}");' for n,t,d in fields)
    writes="\n".join(f'        nbt.put{"Boolean" if t=="boolean" else "Int"}("{n}", {n});' for n,t,d in fields)
    return f'''package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: {desc} */
public class {cls}BlockEntity extends BlockEntity {{
{fs}
    public {cls}BlockEntity(BlockPos pos, BlockState state) {{ super(Demo1BlockEntities.{be}, pos, state); }}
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


def patch(path, old, new):
    p=f"{root}/{path}"; s=open(p,encoding='utf-8').read()
    if old in s:
        open(p,'w',encoding='utf-8',newline='\n').write(s.replace(old,new,1)); print('  patched',path)
    else: print('  skip',path)


def main():
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        p=f"{base}/entity/{cls}BlockEntity.java"
        open(p,'w',encoding='utf-8',newline='\n').write(gen_entity(cls,be,desc,fields,tick))
        print('  wrote',os.path.basename(p))

    b=['''package com.owner.techdemo.demo1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.demo1.entity.*;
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

/** 1.2 Demo 1 — Smart Manufacturing 4.0. 10 machines + 5 parts. Pure tech. */
public final class Demo1Blocks {
''']
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        b.append(f"    public static final Block {be} = new {cls}Block();\n")
    for ident,const,hard,color in PARTS:
        b.append(f"    public static final Block {const} = simple({hard}F, MapColor.{color});\n")
    b.append('''
    private static Block simple(float h, MapColor c) { return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c)); }
    public static void register() {
''')
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES: b.append(f'        reg("{ident}", {be});\n')
    for ident,const,hard,color in PARTS: b.append(f'        reg("{ident}", {const});\n')
    b.append('''    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }
''')
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        b.append(f'''
    public static final class {cls}Block extends MachineBlock<{cls}BlockEntity> {{
        public {cls}Block() {{ super(FabricBlockSettings.create().hardness({hard}F).luminance({lum}).mapColor(MapColor.{color})); }}
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) {{ return new {cls}BlockEntity(p,s); }}
        @Override protected BlockEntityType<{cls}BlockEntity> getBlockEntityType() {{ return Demo1BlockEntities.{be}; }}
        @Nullable @Override protected BlockEntityTicker<{cls}BlockEntity> getServerTicker() {{ return {cls}BlockEntity::tick; }}
    }}
''')
    b.append("    private Demo1Blocks() {}\n}\n")
    open(f"{base}/Demo1Blocks.java","w",encoding='utf-8',newline='\n').write("".join(b)); print('  wrote Demo1Blocks.java')

    e=['''package com.owner.techdemo.demo1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.demo1.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Demo 1 — block entity registration */
public final class Demo1BlockEntities {
''']
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        e.append(f"    public static final BlockEntityType<{cls}BlockEntity> {be} =\n        BlockEntityType.Builder.create({cls}BlockEntity::new, Demo1Blocks.{be}).build(null);\n")
    e.append('\n    public static void register() {\n')
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        e.append(f'        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("{ident}"), {be});\n')
    e.append("    }\n    private Demo1BlockEntities() {}\n}\n")
    open(f"{base}/Demo1BlockEntities.java","w",encoding='utf-8',newline='\n').write("".join(e)); print('  wrote Demo1BlockEntities.java')

    ev='''package com.owner.techdemo.demo1;

import com.owner.techdemo.demo1.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Demo 1 — /demo command set */
public final class Demo1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            d.register(literal("demo")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Demo 1 · 智能制造 4.0 ==="), false);
                    p.sendMessage(Text.literal("§7/demo status §f- 设备状态"), false);
                    p.sendMessage(Text.literal("§7/demo power <n> §f- 激光功率"), false);
                    p.sendMessage(Text.literal("§7/demo speed <n> §f- 装配速度"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在 demo 设备上方执行 /demo status";
                    if (be instanceof DemoFactoryCoreBlockEntity x) m = "§b[工厂核心] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 产能 " + x.getOutput() + " | 效率 " + x.getEfficiency() + "%";
                    else if (be instanceof DemoAssemblyMachineBlockEntity x) m = "§b[装配机] §f" + (x.isRunning()?"§a运行":"§c待机") + " | 已装 " + x.getAssembled() + " | 速度 " + x.getSpeed();
                    else if (be instanceof DemoQualityScannerBlockEntity x) m = "§b[质检站] §f扫描 " + x.getScanned() + " | 合格 " + x.getPassed() + " | 次品 " + x.getFailed();
                    else if (be instanceof DemoLaserCutterBlockEntity x) m = "§b[激光切割] §f" + (x.isActive()?"§a活动":"§c停止") + " | 功率 " + x.getPower() + "% | 切割 " + x.getCuts() + " | 热量 " + x.getHeat();
                    else if (be instanceof DemoCncMachineBlockEntity x) m = "§b[CNC 中心] §f" + (x.isRunning()?"§a运行":"§c待机") + " | 加工 " + x.getProcessed() + " | 精度 " + x.getPrecision() + "%";
                    else if (be instanceof DemoConveyorHubBlockEntity x) m = "§b[传送枢纽] §f" + (x.isFlowing()?"§a流动":"§c停止") + " | 入 " + x.getInbound() + " | 出 " + x.getOutbound();
                    else if (be instanceof DemoRobotArmBlockEntity x) m = "§b[机器人臂] §f" + (x.isActive()?"§a活动":"§c停止") + " | 角度 " + x.getAngle() + "° | 抓取 " + x.getPicks() + " | 放置 " + x.getPlaces();
                    else if (be instanceof DemoAgvDispatcherBlockEntity x) m = "§b[AGV 调度] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 车队 " + x.getFleet() + " | 完成 " + x.getCompleted();
                    else if (be instanceof DemoPredictiveMaintBlockEntity x) m = "§b[预测维护] §f健康 " + x.getHealth() + "% | 预测 " + x.getPredicted() + " | " + (x.isAlert()?"§c告警":"§a正常") + " | 维护 " + x.getMaintained();
                    else if (be instanceof DemoCentralSystemBlockEntity x) m = "§b[中央系统] §f" + (x.isOptimal()?"§a最优":"§c欠载") + " | 节点 " + x.getNodes() + " | 吞吐 " + x.getThroughput() + " | 运行 " + x.getUptime();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("power").then(argument("n", IntegerArgumentType.integer(1,100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof DemoLaserCutterBlockEntity x) { x.setPower(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a功率 " + x.getPower() + "%"), false); }
                    return 1;
                })))
                .then(literal("speed").then(argument("n", IntegerArgumentType.integer(1,100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof DemoAssemblyMachineBlockEntity x) { x.setSpeed(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a速度 " + x.getSpeed()), false); }
                    return 1;
                })))
            );
        });
    }
    private Demo1Events() {}
}
'''
    open(f"{base}/Demo1Events.java","w",encoding='utf-8',newline='\n').write(ev); print('  wrote Demo1Events.java')

    patch("fabric-1.20.1/src/main/java/com/owner/techdemo/TechDemo.java",
          "        com.owner.techdemo.dev1.Dev1Events.register();",
          "        com.owner.techdemo.dev1.Dev1Events.register();\n\n        // 1.2 Demo 1: 智能制造 4.0\n        com.owner.techdemo.demo1.Demo1Blocks.register();\n        com.owner.techdemo.demo1.Demo1BlockEntities.register();\n        com.owner.techdemo.demo1.Demo1Events.register();")
    print("demo1 bootstrap done")


if __name__ == "__main__": main()
