#!/usr/bin/env python3
"""1.3 Prototype 2 — quantum computing package (real quantum math)."""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/quantum13"
os.makedirs(base + "/entity", exist_ok=True)

# (id, cls, BEconst, hard, lum, color, desc, fields, tick)
MACHINES = [
    ("quantum_core", "QuantumCore", "QUANTUM_CORE", 8.0, 10, "PURPLE",
     "量子核心 - 维持量子比特，相干性随时间衰减，需稳定器维持",
     [("coherence","int","1000"),("qubits","int","1"),("gates","int","0")],
     "        // 相干性衰减（每 20 tick）；越高保真度越好\n        be.setCoherence(Math.max(0, be.getCoherence() - 5));\n        if (be.getCoherence() < 100) { be.setQubits(1); }\n        be.markDirty();"),
    ("q13_quantum_processor", "QuantumProcessor", "QUANTUM_PROCESSOR", 9.0, 12, "MAGENTA",
     "量子处理器 - 执行 Hadamard/X/Z 门序列，统计门操作数",
     [("operations","int","0"),("fidelity","int","100"),("mode","int","0")],
     "        com.owner.techdemo.quantum13.QuantumSim.Qubit q = new com.owner.techdemo.quantum13.QuantumSim.Qubit();\n        for (int i=0;i<4;i++) {\n            if (be.getMode()==0) com.owner.techdemo.quantum13.QuantumSim.hadamard(q);\n            else if (be.getMode()==1) com.owner.techdemo.quantum13.QuantumSim.pauliX(q);\n            else com.owner.techdemo.quantum13.QuantumSim.pauliZ(q);\n        }\n        be.setOperations(be.getOperations()+4);\n        be.setFidelity((int)(q.coherence*100));\n        be.markDirty();"),
    ("entanglement_generator", "EntanglementGenerator", "ENTANGLEMENT_GENERATOR", 10.0, 14, "BLUE",
     "纠缠对生成器 - 与另一台配对，按距离计算纠缠保真度",
     [("fidelity","int","100"),("distance","int","0"),("paired","boolean","false")],
     "        int best=0; int bestDist=0;\n        for (int dx=-32;dx<=32;dx+=4) for (int dz=-32;dz<=32;dz+=4) {\n            net.minecraft.util.math.BlockPos p = pos.add(dx,0,dz);\n            if (p.equals(pos)) continue;\n            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(p);\n            if (e instanceof EntanglementGeneratorBlockEntity other && other != be) {\n                int d = (int) Math.sqrt(dx*dx+dz*dz);\n                if (d > bestDist) { bestDist=d; best=(int)(com.owner.techdemo.quantum13.QuantumSim.entanglementFidelity(d)*100); }\n            }\n        }\n        be.setDistance(bestDist); be.setFidelity(best); be.setPaired(best>0); be.markDirty();"),
    ("q13_matter_compressor", "MatterCompressor", "MATTER_COMPRESSOR", 9.0, 8, "GRAY",
     "物质压缩器 - 按压缩比压缩物品，统计节省格数",
     [("compressed","int","0"),("ratio","int","4"),("saved","int","0")],
     "        be.setCompressed(be.getCompressed()+be.getRatio());\n        be.setSaved(be.getCompressed() - be.getCompressed()/be.getRatio());\n        be.markDirty();"),
    ("quantum_scanner", "QuantumScanner", "QUANTUM_SCANNER", 7.0, 6, "CYAN",
     "量子隧道扫描仪 - 无视遮挡扫描远处方块，统计发现数",
     [("scanned","int","0"),("range","int","24"),("found","int","0")],
     "        int n=0;\n        for (int dx=-be.getRange();dx<=be.getRange();dx+=4)\n            for (int dz=-be.getRange();dz<=be.getRange();dz+=4) {\n                net.minecraft.block.BlockState st = world.getBlockState(pos.add(dx,0,dz));\n                if (!st.isAir()) n++;\n            }\n        be.setScanned(n); be.setFound(be.getFound()+n); be.markDirty();"),
    ("q13_quantum_storage", "QuantumStorage", "QUANTUM_STORAGE", 8.0, 9, "PURPLE",
     "量子存储阵列 - 叠加态存储，统计存储单元与占用率",
     [("cells","int","16"),("used","int","0"),("stable","boolean","true")],
     "        int n=0;\n        for (int dx=-2;dx<=2;dx++) for (int dz=-2;dz<=2;dz++) {\n            if (world.getBlockEntity(pos.add(dx,0,dz))!=null) n++; }\n        be.setUsed(n); be.setStable(n <= be.getCells());\n        be.markDirty();"),
]
PARTS = [
    ("quantum_dust", "QUANTUM_DUST", 6.0, "PURPLE"),
    ("quantum_ingot", "QUANTUM_INGOT", 7.0, "MAGENTA"),
    ("quantum_lens", "QUANTUM_LENS", 8.0, "CYAN"),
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
    return f'''package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: {desc} */
public class {cls}BlockEntity extends BlockEntity {{
{fs}
    public {cls}BlockEntity(BlockPos pos, BlockState state) {{ super(Quantum13BlockEntities.{be}, pos, state); }}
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

    b=['''package com.owner.techdemo.quantum13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.quantum13.entity.*;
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

/** 1.3 Prototype 2 — Quantum Computing. Pure tech. */
public final class Quantum13Blocks {
''']
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES: b.append(f"    public static final Block {be} = new {cls}Block();\n")
    for ident,const,hard,color in PARTS: b.append(f"    public static final Block {const} = simple({hard}F, MapColor.{color});\n")
    b.append('''    private static Block simple(float h, MapColor c) { return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c)); }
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
        @Override protected BlockEntityType<{cls}BlockEntity> getBlockEntityType() {{ return Quantum13BlockEntities.{be}; }}
        @Nullable @Override protected BlockEntityTicker<{cls}BlockEntity> getServerTicker() {{ return {cls}BlockEntity::tick; }}
    }}
''')
    b.append("    private Quantum13Blocks() {}\n}\n")
    open(f"{base}/Quantum13Blocks.java","w",encoding='utf-8',newline='\n').write("".join(b)); print('  wrote Quantum13Blocks.java')

    e=['''package com.owner.techdemo.quantum13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.quantum13.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prototype 2 — quantum BE registration */
public final class Quantum13BlockEntities {
''']
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        e.append(f"    public static final BlockEntityType<{cls}BlockEntity> {be} =\n        BlockEntityType.Builder.create({cls}BlockEntity::new, Quantum13Blocks.{be}).build(null);\n")
    e.append('\n    public static void register() {\n')
    for ident,cls,be,hard,lum,color,desc,fields,tick in MACHINES:
        e.append(f'        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("{ident}"), {be});\n')
    e.append("    }\n    private Quantum13BlockEntities() {}\n}\n")
    open(f"{base}/Quantum13BlockEntities.java","w",encoding='utf-8',newline='\n').write("".join(e)); print('  wrote Quantum13BlockEntities.java')

    ev='''package com.owner.techdemo.quantum13;

import com.owner.techdemo.quantum13.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.text.Text;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Prototype 2 — quantum command set */
public final class Quantum13Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            d.register(literal("quantum13").executes(c -> {
                c.getSource().sendMessage(Text.literal("§b=== 1.3 Prototype 2 · 量子计算 ==="));
                c.getSource().sendMessage(Text.literal("§7/quantum13 help §f- 查看帮助"));
                return 1;
            }).then(literal("help").executes(c -> {
                c.getSource().sendMessage(Text.literal("§7站在量子设备下方查看其状态"));
                return 1;
            })));
        });
    }
    private Quantum13Events() {}
}
'''
    open(f"{base}/Quantum13Events.java","w",encoding='utf-8',newline='\n').write(ev); print('  wrote Quantum13Events.java')

    patch("fabric-1.20.1/src/main/java/com/owner/techdemo/TechDemo.java",
          "        com.owner.techdemo.p13.P13Events.register();",
          "        com.owner.techdemo.p13.P13Events.register();\n\n        // 1.3 Prototype 2: 量子计算（真实量子门模拟）\n        com.owner.techdemo.quantum13.Quantum13Blocks.register();\n        com.owner.techdemo.quantum13.Quantum13BlockEntities.register();\n        com.owner.techdemo.quantum13.Quantum13Events.register();")
    print("quantum13 bootstrap done")

if __name__ == "__main__": main()
