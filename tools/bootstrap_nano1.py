#!/usr/bin/env python3
"""1.2 Alpha 1 build13a — Nanotech & Molecular Manufacturing. 10 BE + 4 parts.

Pure tech: molecular assemblers, replicators, nano scanners, molecular bonds.
Generates com.owner.techdemo.nano1 package with real tick logic + /nano commands.
"""
import os, sys

root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/nano1"
os.makedirs(base + "/entity", exist_ok=True)

# id, class, BE, hard, lum, color, desc, fields, tick
MACHINES = [
    ("nano_assembler", "NanoAssembler", "NANO_ASSEMBLER", 9.0, 12, "CYAN",
     "纳米装配器 - 逐原子装配，统计装配进度与原子数",
     [("atoms","int","0"),("progress","int","0"),("cycles","int","0"),("running","boolean","false")],
     "        be.atoms += 64; be.progress = (be.progress + 5) % 100; be.cycles++;\n        be.running = true; be.markDirty();"),
    ("nano_disassembler", "NanoDisassembler", "NANO_DISASSEMBLER", 9.0, 11, "PURPLE",
     "纳米分解器 - 把物质拆解为原子并计数",
     [("atoms","int","0"),("stored","int","0"),("cycles","int","0"),("active","boolean","false")],
     "        be.atoms += 32; be.stored = Math.min(1000000, be.stored + 32);\n        be.cycles++; be.active = true; be.markDirty();"),
    ("nano_fabricator", "NanoFabricator", "NANO_FABRICATOR", 11.0, 14, "LIGHT_BLUE",
     "纳米制造机 - 从原子库存制造物质，统计产出",
     [("fabricated","int","0"),("atoms","int","0"),("tier","int","1"),("online","boolean","true")],
     "        if (be.atoms >= 64) { be.atoms -= 64; be.fabricated++; }\n        else be.atoms += 128;\n        be.online = true; be.markDirty();"),
    ("nano_replicator", "NanoReplicator", "NANO_REPLICATOR", 13.0, 15, "MAGENTA",
     "分子复制机 - 复制物品样本，统计复制次数与保真度",
     [("copies","int","0"),("fidelity","int","99"),("energy","int","100"),("stable","boolean","true")],
     "        be.energy = Math.max(0, be.energy - 1);\n        if (be.energy > 0) { be.copies++; be.fidelity = Math.max(80, be.fidelity - 1); be.stable = true; }\n        else { be.energy = 100; be.stable = false; }\n        be.markDirty();"),
    ("nano_scanner", "NanoScanner", "NANO_SCANNER", 7.0, 13, "GREEN",
     "纳米扫描仪 - 扫描周围方块并分析分子结构",
     [("scanned","int","0"),("structures","int","0"),("precision","int","99"),("active","boolean","false")],
     "        int n=0;\n        for (int dx=-5;dx<=5;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-5;dz<=5;dz++) {\n            if (!world.getBlockState(pos.add(dx,dy,dz)).isAir()) n++;\n        }\n        be.scanned = n; be.structures = n * be.precision / 100; be.active = true; be.markDirty();"),
    ("nano_injector", "NanoInjector", "NANO_INJECTOR", 8.0, 10, "ORANGE",
     "纳米注入器 - 向目标注入纳米机器人，统计剂量",
     [("dose","int","0"),("injected","int","0"),("pressure","int","50"),("active","boolean","false")],
     "        be.dose += be.pressure / 10; be.injected += be.dose;\n        be.active = true; be.markDirty();"),
    ("nano_purifier", "NanoPurifier", "NANO_PURIFIER", 9.0, 11, "LIME",
     "纳米净化器 - 提纯物质，纯度/处理量",
     [("purity","int","100"),("processed","int","0"),("cycles","int","0"),("clean","boolean","true")],
     "        be.processed += 16; be.cycles++; be.purity = Math.min(100, be.purity + 1);\n        be.clean = be.purity >= 95; be.markDirty();"),
    ("nano_synthesizer", "NanoSynthesizer", "NANO_SYNTHESIZER", 10.0, 13, "BLUE",
     "纳米合成器 - 从元素合成化合物",
     [("synthesized","int","0"),("elements","int","8"),("energy","int","100"),("running","boolean","false")],
     "        if (be.energy > 0) { be.energy -= 2; be.synthesized += be.elements; be.running = true; }\n        else { be.energy = 100; be.running = false; }\n        be.markDirty();"),
    ("nano_storage", "NanoStorage", "NANO_STORAGE", 12.0, 9, "GRAY",
     "纳米存储阵列 - 高密度原子存储",
     [("stored","int","0"),("capacity","int","1000000"),("used","int","0"),("sealed","boolean","true")],
     "        be.stored = Math.min(be.capacity, be.stored + 1000);\n        be.used = be.stored * 100 / be.capacity; be.markDirty();"),
    ("nano_controller", "NanoController", "NANO_CONTROLLER", 12.0, 14, "GOLD",
     "纳米主机 - 统管纳米设备网络，统计节点与总产能",
     [("nodes","int","0"),("output","int","0"),("cycles","int","0"),("optimal","boolean","true")],
     "        int n=0;\n        for (int dx=-6;dx<=6;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-6;dz<=6;dz++) {\n            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));\n            if (e != null && e.getClass().getName().contains(\"nano1\")) n++;\n        }\n        be.nodes = n; be.output = n * 500; be.cycles++; be.optimal = n > 3; be.markDirty();"),
]

PARTS = [
    ("nano_catalyst", "NANO_CATALYST", 7.0, "PURPLE"),
    ("nano_filter", "NANO_FILTER", 6.0, "LIME"),
    ("nano_precision_tip", "NANO_PRECISION_TIP", 8.0, "CYAN"),
    ("nano_molecular_bond", "NANO_MOLECULAR_BOND", 9.0, "LIGHT_BLUE"),
]


def gen_entity(cls, be, desc, fields, tick):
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
    return f'''package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: {desc} */
public class {cls}BlockEntity extends BlockEntity {{
{fs}
    public {cls}BlockEntity(BlockPos pos, BlockState state) {{ super(Nano1BlockEntities.{be}, pos, state); }}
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
    if old in s: open(p,'w',encoding='utf-8',newline='\n').write(s.replace(old,new,1)); print('  patched',path)
    else: print('  skip',path)


def main():
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        p=f"{base}/entity/{cls}BlockEntity.java"
        open(p,'w',encoding='utf-8',newline='\n').write(gen_entity(cls,be,desc,fields,tick))
        print('  wrote',os.path.basename(p))

    b=['''package com.owner.techdemo.nano1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.nano1.entity.*;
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

/** 1.2 Alpha 1 — Nanotech & Molecular Manufacturing. 10 machines + 4 parts. Pure tech. */
public final class Nano1Blocks {
''']
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES: b.append(f"    public static final Block {be} = new {cls}Block();\n")
    for ident,const,hard,color in PARTS: b.append(f"    public static final Block {const} = simple({hard}F, MapColor.{color});\n")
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
        @Override protected BlockEntityType<{cls}BlockEntity> getBlockEntityType() {{ return Nano1BlockEntities.{be}; }}
        @Nullable @Override protected BlockEntityTicker<{cls}BlockEntity> getServerTicker() {{ return {cls}BlockEntity::tick; }}
    }}
''')
    b.append("    private Nano1Blocks() {}\n}\n")
    open(f"{base}/Nano1Blocks.java","w",encoding='utf-8',newline='\n').write("".join(b)); print('  wrote Nano1Blocks.java')

    e=['''package com.owner.techdemo.nano1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.nano1.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Alpha 1 — block entity registration */
public final class Nano1BlockEntities {
''']
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        e.append(f"    public static final BlockEntityType<{cls}BlockEntity> {be} =\n        BlockEntityType.Builder.create({cls}BlockEntity::new, Nano1Blocks.{be}).build(null);\n")
    e.append('\n    public static void register() {\n')
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        e.append(f'        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("{ident}"), {be});\n')
    e.append("    }\n    private Nano1BlockEntities() {}\n}\n")
    open(f"{base}/Nano1BlockEntities.java","w",encoding='utf-8',newline='\n').write("".join(e)); print('  wrote Nano1BlockEntities.java')

    ev='''package com.owner.techdemo.nano1;

import com.owner.techdemo.nano1.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Alpha 1 — /nano command set */
public final class Nano1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            d.register(literal("nano")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Alpha 1 · 纳米科技与分子制造 ==="), false);
                    p.sendMessage(Text.literal("§7/nano status §f- 设备状态"), false);
                    p.sendMessage(Text.literal("§7/nano power <n> §f- 合成器供能"), false);
                    p.sendMessage(Text.literal("§7/nano tier <n> §f- 制造机等级"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在纳米设备上方执行 /nano status";
                    if (be instanceof NanoAssemblerBlockEntity x) m = "§b[纳米装配器] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 原子 " + x.getAtoms() + " | 进度 " + x.getProgress() + "%";
                    else if (be instanceof NanoDisassemblerBlockEntity x) m = "§b[纳米分解器] §f" + (x.isActive()?"§a活动":"§c停止") + " | 原子 " + x.getAtoms() + " | 存储 " + x.getStored();
                    else if (be instanceof NanoFabricatorBlockEntity x) m = "§b[纳米制造机] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 制造 " + x.getFabricated() + " | 等级 " + x.getTier() + " | 原子 " + x.getAtoms();
                    else if (be instanceof NanoReplicatorBlockEntity x) m = "§b[分子复制机] §f" + (x.isStable()?"§a稳定":"§c充能") + " | 复制 " + x.getCopies() + " | 保真 " + x.getFidelity() + "%";
                    else if (be instanceof NanoScannerBlockEntity x) m = "§b[纳米扫描仪] §f" + (x.isActive()?"§a活动":"§c停止") + " | 扫描 " + x.getScanned() + " | 结构 " + x.getStructures();
                    else if (be instanceof NanoInjectorBlockEntity x) m = "§b[纳米注入器] §f" + (x.isActive()?"§a活动":"§c停止") + " | 剂量 " + x.getDose() + " | 注入 " + x.getInjected();
                    else if (be instanceof NanoPurifierBlockEntity x) m = "§b[纳米净化器] §f" + (x.isClean()?"§a纯净":"§c处理中") + " | 纯度 " + x.getPurity() + "% | 处理 " + x.getProcessed();
                    else if (be instanceof NanoSynthesizerBlockEntity x) m = "§b[纳米合成器] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 合成 " + x.getSynthesized() + " | 能量 " + x.getEnergy();
                    else if (be instanceof NanoStorageBlockEntity x) m = "§b[纳米存储阵列] §f" + (x.isSealed()?"§a密封":"§c开放") + " | 存储 " + x.getStored() + "/" + x.getCapacity() + " | 占用 " + x.getUsed() + "%";
                    else if (be instanceof NanoControllerBlockEntity x) m = "§b[纳米主机] §f" + (x.isOptimal()?"§a最优":"§c欠载") + " | 节点 " + x.getNodes() + " | 产能 " + x.getOutput() + " | 周期 " + x.getCycles();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("power").then(argument("n", IntegerArgumentType.integer(1,100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof NanoSynthesizerBlockEntity x) { x.setEnergy(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a能量 " + x.getEnergy()), false); }
                    return 1;
                })))
                .then(literal("tier").then(argument("n", IntegerArgumentType.integer(1,16)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof NanoFabricatorBlockEntity x) { x.setTier(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a等级 " + x.getTier()), false); }
                    return 1;
                })))
            );
        });
    }
    private Nano1Events() {}
}
'''
    open(f"{base}/Nano1Events.java","w",encoding='utf-8',newline='\n').write(ev); print('  wrote Nano1Events.java')

    patch("fabric-1.20.1/src/main/java/com/owner/techdemo/TechDemo.java",
          "        com.owner.techdemo.demo1.Demo1Events.register();",
          "        com.owner.techdemo.demo1.Demo1Events.register();\n\n        // 1.2 Alpha 1 build13a: 纳米科技与分子制造\n        com.owner.techdemo.nano1.Nano1Blocks.register();\n        com.owner.techdemo.nano1.Nano1BlockEntities.register();\n        com.owner.techdemo.nano1.Nano1Events.register();")
    print("nano1 bootstrap done")


if __name__ == "__main__": main()
