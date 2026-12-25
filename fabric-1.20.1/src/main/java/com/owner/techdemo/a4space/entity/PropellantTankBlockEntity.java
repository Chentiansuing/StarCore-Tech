package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.A4BlockEntities;
import com.owner.techdemo.a4space.A4Space;
import com.owner.techdemo.fluid220b.FluidNode;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 4 — 推进剂储罐（接入 220b 流体网，FluidNode）。
 *
 * 容量 65536 mB；按压缩推进剂折算：RP-1 0.80 kg/mB、LOX 1.14 kg/mB、LH2 0.24 kg/mB。
 * 温度由低温制冷机通过真实抽热维持；温度高于沸点时液氧/液氢会真实蒸发损失。
 */
public final class PropellantTankBlockEntity extends A4MachineBlockEntity implements FluidNode {

    public static final int CAPACITY_MB = 65536;
    public static final double LOX_BP_C = -183.0;
    public static final double LH2_BP_C = -253.0;
    public static final double RP1_BP_C = 199.0;

    public String fluidId = "";
    public int amountMb = 0;
    public double tempC = 20.0;

    public PropellantTankBlockEntity(BlockPos pos, BlockState state) {
        super(A4BlockEntities.PROPELLANT_TANK, pos, state, 1);
    }

    @Override protected double ratedKw() { return 0.0; }

    /** 每 mB 推进剂质量 (kg/mB)。 */
    public static double kgPerMb(String id) {
        if (A4Space.FLUID_LOX.equals(id)) return 1.14;
        if (A4Space.FLUID_LH2.equals(id)) return 0.24;
        if (A4Space.FLUID_RP1.equals(id)) return 0.80;
        return 0.0;
    }

    public double massKg() { return amountMb * kgPerMb(fluidId); }

    public int spaceMb() { return CAPACITY_MB - amountMb; }

    /** 注入推进剂；仅允许同类或空罐，返回实际注入量。 */
    public int fill(String id, int mb) {
        if (mb <= 0 || id == null || id.isEmpty() || kgPerMb(id) <= 0) return 0;
        if (!amountMbZero() && !fluidId.equals(id)) return 0;
        int got = Math.min(mb, spaceMb());
        if (got <= 0) return 0;
        fluidId = id;
        amountMb += got;
        markDirty();
        return got;
    }

    /** 抽出推进剂，返回实际抽出量。 */
    public int drain(int mb) {
        if (mb <= 0 || amountMb <= 0) return 0;
        int got = Math.min(mb, amountMb);
        amountMb -= got;
        if (amountMb == 0) fluidId = "";
        markDirty();
        return got;
    }

    private boolean amountMbZero() { return amountMb <= 0 || fluidId.isEmpty(); }

    @Override
    public String sideFluid(World world, BlockPos pos, Direction toward) { return fluidId; }

    @Override
    public int sideAmount(World world, BlockPos pos, Direction toward) { return amountMb; }

    @Override
    public double sidePressure(World world, BlockPos pos, Direction toward) {
        return 40.0 + 200.0 * amountMb / CAPACITY_MB;
    }

    @Override
    public int drainSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (!id.isEmpty() && !fluidId.equals(id)) return 0;
        return drain(mb);
    }

    @Override
    public int fillSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        return fill(id, mb);
    }

    public static void tick(World world, BlockPos pos, BlockState state, PropellantTankBlockEntity be) {
        if (world.isClient || !(world instanceof net.minecraft.server.world.ServerWorld sw)) return;
        if (be.amountMb <= 0) { be.tempC += (20.0 - be.tempC) * 0.02; return; }
        // 周围低温制冷机每 20 tick 真实抽热降温
        boolean chilled = false;
        for (Direction d : Direction.values()) {
            BlockPos np = pos.offset(d);
            if (sw.getBlockEntity(np) instanceof CryoCoolerBlockEntity cooler && cooler.isEnabled() && cooler.lastHeatKj > 0) {
                chilled = true;
                break;
            }
        }
        double ambient = 20.0;
        double target = chilled ? (A4Space.FLUID_LH2.equals(be.fluidId) ? -255.0 : -185.0) : ambient;
        be.tempC += (target - be.tempC) * (chilled ? 0.08 : 0.002);
        // 沸腾蒸发：真实损失推进剂，无法通过空壳维持
        double bp = A4Space.FLUID_LOX.equals(be.fluidId) ? LOX_BP_C
                : A4Space.FLUID_LH2.equals(be.fluidId) ? LH2_BP_C : RP1_BP_C;
        if (be.tempC > bp) {
            double excess = be.tempC - bp;
            double boilMb = Math.max(0.0, excess * (A4Space.FLUID_LH2.equals(be.fluidId) ? 0.004 : 0.0015));
            be.drain((int) Math.ceil(boilMb));
            if (be.workTicks++ % 200 == 0) be.markDirty();
        }
    }

    public int signal() {
        return (int) Units.clamp(Math.floor(15.0 * amountMb / CAPACITY_MB), 0, 15);
    }

    public String statusLine() {
        return "§b[推进剂储罐] §7介质 §f" + (fluidId.isEmpty() ? "空" : fluidId)
                + " §7| 存量 §f" + Units.volume(amountMb) + "/" + Units.volume(CAPACITY_MB)
                + " §7| 质量 §f" + Units.mass(massKg())
                + " §7| 温度 §f" + Units.temp(tempC)
                + " §7| 压力 §f" + Units.pressure(sidePressure(null, pos, Direction.UP));
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        fluidId = nbt.getString("fluidId");
        amountMb = (int) Math.max(0, Math.min(CAPACITY_MB, nbt.getInt("amountMb")));
        tempC = nbt.getDouble("tempC");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("fluidId", fluidId);
        nbt.putInt("amountMb", amountMb);
        nbt.putDouble("tempC", tempC);
    }
}
