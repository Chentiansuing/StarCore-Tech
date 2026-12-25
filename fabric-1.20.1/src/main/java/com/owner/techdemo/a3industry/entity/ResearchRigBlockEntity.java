package com.owner.techdemo.a3industry.entity;

import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Alpha 3 — 研究装置：真实消耗 8 kW 市电，每 200 tick (1.6 kWh) 产出 1 RP。 */
public final class ResearchRigBlockEntity extends A3MachineBlockEntity {

    public static final int CYCLE_TICKS = 200;
    public static final double RATED_KW = 8.0;

    public ResearchRigBlockEntity(BlockPos pos, BlockState state) {
        super(com.owner.techdemo.a3industry.A3BlockEntities.RESEARCH_RIG, pos, state, 1);
    }

    @Override
    protected double ratedKw() { return RATED_KW; }

    public static void tick(World world, BlockPos pos, BlockState state, ResearchRigBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        if (!be.gridReady()) { be.lastPowerKw = 0; be.progress = 0; return; }
        be.lastPowerKw = RATED_KW;
        be.progress++;
        if (be.progress >= CYCLE_TICKS) {
            be.progress = 0;
            A3Tech.get(sw).addRp(1.0, RATED_KW * CYCLE_TICKS * Units.HOURS_PER_TICK);
            be.workTicks++;
            be.markDirty();
        }
    }

    public int signal() {
        A3Tech tech = world instanceof ServerWorld sw ? A3Tech.get(sw) : null;
        if (tech == null) return 0;
        double frac = tech.rp - Math.floor(tech.rp);
        return (int) Units.clamp(Math.floor(frac * 15.0), 0, 15);
    }

    public String statusLine() {
        A3Tech tech = world instanceof ServerWorld sw ? A3Tech.get(sw) : null;
        return "§b[研究装置] §f" + Units.power(lastPowerKw)
                + " §7| 下一 RP §f" + Math.max(0, CYCLE_TICKS - progress) + " tick"
                + " §7| 累计 §f" + (tech == null ? 0 : Units.fmt(tech.rp)) + " RP"
                + " §7| 耗电 §f" + (tech == null ? 0 : Units.kwh(tech.researchKwh));
    }
}
