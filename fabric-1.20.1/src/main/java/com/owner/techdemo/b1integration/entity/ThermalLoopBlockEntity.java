package com.owner.techdemo.b1integration.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.A6Semiconductor;
import com.owner.techdemo.b1integration.B1Integration;
import com.owner.techdemo.b1integration.IntegrationMechanics;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.thermal301a.Thermal301a;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 Beta 1 — 液冷 CDU 与卡诺余热回收模块（接冷却液网、热网与 220 V 市电并网）。 */
public final class ThermalLoopBlockEntity extends B1MachineBlockEntity {

    public final int kind;
    public double lastHeatKj = 0.0;
    public double lastGenKw = 0.0;
    public double lastDeltaT = 0.0;
    public double totalRecoveredKwh = 0.0;

    public ThermalLoopBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(com.owner.techdemo.b1integration.B1BlockEntities.LOOP, pos, state, 2);
        this.kind = kind;
    }

    @Override
    protected double ratedKw() {
        return kind == B1Integration.HEAT_RECOVERY ? B1Integration.HRE_KW : B1Integration.CDU_KW;
    }

    @Override
    public double mainsSourceEmf(World world, BlockPos pos) {
        return enabled && kind == B1Integration.HEAT_RECOVERY && lastGenKw > 0.001
                ? MainsGrid.NOMINAL_V : 0.0;
    }

    @Override
    public double mainsSourceAmps(World world, BlockPos pos) {
        return enabled && kind == B1Integration.HEAT_RECOVERY && lastGenKw > 0.001
                ? lastGenKw * 1000.0 / MainsGrid.NOMINAL_V : 0.0;
    }

    @Override
    public String statusLine() {
        if (kind == B1Integration.CDU) {
            return "§b[液冷 CDU] §7流量 §f" + Units.fmt(IntegrationMechanics.coolantHeatKw(
                    B1Integration.CDU_FLOW_LPM, lastDeltaT) > 0 ? B1Integration.CDU_FLOW_LPM : 0)
                    + " L/min §7| ΔT §f" + Units.fmt(lastDeltaT) + " K"
                    + " §7| 抽热 §f" + Units.energy(lastHeatKj)
                    + " §7| " + (enabled ? "运行" : "关闭");
        }
        return "§b[余热回收] §7发电 §f" + Units.power(lastGenKw)
                + " §7| 累计 §f" + Units.kwh(totalRecoveredKwh)
                + " §7| 热网取热 §f" + Units.energy(lastHeatKj);
    }

    public static void tick(World world, BlockPos pos, BlockState state, ThermalLoopBlockEntity be) {
        if (world.isClient || !be.enabled) { be.lastPowerKw = 0.0; be.lastGenKw = 0.0; return; }
        ServerWorld sw = (ServerWorld) world;
        if (be.kind == B1Integration.CDU) {
            int got = consumeFluid(sw, pos, A6Semiconductor.FLUID_COOLANT, 2);
            if (got < 2) {
                be.lastPowerKw = 0.0;
                be.lastHeatKj = 0.0;
                be.lastDeltaT = 0.0;
                return;
            }
            be.lastPowerKw = be.gridReady() ? B1Integration.CDU_KW : 0.0;
            double kj = B1Integration.CDU_CAPACITY_KW / 20.0; // 18 kW = 0.9 kJ/tick
            double drawn = drawHeat(sw, pos, kj);
            be.lastHeatKj = drawn;
            be.lastDeltaT = IntegrationMechanics.coolantHeatKw(B1Integration.CDU_FLOW_LPM, 1.0) > 0
                    ? B1Integration.CDU_CAPACITY_KW * (drawn / Math.max(1e-9, kj))
                            / IntegrationMechanics.coolantHeatKw(B1Integration.CDU_FLOW_LPM, 1.0)
                    : 0.0;
            be.workTicks++;
            be.markDirty();
        } else {
            double peak = Thermal301a.AMBIENT;
            boolean found = false;
            for (Direction d : Direction.values()) {
                BlockPos np = pos.offset(d);
                if (com.owner.techdemo.thermal301a.Thermal301aBlocks.isThermal(sw.getBlockState(np).getBlock())) {
                    ThermalGrid.Grid grid = ThermalGrid.at(sw, np);
                    if (grid != null) {
                        peak = Math.max(peak, grid.peakTemp);
                        found = true;
                    }
                }
            }
            if (!found || peak < B1Integration.HRE_INLET_C) {
                be.lastHeatKj = 0.0;
                be.lastGenKw = 0.0;
                return;
            }
            double kj = 1.2;
            double drawn = drawHeat(sw, pos, kj);
            double kwh = IntegrationMechanics.heatRecoveryKwh(drawn, peak + 273.15, B1Integration.AMBIENT_K);
            be.lastHeatKj = drawn;
            be.lastGenKw = kwh / B1Integration.TICK_H;
            be.lastPowerKw = B1Integration.HRE_KW;
            be.totalRecoveredKwh += kwh;
            be.workTicks++;
            be.markDirty();
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        lastHeatKj = nbt.getDouble("lastHeatKj");
        lastGenKw = nbt.getDouble("lastGenKw");
        lastDeltaT = nbt.getDouble("lastDeltaT");
        totalRecoveredKwh = nbt.getDouble("totalRecoveredKwh");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("lastHeatKj", lastHeatKj);
        nbt.putDouble("lastGenKw", lastGenKw);
        nbt.putDouble("lastDeltaT", lastDeltaT);
        nbt.putDouble("totalRecoveredKwh", totalRecoveredKwh);
    }
}
