package com.owner.techdemo.a6semiconductor.entity;

import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.A6BlockEntities;
import com.owner.techdemo.a6semiconductor.A6Items;
import com.owner.techdemo.a6semiconductor.A6Semiconductor;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 6 — 先进封装台（2.5D / TSV 封装）。
 *
 * <p>真实消耗 1 颗良品裸片 + 1 份导热界面材料 (TIM)，以 2.0 kW 市电完成 24 tick
 * 封装并排热 8 kJ，产出携带制程节点 NBT 的先进逻辑芯片。
 */
public final class PackagerBlockEntity extends A6MachineBlockEntity {

    public static final double RATED_KW = 2.0;
    public static final int CYCLE_TICKS = 24;
    public static final int TECH_IDX = 18; // a6s_fab

    public int packaged = 0;

    public PackagerBlockEntity(BlockPos pos, BlockState state) {
        super(A6BlockEntities.PACKAGER, pos, state, 3);
    }

    @Override protected double ratedKw() { return enabled ? RATED_KW : 0.0; }

    public static void tick(World world, BlockPos pos, BlockState state, PackagerBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        A3Tech tech = A3Tech.get(sw);
        if (!tech.has(TECH_IDX)) { be.lastPowerKw = 0.0; be.progress = 0; return; }
        if (!be.gridReady()) { be.lastPowerKw = 0.0; return; }
        ItemStack die = be.getStack(0);
        ItemStack tim = be.getStack(1);
        if (!die.isOf(A6Items.DIE_GOOD) || !tim.isOf(A6Items.THERMAL_INTERFACE)
                || A6Semiconductor.nodeOf(die) <= 0) {
            be.lastPowerKw = 0.0;
            be.progress = 0;
            return;
        }
        be.lastPowerKw = RATED_KW;
        be.progress++;
        be.workTicks++;
        if (be.progress >= CYCLE_TICKS) {
            be.progress = 0;
            be.getStack(0).decrement(1);
            be.getStack(1).decrement(1);
            ItemStack chip = A6Semiconductor.stamp(new ItemStack(A6Items.LOGIC_CHIP, 1),
                    A6Semiconductor.nodeOf(die), A6Semiconductor.STAGE_READY, A6Semiconductor.doseOf(die));
            if (!be.pushOutput(chip)) {
                ItemStack out = be.getStack(2);
                if (out.isEmpty()) be.setStack(2, chip);
                else out.increment(1);
            }
            dumpHeat(sw, pos, 8.0);
            be.packaged++;
            be.markDirty();
        } else if (be.workTicks % 40 == 0) {
            be.markDirty();
        }
    }

    public String statusLine() {
        A3Tech tech = world instanceof ServerWorld sw ? A3Tech.get(sw) : null;
        return "§b[先进封装台] §7功率 §f" + Units.power(lastPowerKw)
                + " §7| 进度 §f" + progress + "/" + CYCLE_TICKS
                + " §7| 已封装芯片 §f" + packaged
                + " §7| 科技 §f" + A3Tech.NAMES[TECH_IDX]
                + (tech == null || tech.has(TECH_IDX) ? " §a✔" : " §c✖")
                + " §7| 槽0良品裸片 + 槽1导热界面材料";
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        packaged = nbt.getInt("packaged");
    }

    @Override public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("packaged", packaged);
    }
}
