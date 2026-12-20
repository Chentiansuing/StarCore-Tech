package com.owner.techdemo.frontier2.entity;

import com.owner.techdemo.frontier2.Frontier2BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1 build20a — 旋转传动轴（角速度动画 + 链式联动）。
 *
 * 一根主动轴由红石信号驱动旋转，相邻的轴会链式传递转速（每格衰减）。
 * angle 持续累加，客户端据此渲染旋转与火花粒子——真正"看得见在动"的机械。
 */
public class RotaryShaftBlockEntity extends BlockEntity {

    private float angle = 0f;
    private float rpm = 0f;
    private boolean powered = false;

    public RotaryShaftBlockEntity(BlockPos pos, BlockState state) {
        super(Frontier2BlockEntities.SHAFT, pos, state);
    }

    public float getAngle() { return angle; }
    public float getRpm() { return rpm; }
    public boolean isSpinning() { return rpm > 0.01f; }

    public static void tick(World world, BlockPos pos, BlockState state, RotaryShaftBlockEntity be) {
        if (world.isClient) return;
        // 主动轴：被红石供电则为动力源（最高转速）
        boolean redstone = world.isReceivingRedstonePower(pos);
        float target;
        if (redstone) {
            target = 1.0f;
        } else {
            // 从相邻轴继承转速（链式衰减 0.82）
            target = 0f;
            for (Direction d : Direction.values()) {
                BlockEntity n = world.getBlockEntity(pos.offset(d));
                if (n instanceof RotaryShaftBlockEntity other && other != be) {
                    target = Math.max(target, other.rpm * 0.82f);
                }
                // build109a 功能更新：从高速马达/蒸汽轮机等 IRotarySource 继承转速
                if (n instanceof com.owner.techdemo.api.IRotarySource src && n != be) {
                    target = Math.max(target, src.getOutputRpm());
                }
            }
        }
        // 平滑趋近目标转速
        be.rpm += (target - be.rpm) * 0.15f;
        if (be.rpm < 0.01f) be.rpm = 0f;
        be.angle = (be.angle + be.rpm * 12f) % 360f;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putFloat("rpm", rpm);
        nbt.putFloat("angle", angle);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rpm = nbt.getFloat("rpm");
        angle = nbt.getFloat("angle");
    }
}
