#!/usr/bin/env python3
"""Dev 1.0 build221a — Developer Workbench: motors, large gears, tools + API wiring.

Generates the com.owner.techdemo.dev1 package:
  - 10 functional BlockEntities (3 motors, large gear, gear shaft/housing,
    debug terminal, energy probe, monitor, controller, junction, speed sensor)
  - 12 blocks total (10 machines + 2 parts)
  - Blocks / BlockEntities / Events registration classes
  - TechDemo registration + version bump
Safe to re-run.
"""
import os, sys

root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/dev1"
os.makedirs(base + "/entity", exist_ok=True)

# (id, class, BE const, hard, lum, mapcolor, desc, fields, tick-body)
MACHINES = [
    ("dev_motor_tier1", "DevMotorTier1", "DEV_MOTOR_TIER1", 8.0, 9, "BLUE",
     "一级马达 - 基础旋转动力，转速/扭矩/负载",
     [("rpm","int","0"),("torque","int","10"),("load","int","0"),("running","boolean","false")],
     "        be.rpm = Math.min(1000, be.rpm + 50); be.torque = 10; be.load = be.rpm / 10;\n        be.running = be.rpm > 0; be.markDirty();"),
    ("dev_motor_tier2", "DevMotorTier2", "DEV_MOTOR_TIER2", 9.0, 11, "CYAN",
     "二级马达 - 加强旋转动力，转速/扭矩/负载",
     [("rpm","int","0"),("torque","int","25"),("load","int","0"),("running","boolean","false")],
     "        be.rpm = Math.min(2000, be.rpm + 100); be.torque = 25; be.load = be.rpm / 10;\n        be.running = be.rpm > 0; be.markDirty();"),
    ("dev_motor_tier3", "DevMotorTier3", "DEV_MOTOR_TIER3", 10.0, 13, "LIGHT_BLUE",
     "三级马达 - 高性能旋转动力，转速/扭矩/负载",
     [("rpm","int","0"),("torque","int","60"),("load","int","0"),("running","boolean","false")],
     "        be.rpm = Math.min(4000, be.rpm + 200); be.torque = 60; be.load = be.rpm / 10;\n        be.running = be.rpm > 0; be.markDirty();"),
    ("dev_large_gear", "DevLargeGear", "DEV_LARGE_GEAR", 10.0, 8, "GRAY",
     "大型齿轮 - 传动枢纽，统计相邻传动件与传递扭矩",
     [("teeth","int","32"),("torque","int","0"),("links","int","0"),("spinning","boolean","false")],
     "        int n=0;\n        for (int dx=-2;dx<=2;dx++) for (int dy=-1;dy<=1;dy++) for (int dz=-2;dz<=2;dz++) {\n            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));\n            if (e != null && e.getClass().getName().contains(\"dev1\")) n++;\n        }\n        be.links = n; be.torque = n * 15; be.spinning = n > 0; be.markDirty();"),
    ("dev_gear_shaft", "DevGearShaft", "DEV_GEAR_SHAFT", 7.0, 6, "STONE_GRAY",
     "传动轴 - 长距离传递旋转动力",
     [("speed","int","0"),("links","int","0"),("cycles","int","0")],
     "        be.cycles++; be.links = 2; be.speed = Math.min(4000, be.speed + 10); be.markDirty();"),
    ("dev_gear_housing", "DevGearHousing", "DEV_GEAR_HOUSING", 11.0, 5, "GRAY",
     "齿轮外壳 - 保护传动系统，降低负载",
     [("integrity","int","100"),("damping","int","20"),("sealed","boolean","true")],
     "        be.integrity = Math.min(100, be.integrity + 1); be.damping = 20; be.sealed = true; be.markDirty();"),
    ("dev_debug_terminal", "DevDebugTerminal", "DEV_DEBUG_TERMINAL", 6.0, 12, "GREEN",
     "调试终端 - 扫描周围方块实体数量与类型",
     [("scanned","int","0"),("machines","int","0"),("ticks","int","0")],
     "        int n=0,m=0;\n        for (int dx=-6;dx<=6;dx++) for (int dy=-3;dy<=3;dy++) for (int dz=-6;dz<=6;dz++) {\n            if (!world.getBlockState(pos.add(dx,dy,dz)).isAir()) n++;\n            if (world.getBlockEntity(pos.add(dx,dy,dz)) != null) m++;\n        }\n        be.scanned = n; be.machines = m; be.ticks++; be.markDirty();"),
    ("dev_energy_probe", "DevEnergyProbe", "DEV_ENERGY_PROBE", 6.0, 10, "GOLD",
     "能量探针 - 读取周围能量存储总量",
     [("detected","int","0"),("peak","int","0"),("samples","int","0")],
     "        int total=0;\n        for (int dx=-4;dx<=4;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-4;dz<=4;dz++) {\n            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));\n            if (e instanceof com.owner.techdemo.api.IEnergyHandler h) total += h.getEnergy();\n        }\n        be.detected = total; be.peak = Math.max(be.peak, total); be.samples++; be.markDirty();"),
    ("dev_monitor", "DevMonitor", "DEV_MONITOR", 5.0, 14, "CYAN",
     "系统监视器 - 显示 FPS/实体/方块统计快照",
     [("entities","int","0"),("blockentities","int","0"),("cycles","int","0")],
     "        be.cycles++;\n        be.entities = world.getEntitiesByClass(net.minecraft.entity.Entity.class,
            new net.minecraft.util.math.Box(pos.add(-8,-3,-8), pos.add(8,3,8)), e -> true).size();\n        be.blockentities = 0;\n        for (int dx=-8;dx<=8;dx+=2) for (int dz=-8;dz<=8;dz+=2) {\n            if (world.getBlockEntity(pos.add(dx,0,dz)) != null) be.blockentities++;\n        }\n        be.markDirty();"),
    ("dev_controller", "DevController", "DEV_CONTROLLER", 9.0, 11, "PURPLE",
     "开发控制器 - 统一管理 dev1 设备，开关与功率",
     [("power","int","100"),("active","boolean","true"),("links","int","0"),("cycles","int","0")],
     "        be.cycles++; int n=0;\n        for (int dx=-5;dx<=5;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-5;dz<=5;dz++) {\n            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));\n            if (e != null && e.getClass().getName().contains(\"dev1\")) n++;\n        }\n        be.links = n; be.markDirty();"),
]

PARTS = [
    ("dev_junction", "DEV_JUNCTION", 7.0, "ORANGE"),
    ("dev_speed_sensor", "DEV_SPEED_SENSOR", 6.0, "LIME"),
]


def gen_entity(ident, cls, be, desc, fields, tick):
    fs = "\n".join(f"    private {t} {n.strip()} = {d};" for n, t, d in fields)
    acc = []
    for n, t, d in fields:
        n = n.strip(); cap = n[0].upper() + n[1:]
        acc.append(f"    public {t} get{cap}() {{ return {n}; }}")
        if t == "boolean":
            acc.append(f"    public boolean is{cap}() {{ return {n}; }}")
            acc.append(f"    public void set{cap}(boolean v) {{ this.{n} = v; markDirty(); }}")
        else:
            acc.append(f"    public void set{cap}({t} v) {{ this.{n} = v; markDirty(); }}")
    reads = "\n".join(f'        this.{n.strip()} = nbt.{"getBoolean" if t=="boolean" else "getInt"}("{n.strip()}");' for n, t, d in fields)
    writes = "\n".join(f'        nbt.put{"Boolean" if t=="boolean" else "Int"}("{n.strip()}", {n.strip()});' for n, t, d in fields)
    return f'''package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dev 1.0 build221a: {desc} */
public class {cls}BlockEntity extends BlockEntity {{
{fs}
    public {cls}BlockEntity(BlockPos pos, BlockState state) {{ super(Dev1BlockEntities.{be}, pos, state); }}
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
    p = f"{root}/{path}"
    s = open(p, encoding="utf-8").read()
    if old in s:
        open(p, "w", encoding="utf-8", newline="\n").write(s.replace(old, new, 1))
        print("  patched", path)
    else:
        print("  skip (already applied?)", path)


def main():
    # entities
    for ident, cls, be, hard, lum, color, desc, fields, tick in MACHINES:
        p = f"{base}/entity/{cls}BlockEntity.java"
        open(p, "w", encoding="utf-8", newline="\n").write(gen_entity(ident, cls, be, desc, fields, tick))
        print("  wrote", os.path.basename(p))

    # Blocks
    b = ['''package com.owner.techdemo.dev1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.dev1.entity.*;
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

/** Dev 1.0 build221a — Developer Workbench: motors, large gears, tools. Pure tech. */
public final class Dev1Blocks {
''']
    for ident, cls, be, hard, lum, color, desc, fields, tick in MACHINES:
        b.append(f"    public static final Block {be} = new {cls}Block();\n")
    for ident, const, hard, color in PARTS:
        b.append(f"    public static final Block {const} = simple({hard}F, MapColor.{color});\n")
    b.append('''
    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }
    public static void register() {
''')
    for ident, cls, be, hard, lum, color, desc, fields, tick in MACHINES:
        b.append(f'        reg("{ident}", {be});\n')
    for ident, const, hard, color in PARTS:
        b.append(f'        reg("{ident}", {const});\n')
    b.append('''    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }
''')
    for ident, cls, be, hard, lum, color, desc, fields, tick in MACHINES:
        b.append(f'''
    public static final class {cls}Block extends MachineBlock<{cls}BlockEntity> {{
        public {cls}Block() {{ super(FabricBlockSettings.create().hardness({hard}F).luminance({lum}).mapColor(MapColor.{color})); }}
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) {{ return new {cls}BlockEntity(p,s); }}
        @Override protected BlockEntityType<{cls}BlockEntity> getBlockEntityType() {{ return Dev1BlockEntities.{be}; }}
        @Nullable @Override protected BlockEntityTicker<{cls}BlockEntity> getServerTicker() {{ return {cls}BlockEntity::tick; }}
    }}
''')
    b.append("    private Dev1Blocks() {}\n}\n")
    open(f"{base}/Dev1Blocks.java", "w", encoding="utf-8", newline="\n").write("".join(b))
    print("  wrote Dev1Blocks.java")

    # BlockEntities
    e = ['''package com.owner.techdemo.dev1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.dev1.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Dev 1.0 build221a — block entity registration */
public final class Dev1BlockEntities {
''']
    for ident, cls, be, hard, lum, color, desc, fields, tick in MACHINES:
        e.append(f"    public static final BlockEntityType<{cls}BlockEntity> {be} =\n"
                 f"        BlockEntityType.Builder.create({cls}BlockEntity::new, Dev1Blocks.{be}).build(null);\n")
    e.append('''
    public static void register() {
''')
    for ident, cls, be, hard, lum, color, desc, fields, tick in MACHINES:
        e.append(f'        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("{ident}"), {be});\n')
    e.append("    }\n    private Dev1BlockEntities() {}\n}\n")
    open(f"{base}/Dev1BlockEntities.java", "w", encoding="utf-8", newline="\n").write("".join(e))
    print("  wrote Dev1BlockEntities.java")

    # Events (/dev command)
    ev = '''package com.owner.techdemo.dev1;

import com.owner.techdemo.api.StarCoreApi;
import com.owner.techdemo.dev1.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Dev 1.0 build221a — /dev command set + machine interaction */
public final class Dev1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            d.register(literal("dev")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Dev 1.0 build221a · 开发者工具集 ==="), false);
                    p.sendMessage(Text.literal("§7/dev status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/dev api §f- API 版本与接入说明"), false);
                    p.sendMessage(Text.literal("§7/dev power <n> §f- 控制器功率"), false);
                    p.sendMessage(Text.literal("§7/dev rpm <n> §f- 马达转速"), false);
                    return 1;
                }))
                .then(literal("api").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b[StarCore API] §f版本 " + StarCoreApi.API_VERSION
                        + " | energy() / machines() / registry() §7— 其他模组可经 api 包接入"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在 dev 设备上方执行 /dev status";
                    if (be instanceof DevMotorTier1BlockEntity x) m = "§b[一级马达] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 转速 " + x.getRpm() + " | 扭矩 " + x.getTorque();
                    else if (be instanceof DevMotorTier2BlockEntity x) m = "§b[二级马达] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 转速 " + x.getRpm() + " | 扭矩 " + x.getTorque();
                    else if (be instanceof DevMotorTier3BlockEntity x) m = "§b[三级马达] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 转速 " + x.getRpm() + " | 扭矩 " + x.getTorque();
                    else if (be instanceof DevLargeGearBlockEntity x) m = "§b[大型齿轮] §f" + (x.isSpinning()?"§a转动":"§c静止") + " | 齿数 " + x.getTeeth() + " | 连接 " + x.getLinks() + " | 扭矩 " + x.getTorque();
                    else if (be instanceof DevDebugTerminalBlockEntity x) m = "§b[调试终端] §f扫描 " + x.getScanned() + " 方块 | 机器 " + x.getMachines() + " | 周期 " + x.getTicks();
                    else if (be instanceof DevEnergyProbeBlockEntity x) m = "§b[能量探针] §f检出 " + x.getDetected() + " | 峰值 " + x.getPeak() + " | 采样 " + x.getSamples();
                    else if (be instanceof DevMonitorBlockEntity x) m = "§b[系统监视器] §f实体 " + x.getEntities() + " | BE " + x.getBlockentities() + " | 周期 " + x.getCycles();
                    else if (be instanceof DevControllerBlockEntity x) m = "§b[开发控制器] §f" + (x.isActive()?"§a活动":"§c关闭") + " | 功率 " + x.getPower() + "% | 连接 " + x.getLinks();
                    else if (be instanceof DevGearShaftBlockEntity x) m = "§b[传动轴] §f速度 " + x.getSpeed() + " | 连接 " + x.getLinks() + " | 周期 " + x.getCycles();
                    else if (be instanceof DevGearHousingBlockEntity x) m = "§b[齿轮外壳] §f完整度 " + x.getIntegrity() + "% | 阻尼 " + x.getDamping() + " | " + (x.isSealed()?"§a密封":"§c开放");
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("power").then(argument("n", IntegerArgumentType.integer(1,100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof DevControllerBlockEntity x) { x.setPower(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a功率 " + x.getPower() + "%"), false); }
                    return 1;
                })))
                .then(literal("rpm").then(argument("n", IntegerArgumentType.integer(0,4000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    int n = IntegerArgumentType.getInteger(c,"n");
                    if (be instanceof DevMotorTier1BlockEntity x) { x.setRpm(n); p.sendMessage(Text.literal("§a转速 " + x.getRpm()), false); }
                    else if (be instanceof DevMotorTier2BlockEntity x) { x.setRpm(n); p.sendMessage(Text.literal("§a转速 " + x.getRpm()), false); }
                    else if (be instanceof DevMotorTier3BlockEntity x) { x.setRpm(n); p.sendMessage(Text.literal("§a转速 " + x.getRpm()), false); }
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof DevLargeGearBlockEntity x) {
                player.sendMessage(Text.literal("§b[大型齿轮] §f齿数 " + x.getTeeth() + " | 连接 " + x.getLinks() + " | 扭矩 " + x.getTorque()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof DevEnergyProbeBlockEntity x) {
                player.sendMessage(Text.literal("§b[能量探针] §f检出 " + x.getDetected() + " | 峰值 " + x.getPeak()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Dev1Events() {}
}
'''
    open(f"{base}/Dev1Events.java", "w", encoding="utf-8", newline="\n").write(ev)
    print("  wrote Dev1Events.java")

    # wire into TechDemo
    patch("fabric-1.20.1/src/main/java/com/owner/techdemo/TechDemo.java",
          "        com.owner.techdemo.item.StarCoreItemGroup.register();",
          "        com.owner.techdemo.item.StarCoreItemGroup.register();\n\n"
          "        // Dev 1.0 build221a: 开发者工作集 + 马达/大型齿轮\n"
          "        com.owner.techdemo.dev1.Dev1Blocks.register();\n"
          "        com.owner.techdemo.dev1.Dev1BlockEntities.register();\n"
          "        com.owner.techdemo.dev1.Dev1Events.register();")

    print("dev1 bootstrap done: 10 machines + 2 parts + API wiring")


if __name__ == "__main__":
    main()
