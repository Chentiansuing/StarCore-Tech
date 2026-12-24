package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.fluid220b.FluidGrid;
import com.owner.techdemo.fluid220b.entity.ConverterBlockEntity;
import com.owner.techdemo.thermal301a.Thermal301a;
import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import com.owner.techdemo.thermal301a.ThermalGrid;
import com.owner.techdemo.thermal301a.ThermalNode;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 热交换器：热网 → 流体网耦合器。
 * 背面进 1000 mB 水 + 消耗热网 150 kJ（≥180°C）→ 正面产出 1000 mB 高压蒸汽（+120 kPa）。
 * 继承 220b 转换器，水/蒸汽两面严格隔离，且与蒸汽轮机发电闭环兼容。
 */
public class HeatExchangerBlockEntity extends ConverterBlockEntity implements ThermalNode {
    private double temp = Thermal301a.AMBIENT;
    private static final double HEAT_CAP = 8.0;

    public HeatExchangerBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.HEAT_EXCHANGER, pos, state);
    }

    public double getTemp() { return temp; }

    @Override public String inputFluid() { return Fluid220b.WATER; }
    @Override public String outputFluid() { return Fluid220b.STEAM; }
    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }

    @Override public double sideTemperature(World world, BlockPos pos, Direction toward) { return temp; }
    @Override public double thermalTemp() { return temp; }
    @Override public double thermalCapacity() { return HEAT_CAP; }
    @Override public double extractHeat(World world, BlockPos pos, double kj) {
        double avail = Math.max(0.0, temp - Thermal301a.AMBIENT) * HEAT_CAP;
        double got = Math.min(avail, kj);
        if (got > 1e-9) { temp -= got / HEAT_CAP; markDirty(); }
        return got;
    }
    @Override public double injectHeat(World world, BlockPos pos, double kj) {
        double room = Math.max(0.0, Thermal301a.MAX_TEMP - temp) * HEAT_CAP;
        double put = Math.min(room, kj);
        if (put > 1e-9) { temp += put / HEAT_CAP; markDirty(); }
        return put;
    }

    public static void tick(World world, BlockPos pos, BlockState state, HeatExchangerBlockEntity be) {
        if (world.isClient || world.getTime() % 40 != 0) return;
        ThermalGrid.Grid tg = ThermalGrid.at(world, pos);
        if (tg.temperatureAt(pos) < 180.0) return;
        FluidGrid.Grid in = FluidGrid.at(world, pos.offset(be.inputSide(world, pos)));
        if (!in.hasFluid(Fluid220b.WATER) || in.peakPressure < 60.0) return;
        double heat = tg.extract(world, 150.0);
        if (heat < 149.0) return;
        int water = in.consume(world, Fluid220b.WATER, 1000);
        if (water != 1000) { tg.inject(world, heat); return; }
        if (!be.produce(1000)) {
            be.fillSide(world, pos, be.inputSide(world, pos), Fluid220b.WATER, water);
            tg.inject(world, heat);
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("thermalTemp", temp);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        temp = nbt.getDouble("thermalTemp");
    }
}
