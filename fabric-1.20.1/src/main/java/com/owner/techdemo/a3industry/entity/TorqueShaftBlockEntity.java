package com.owner.techdemo.a3industry.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.api.IRotarySource;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 3 — 扭矩传动轴：把旧传动系统的 IRotarySource 转换为真实 RPM / N·m / kW 量纲。
 *
 * 1.0 标准转速 = 600 RPM；每经过一格轴传导损耗 2% 扭矩，功率由 P = τ·ω 严格计算。
 */
public final class TorqueShaftBlockEntity extends BlockEntity implements IRotarySource {

    public static final double BASE_RPM = 600.0;
    public static final double SOURCE_TORQUE_NM = 60.0;
    public static final double SHAFT_EFF = 0.98;

    public double rpm = 0.0;
    public double torqueNm = 0.0;

    public TorqueShaftBlockEntity(BlockPos pos, BlockState state) {
        super(com.owner.techdemo.a3industry.A3BlockEntities.TORQUE_SHAFT, pos, state);
    }

    @Override
    public float getOutputRpm() { return (float) (rpm / BASE_RPM); }

    public double powerKw() { return Units.mechKw(torqueNm, rpm); }

    public static void tick(World world, BlockPos pos, BlockState state, TorqueShaftBlockEntity be) {
        if (world.isClient) return;
        double bestRpm = 0.0;
        double bestTorque = 0.0;
        for (Direction d : Direction.values()) {
            BlockEntity other = world.getBlockEntity(pos.offset(d));
            if (other instanceof TorqueShaftBlockEntity shaft) {
                if (shaft.rpm > bestRpm) {
                    bestRpm = shaft.rpm;
                    bestTorque = shaft.torqueNm * SHAFT_EFF;
                }
            } else if (other instanceof IRotarySource src && src.isOutputting()) {
                double candidate = src.getOutputRpm() * BASE_RPM;
                if (candidate > bestRpm) {
                    bestRpm = candidate;
                    bestTorque = SOURCE_TORQUE_NM * Math.min(src.getOutputRpm(), 3.0f);
                }
            }
        }
        be.rpm = bestRpm;
        be.torqueNm = bestTorque;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rpm = nbt.getDouble("rpm");
        torqueNm = nbt.getDouble("torqueNm");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("rpm", rpm);
        nbt.putDouble("torqueNm", torqueNm);
    }

    public String statusLine() {
        return "§b[扭矩传动轴] §f" + Units.rpm(rpm)
                + " §7| 扭矩 §f" + Units.torque(torqueNm)
                + " §7| 机械功率 §f" + Units.power(powerKw());
    }
}
