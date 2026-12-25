package com.owner.techdemo.a3industry.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 3 — 测功发电机：读取相邻扭矩轴的 N·m / RPM，按 P = τ·ω 换算机械功率，
 * 再以 90% 效率逆变为 220V 市电并网（机械动力 → 电力闭环）。
 */
public final class DynoBlockEntity extends BlockEntity implements MainsDevice {

    public static final double EFFICIENCY = 0.90;

    public double torqueNm = 0.0;
    public double rpm = 0.0;
    public double mechKw = 0.0;

    public DynoBlockEntity(BlockPos pos, BlockState state) {
        super(com.owner.techdemo.a3industry.A3BlockEntities.DYNO, pos, state);
    }

    public double electricKw() { return mechKw * EFFICIENCY; }

    @Override
    public double mainsSourceEmf(World world, BlockPos pos) { return MainsGrid.NOMINAL_V; }

    @Override
    public double mainsSourceAmps(World world, BlockPos pos) {
        return electricKw() * 1000.0 / MainsGrid.NOMINAL_V;
    }

    public int signal() { return (int) Units.clamp(mechKw / 100.0 * 15.0, 0, 15); }

    public static void tick(World world, BlockPos pos, BlockState state, DynoBlockEntity be) {
        if (world.isClient) return;
        double best = 0.0;
        for (Direction d : Direction.values()) {
            BlockEntity other = world.getBlockEntity(pos.offset(d));
            if (other instanceof TorqueShaftBlockEntity shaft && shaft.powerKw() > best) {
                best = shaft.powerKw();
                be.torqueNm = shaft.torqueNm;
                be.rpm = shaft.rpm;
            }
        }
        if (best == 0.0) { be.torqueNm = 0; be.rpm = 0; }
        be.mechKw = best;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        torqueNm = nbt.getDouble("torqueNm");
        rpm = nbt.getDouble("rpm");
        mechKw = nbt.getDouble("mechKw");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("torqueNm", torqueNm);
        nbt.putDouble("rpm", rpm);
        nbt.putDouble("mechKw", mechKw);
    }

    public String statusLine() {
        return "§b[测功发电机] §f" + Units.torque(torqueNm)
                + " §7× §f" + Units.rpm(rpm)
                + " §7= 机械 §f" + Units.power(mechKw)
                + " §7→ 并网 §f" + Units.power(electricKw())
                + " §7(" + Units.amp(mainsSourceAmps(world, pos)) + ")";
    }
}
