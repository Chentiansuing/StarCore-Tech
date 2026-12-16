#!/usr/bin/env python3
"""build302a Ore Processing & Chemical Industry (pure tech). 10 block entities.
Single version 1.20.1. All IDs pre-checked unique (mk2/adv for renamed clashes).
"""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha1f"
os.makedirs(base + "/entity", exist_ok=True)

def w(rel, content):
    open(os.path.join(base, rel), "w", encoding="utf-8", newline="\n").write(content)
    print("  wrote", rel)

HEAD = '''package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

'''

def entity(cls, be, desc, fields, tick, methods="", inv=False):
    fdecl="\n".join(f"    private {t} {n} = {d};" for n,t,d in fields)
    reads="\n".join(f"        this.{n} = nbt.{'getBoolean' if t=='boolean' else 'getInt'}(\"{n}\");" for n,t,d in fields)
    writes="\n".join(f"        nbt.put{'Boolean' if t=='boolean' else 'Int'}(\"{n}\", {n});" for n,t,d in fields)
    invdecl="    public final SimpleInventory inventory = new SimpleInventory(9);\n" if inv else ""
    invr="        if (nbt.contains(\"Inventory\", 9)) inventory.readNbtList(nbt.getList(\"Inventory\", 10));\n" if inv else ""
    invw="        nbt.put(\"Inventory\", inventory.toNbtList());\n" if inv else ""
    return HEAD + f'''/** build302a: {desc} */
public class {cls} extends BlockEntity {{
{invdecl}{fdecl}{methods}
    public {cls}(BlockPos pos, BlockState state) {{ super({be}, pos, state); }}

    public static void tick(World world, BlockPos pos, BlockState state, {cls} be) {{
        if (world.isClient) return;
{tick}
    }}

    @Override protected void writeNbt(NbtCompound nbt) {{
        super.writeNbt(nbt);
{invw}{writes}
    }}
    @Override public void readNbt(NbtCompound nbt) {{
        super.readNbt(nbt);
{invr}{reads}
    }}
}}
'''

def consume_input(be, needle):
    return f'''        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty()) return;
        if (!net.minecraft.registry.Registries.ITEM.getId(in.getItem()).getPath().contains("{needle}")) return;'''

# 1 洗矿机：ore -> concentrate（消耗输入+进度）
w("entity/OreWasherBlockEntity.java", entity(
 "OreWasherBlockEntity","Alpha1fBlockEntities.ORE_WASHER",
 "洗矿机 - 洗矿石产精矿粉（每 5 件 ore -> 1 concentrate）",
 [("progress","int","0"),("washed","int","0")],
 '''        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty()) return;
        String path = net.minecraft.registry.Registries.ITEM.getId(in.getItem()).getPath();
        if (!path.contains("ore")) return;
        be.progress += 100;
        if (be.progress >= 1000) {
            be.progress = 0; in.decrement(1);
            be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","ore_concentrate"))));
            be.washed++; be.markDirty();
        }''',
 '''    public int getProgress() { return progress; }
    public int getWashed() { return washed; }''', inv=True))

# 2 振动筛：concentrate -> crystal_shard
w("entity/OreSifterBlockEntity.java", entity(
 "OreSifterBlockEntity","Alpha1fBlockEntities.ORE_SIFTER",
 "振动筛 - 筛精矿粉产晶体碎片",
 [("progress","int","0"),("sifted","int","0")],
 '''        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty() || !net.minecraft.registry.Registries.ITEM.getId(in.getItem()).getPath().contains("concentrate")) return;
        be.progress += 50;
        if (be.progress >= 1000) {
            be.progress = 0; in.decrement(1);
            be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","crystal_shard"))));
            be.sifted++; be.markDirty();
        }''',
 '''    public int getProgress() { return progress; }
    public int getSifted() { return sifted; }''', inv=True))

# 3 矿石富集机 mk2：ore -> purified_ingot（高阶，吃能量）
w("entity/OreEnricherMk2BlockEntity.java", entity(
 "OreEnricherMk2BlockEntity","Alpha1fBlockEntities.ORE_ENRICHER_MK2",
 "矿石富集机 MK2 - 精矿粉 + 能量 -> 提纯锭",
 [("progress","int","0"),("produced","int","0"),("energy","int","0")],
 '''        be.energy = Math.min(100000, be.energy + 500);
        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty() || !net.minecraft.registry.Registries.ITEM.getId(in.getItem()).getPath().contains("concentrate")) return;
        if (be.energy < 5000) return;
        be.energy -= 5000; be.progress += 200;
        if (be.progress >= 1000) {
            be.progress = 0; in.decrement(1);
            be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","purified_ingot"))));
            be.produced++; be.markDirty();
        }''',
 '''    public int getProgress() { return progress; }
    public int getProduced() { return produced; }
    public int getEnergy() { return energy; }''', inv=True))

# 4 结晶器：crystal_shard -> 累积结晶计数，输出强度
w("entity/CrystallizerBlockEntity.java", entity(
 "CrystallizerBlockEntity","Alpha1fBlockEntities.CRYSTALLIZER",
 "结晶器 - 晶体碎片生长，满临界产出信号",
 [("growth","int","0"),("harvests","int","0")],
 '''        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty() || !net.minecraft.registry.Registries.ITEM.getId(in.getItem()).getPath().contains("crystal")) return;
        be.growth += 10;
        if (be.growth >= 1000) {
            be.growth = 0; in.decrement(1);
            be.harvests++; be.markDirty();
        }
        world.updateComparators(pos, state.getBlock());''',
 '''    public int getGrowth() { return growth; }
    public int getHarvests() { return harvests; }''', inv=True))

# 5 溶液槽：存流体单位（模拟），配按钮/命令注入
w("entity/SolutionTankBlockEntity.java", entity(
 "SolutionTankBlockEntity","Alpha1fBlockEntities.SOLUTION_TANK",
 "溶液槽 - 存储流体单位，支持注入/抽取（命令控制）",
 [("fluid","int","0"),("capacity","int","8000"),("transfers","int","0")],
 '''        // 被动：每 20t 微量蒸发损耗（模拟真实流体系统）
        if (world.getTime() % 200 == 0 && be.fluid > 0) { be.fluid -= 1; be.markDirty(); }''',
 '''    public int getFluid() { return fluid; }
    public int getCapacity() { return capacity; }
    public int getTransfers() { return transfers; }
    public void inject(int amount) { this.fluid = Math.min(capacity, fluid + Math.max(0, amount)); this.transfers++; markDirty(); }
    public int extract(int amount) { int got = Math.min(fluid, Math.max(0, amount)); this.fluid -= got; this.transfers++; markDirty(); return got; }'''))

# 6 化学反应釜：两种物品合成，累积反应
w("entity/ChemicalReactorBlockEntity.java", entity(
 "ChemicalReactorBlockEntity","Alpha1fBlockEntities.CHEMICAL_REACTOR",
 "化学反应釜 - 催化 + 矿石 -> 反应产物（累积反应次数）",
 [("progress","int","0"),("reactions","int","0")],
 '''        ItemStack cat = be.inventory.getStack(0);
        ItemStack ore = be.inventory.getStack(1);
        if (cat.isEmpty() || ore.isEmpty()) return;
        if (!net.minecraft.registry.Registries.ITEM.getId(cat.getItem()).getPath().contains("catalyst")) return;
        be.progress += 25;
        if (be.progress >= 1000) {
            be.progress = 0; ore.decrement(1);
            be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","ore_concentrate")), 2));
            be.reactions++; be.markDirty();
        }''',
 '''    public int getProgress() { return progress; }
    public int getReactions() { return reactions; }''', inv=True))

# 7 蒸馏塔：提纯流体，输出纯度等级
w("entity/DistillationTowerBlockEntity.java", entity(
 "DistillationTowerBlockEntity","Alpha1fBlockEntities.DISTILLATION_TOWER",
 "蒸馏塔 - 提升溶液纯度，输出纯度等级 0-15",
 [("purity","int","0"),("distilled","int","0")],
 '''        if (world.getTime() % 40 != 0) return;
        BlockEntity below = world.getBlockEntity(pos.down());
        if (below instanceof SolutionTankBlockEntity tank && tank.getFluid() > 0) {
            int got = tank.extract(10);
            be.purity = Math.min(15, be.purity + got);
            be.distilled += got; be.markDirty();
        }
        world.updateComparators(pos, state.getBlock());''',
 '''    public int getPurity() { return purity; }
    public int getDistilled() { return distilled; }'''))

# 8 流体混合器：混合比例
w("entity/FluidMixerBlockEntity.java", entity(
 "FluidMixerBlockEntity","Alpha1fBlockEntities.FLUID_MIXER",
 "流体混合器 - 混合两路溶液，输出混合均匀度",
 [("ratioA","int","50"),("mix","int","0"),("batches","int","0")],
 '''        if (world.getTime() % 40 != 0) return;
        be.mix = Math.min(100, be.mix + 5);
        if (be.mix >= 100) { be.mix = 0; be.batches++; be.markDirty(); }
        world.updateComparators(pos, state.getBlock());''',
 '''    public int getRatioA() { return ratioA; }
    public void setRatioA(int v) { this.ratioA = Math.max(0,Math.min(100,v)); markDirty(); }
    public int getMix() { return mix; }
    public int getBatches() { return batches; }'''))

# 9 气体液化器：气体->液体，压力模型
w("entity/GasLiquefierBlockEntity.java", entity(
 "GasLiquefierBlockEntity","Alpha1fBlockEntities.GAS_LIQUEFIER",
 "气体液化器 - 加压液化，压力越高产液越快",
 [("pressure","int","0"),("liquid","int","0"),("cycles","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int power = world.getReceivedRedstonePower(pos);
        be.pressure = Math.min(100, be.pressure + power);
        if (be.pressure >= 50) {
            be.pressure -= 50; be.liquid += 100; be.cycles++;
            be.markDirty();
        }''',
 '''    public int getPressure() { return pressure; }
    public int getLiquid() { return liquid; }
    public int getCycles() { return cycles; }'''))

# 10 净化塔 adv：净化溶液，降低杂质
w("entity/PurificationColumnAdvBlockEntity.java", entity(
 "PurificationColumnAdvBlockEntity","Alpha1fBlockEntities.PURIFICATION_COLUMN_ADV",
 "净化塔 ADV - 从下方蒸馏塔取液，提纯产出 purified_ingot",
 [("impurity","int","100"),("purified","int","0"),("progress","int","0")],
 '''        if (world.getTime() % 40 != 0) return;
        BlockEntity below = world.getBlockEntity(pos.down());
        if (below instanceof DistillationTowerBlockEntity tower && tower.getPurity() > 0) {
            be.impurity = Math.max(0, be.impurity - tower.getPurity());
            be.progress += 10;
            if (be.progress >= 1000) {
                be.progress = 0; be.purified++;
                be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","purified_ingot"))));
                be.markDirty();
            }
        }''',
 '''    public int getImpurity() { return impurity; }
    public int getPurified() { return purified; }
    public int getProgress() { return progress; }''', inv=True))

print("alpha1f chemical entities done (10)")
