package com.owner.techdemo.a5deepspace.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a5deepspace.A5BlockEntities;
import com.owner.techdemo.a5deepspace.A5DeepSpace;
import com.owner.techdemo.a5deepspace.A5Items;
import com.owner.techdemo.fluid220b.Fluid220bBlocks;
import com.owner.techdemo.fluid220b.FluidGrid;
import com.owner.techdemo.fluid220b.FluidNode;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 5 — 同位素分离塔（接入 220b 流体网，FluidNode）。
 *
 * <p>真实从邻接流体网抽取重水（a5d_heavy_water），以 18 kW 市电电解/分离：
 * 每 20 tick 消耗 128 mB 重水产出 1 支氘棒；每 8 次分离额外增殖 1 支氚棒
 * （锂-6 中子俘获）；库存中的氚棒还会按 12.3 年半衰期缓慢 β 衰变为氦-3。
 */
public final class IsotopeSeparatorBlockEntity extends A5MachineBlockEntity implements FluidNode {

    public static final double RATED_KW = 18.0;
    public static final int CYCLE_TICKS = 20;
    public static final int HEAVY_WATER_PER_CYCLE = 128;
    public static final int CAPACITY_MB = 4096;

    public int heavyWaterMb = 0;
    public int cycles = 0;
    public int tritiumCells = 0;
    public int helium3Cells = 0;

    public IsotopeSeparatorBlockEntity(BlockPos pos, BlockState state) {
        super(A5BlockEntities.ISOTOPE_SEPARATOR, pos, state, 3);
    }

    @Override protected double ratedKw() { return RATED_KW; }

    @Override public String sideFluid(World world, BlockPos pos, Direction toward) { return A5DeepSpace.FLUID_HEAVY_WATER; }
    @Override public int sideAmount(World world, BlockPos pos, Direction toward) { return heavyWaterMb; }
    @Override public double sidePressure(World world, BlockPos pos, Direction toward) {
        return 30.0 + 120.0 * heavyWaterMb / CAPACITY_MB;
    }
    @Override public int drainSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (!A5DeepSpace.FLUID_HEAVY_WATER.equals(id)) return 0;
        int got = Math.min(mb, heavyWaterMb);
        heavyWaterMb -= got;
        if (got > 0) markDirty();
        return got;
    }
    @Override public int fillSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (!A5DeepSpace.FLUID_HEAVY_WATER.equals(id)) return 0;
        int got = Math.min(mb, CAPACITY_MB - heavyWaterMb);
        heavyWaterMb += got;
        if (got > 0) markDirty();
        return got;
    }

    public static void tick(World world, BlockPos pos, BlockState state, IsotopeSeparatorBlockEntity be) {
        if (world.isClient || !(world instanceof net.minecraft.server.world.ServerWorld sw)) return;
        if (!be.gridReady()) { be.lastPowerKw = 0.0; return; }
        be.lastPowerKw = RATED_KW;
        // 从邻接流体网真实抽取重水（物料守恒）
        int need = Math.min(HEAVY_WATER_PER_CYCLE * 2, CAPACITY_MB - be.heavyWaterMb);
        if (need > 0) {
            for (Direction d : Direction.values()) {
                BlockPos np = pos.offset(d);
                if (Fluid220bBlocks.isFluid(sw.getBlockState(np).getBlock())) {
                    int got = FluidGrid.at(sw, np).consume(sw, A5DeepSpace.FLUID_HEAVY_WATER, need);
                    if (got > 0) { be.heavyWaterMb += got; need -= got; if (need <= 0) break; }
                }
            }
        }
        be.progress++;
        if (be.progress >= CYCLE_TICKS) {
            be.progress = 0;
            if (be.heavyWaterMb >= HEAVY_WATER_PER_CYCLE && be.store(new ItemStack(A5Items.DEUTERIUM_CELL))) {
                be.heavyWaterMb -= HEAVY_WATER_PER_CYCLE;
                be.cycles++;
                if (be.cycles % 8 == 0 && be.store(new ItemStack(A5Items.TRITIUM_CELL))) {
                    be.tritiumCells++;
                }
                be.markDirty();
            }
        }
        // 氚 β 衰变 → 氦-3（每 4000 tick 1 支，模拟 12.3 年半衰期的游戏化时间尺度）
        if (be.workTicks++ % 4000 == 0 && be.getStack(1).getCount() > 0
                && be.store(new ItemStack(A5Items.HELIUM3_CELL))) {
            be.getStack(1).decrement(1);
            be.helium3Cells++;
            be.markDirty();
        }
    }

    private boolean store(ItemStack stack) {
        int slot = stack.isOf(A5Items.DEUTERIUM_CELL) ? 0
                : stack.isOf(A5Items.TRITIUM_CELL) ? 1 : 2;
        ItemStack cur = getStack(slot);
        if (cur.isEmpty()) { setStack(slot, stack); return true; }
        if (ItemStack.canCombine(cur, stack) && cur.getCount() < cur.getMaxCount()) {
            cur.increment(1);
            return true;
        }
        return false;
    }

    public int signal() {
        return (int) Units.clamp(Math.round(15.0 * heavyWaterMb / CAPACITY_MB), 0, 15);
    }

    public String statusLine() {
        return "§b[同位素分离塔] §7电耗 §f" + Units.power(lastPowerKw)
                + " §7| 重水 §f" + Units.volume(heavyWaterMb) + "/" + Units.volume(CAPACITY_MB)
                + " §7| 氘棒 §f" + getStack(0).getCount()
                + " §7| 氚棒 §f" + getStack(1).getCount()
                + " §7| 氦-3 §f" + getStack(2).getCount()
                + " §7| 增殖循环 §f" + cycles;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        heavyWaterMb = (int) Units.clamp(nbt.getInt("heavyWaterMb"), 0, CAPACITY_MB);
        cycles = nbt.getInt("cycles");
        tritiumCells = nbt.getInt("tritiumCells");
        helium3Cells = nbt.getInt("helium3Cells");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("heavyWaterMb", heavyWaterMb);
        nbt.putInt("cycles", cycles);
        nbt.putInt("tritiumCells", tritiumCells);
        nbt.putInt("helium3Cells", helium3Cells);
    }
}
