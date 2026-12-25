package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.A4BlockEntities;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Alpha 4 — 砷化镓太阳能阵列：按太阳高度角向 220V 市电网真实供电。 */
public final class SolarArrayBlockEntity extends A4MachineBlockEntity {

    /** 峰值感应电动势 (V) */
    public static final double PEAK_V = 220.0;
    /** 峰值额定电流 (A)，约 1.76 kW */
    public static final double PEAK_A = 8.0;
    /** 面积 (m²) × 光照 1000 W/m² × 效率 22% ≈ 2.64 kW，逆变器限幅 1.76 kW */

    public double lastSun = 0.0;

    public SolarArrayBlockEntity(BlockPos pos, BlockState state) {
        super(A4BlockEntities.SOLAR_ARRAY, pos, state, 0);
    }

    @Override protected double ratedKw() { return 0.0; }

    @Override
    public double mainsDemand(World world, BlockPos pos) { return 0.0; }

    @Override
    public double mainsSourceEmf(World world, BlockPos pos) {
        if (!enabled || world == null) return 0.0;
        return PEAK_V * sunFactor(world);
    }

    @Override
    public double mainsSourceAmps(World world, BlockPos pos) {
        if (!enabled || world == null) return 0.0;
        return PEAK_A * sunFactor(world);
    }

    private double sunFactor(World world) {
        double angle = world.getSkyAngle(world.getTime());
        double elev = Math.sin(angle * 2.0 * Math.PI); // 0 日出 → 1 正午 → 0 日落 → -1 午夜
        if (elev <= 0.0) return 0.0;
        boolean rain = world.isRaining();
        return Units.clamp(elev, 0.0, 1.0) * (rain ? 0.35 : 1.0);
    }

    public static void tick(World world, BlockPos pos, BlockState state, SolarArrayBlockEntity be) {
        if (world.isClient) return;
        be.lastSun = be.sunFactor(world);
        be.lastPowerKw = be.mainsSourceEmf(world, pos) * be.mainsSourceAmps(world, pos) / 1000.0;
    }

    public String statusLine() {
        return "§b[太阳能阵列] §7光照 §f" + Units.fmt(lastSun * 100, 0) + "%"
                + " §7| 并网 §f" + Units.volt(lastSun * PEAK_V)
                + " × " + Units.amp(lastSun * PEAK_A)
                + " §7| 功率 §f" + Units.power(lastPowerKw);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        lastSun = nbt.getDouble("lastSun");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("lastSun", lastSun);
    }
}
