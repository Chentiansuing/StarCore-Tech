package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.A4BlockEntities;
import com.owner.techdemo.thermal301a.ThermalGrid;
import com.owner.techdemo.thermal301a.ThermalNode;
import com.owner.techdemo.thermal301a.Thermal301a;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 4 — 低温制冷机（接市电 10 kW + 热网抽热 2.5 kJ/tick）。
 *
 * 卡诺制冷的逆过程：从相邻热网真实抽走热量（不给热网凭空注热），
 * 使相邻推进剂储罐维持液氧/液氢沸点以下，抑制沸腾蒸发。
 */
public final class CryoCoolerBlockEntity extends A4MachineBlockEntity implements ThermalNode {

    /** 额定电功率 (kW) */
    public static final double RATED_KW = 10.0;
    /** 每 tick 从热网抽走的热量 (kJ) = 10 kW × 0.25 s */
    public static final double HEAT_PER_TICK_KJ = 2.5;

    public double lastHeatKj = 0.0;

    public CryoCoolerBlockEntity(BlockPos pos, BlockState state) {
        super(A4BlockEntities.CRYO_COOLER, pos, state, 0);
    }

    @Override protected double ratedKw() { return RATED_KW; }

    @Override public double sideTemperature(World world, BlockPos pos, Direction toward) { return Thermal301a.AMBIENT; }
    @Override public double thermalTemp() { return Thermal301a.AMBIENT; }
    @Override public double thermalCapacity() { return 0.0; }

    public static void tick(World world, BlockPos pos, BlockState state, CryoCoolerBlockEntity be) {
        if (world.isClient || !(world instanceof net.minecraft.server.world.ServerWorld sw)) return;
        if (!be.gridReady()) { be.lastHeatKj = 0.0; be.lastPowerKw = 0.0; return; }
        double got = ThermalGrid.at(sw, pos).extract(sw, HEAT_PER_TICK_KJ);
        be.lastHeatKj = got;
        be.lastPowerKw = RATED_KW * (got / HEAT_PER_TICK_KJ);
        if (got > 0) be.workTicks++;
    }

    public int signal() {
        return (int) Units.clamp(Math.round(15.0 * lastHeatKj / HEAT_PER_TICK_KJ), 0, 15);
    }

    public String statusLine() {
        return "§b[低温制冷机] §7电耗 §f" + Units.power(lastPowerKw)
                + " §7| 抽热 §f" + Units.energy(lastHeatKj)
                + " §7| 累计抽热 §f" + Units.energy(workTicks * HEAT_PER_TICK_KJ)
                + " §7| 邻接推进剂储罐 " + adjacentTanks();
    }

    private int adjacentTanks() {
        int n = 0;
        if (world == null) return 0;
        for (Direction d : Direction.values()) {
            if (world.getBlockEntity(pos.offset(d)) instanceof PropellantTankBlockEntity) n++;
        }
        return n;
    }
}
