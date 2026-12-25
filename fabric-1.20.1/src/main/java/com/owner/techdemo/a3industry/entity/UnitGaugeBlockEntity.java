package com.owner.techdemo.a3industry.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.fluid220b.FluidGrid;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** 1.3 Alpha 3 — 多单位仪表：把周围市电 / 流体 / 热工 / 机械 / 载具读数统一为 SI 单位显示。 */
public final class UnitGaugeBlockEntity extends BlockEntity {

    public int signal = 0;
    private int timer = 0;

    public UnitGaugeBlockEntity(BlockPos pos, BlockState state) {
        super(com.owner.techdemo.a3industry.A3BlockEntities.UNIT_GAUGE, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, UnitGaugeBlockEntity be) {
        if (world.isClient || ++be.timer < 20) return;
        be.timer = 0;
        be.signal = (int) Units.clamp(be.health() * 15.0, 0, 15);
    }

    private double health() {
        double sum = 0;
        int n = 0;
        MainsGrid.Grid mains = MainsGrid.at(world, pos);
        if (mains != null && mains.energized()) { sum += mains.busVoltage / MainsGrid.NOMINAL_V; n++; }
        FluidGrid.Grid fluid = FluidGrid.at(world, pos);
        if (fluid != null && fluid.peakPressure > 0) { sum += Math.min(1.0, fluid.peakPressure / 300.0); n++; }
        ThermalGrid.Grid heat = ThermalGrid.at(world, pos);
        if (heat != null && heat.peakTemp > 21.0) { sum += Math.min(1.0, heat.peakTemp / 1200.0); n++; }
        return n == 0 ? 0.0 : sum / n;
    }

    /** 扫描 6 邻 + 自身，汇总所有网络的统一 SI 读数。 */
    public List<String> report() {
        List<String> lines = new ArrayList<>();
        lines.add("§b=== 多单位仪表 · SI 实时读数 ===");
        MainsGrid.Grid mains = null;
        FluidGrid.Grid fluid = null;
        ThermalGrid.Grid heat = null;
        TorqueShaftBlockEntity shaft = null;
        DynoBlockEntity dyno = null;
        for (BlockPos p : nearby()) {
            BlockEntity be = world.getBlockEntity(p);
            if (mains == null && be instanceof com.owner.techdemo.mains58z.MainsDevice) mains = MainsGrid.at(world, p);
            if (fluid == null && (be instanceof com.owner.techdemo.fluid220b.FluidNode
                    || be instanceof com.owner.techdemo.fluid220b.entity.FluidMachineBlockEntity)) fluid = FluidGrid.at(world, p);
            if (heat == null && (be instanceof com.owner.techdemo.thermal301a.ThermalNode
                    || be instanceof com.owner.techdemo.thermal301a.entity.ThermalMachineBlockEntity)) heat = ThermalGrid.at(world, p);
            if (shaft == null && be instanceof TorqueShaftBlockEntity s && s.rpm > 0) shaft = s;
            if (dyno == null && be instanceof DynoBlockEntity d && d.mechKw > 0) dyno = d;
        }
        if (mains != null) lines.add("§7市电 §f" + Units.volt(mains.busVoltage)
                + " §7| 电流 §f" + Units.amp(mains.current)
                + " §7| 功率 §f" + Units.watt(mains.powerW)
                + " §7| 供电/需求 §f" + Units.amp(mains.supplyA) + " / " + Units.amp(mains.demandA));
        if (fluid != null) lines.add("§7流体 §f" + Units.pressure(fluid.peakPressure)
                + " §7| 介质 §f" + (fluid.fluid.isEmpty() ? "无" : fluid.fluid)
                + " §7| 存量 §f" + Units.volume(fluid.supplyMb));
        if (heat != null) lines.add("§7热工 §f" + Units.temp(heat.peakTemp)
                + " §7| 蓄热 §f" + Units.energy(heat.heatKj)
                + " §7| 已抽热 §f" + Units.energy(heat.consumedKj));
        if (shaft != null) lines.add("§7机械 §f" + Units.rpm(shaft.rpm)
                + " §7| 扭矩 §f" + Units.torque(shaft.torqueNm)
                + " §7| 功率 §f" + Units.power(shaft.powerKw()));
        if (dyno != null) lines.add("§7测功 §f" + Units.power(dyno.mechKw)
                + " §7→ 并网 §f" + Units.power(dyno.electricKw()));
        List<AbstractVehicleEntity> vehicles = world.getEntitiesByClass(AbstractVehicleEntity.class,
                new net.minecraft.util.math.Box(pos).expand(8.0), v -> true);
        for (AbstractVehicleEntity v : vehicles) {
            lines.add("§7载具 §f" + Units.speed(v.speedMs) + " §7| 电芯 §f" + Units.kwh(v.energyKwh)
                    + " §7| 里程 §f" + Units.distance(v.odometerKm * 1000.0));
        }
        if (lines.size() == 1) lines.add("§7周围未接入任何测量网络。将仪表贴近市电/流体/导热管/传动轴放置。");
        return lines;
    }

    private List<BlockPos> nearby() {
        List<BlockPos> out = new ArrayList<>();
        out.add(pos);
        for (Direction d : Direction.values()) out.add(pos.offset(d));
        for (Direction d : Direction.values()) out.add(pos.offset(d).up());
        return out;
    }
}
