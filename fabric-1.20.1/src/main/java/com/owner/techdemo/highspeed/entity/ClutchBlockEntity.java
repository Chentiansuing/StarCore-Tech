package com.owner.techdemo.highspeed.entity;

import com.owner.techdemo.highspeed.HighSpeedBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 109a — 电磁离合器。红石信号控制传动接合/断开。
 * 从相邻的高速马达/传动部件继承转速并处理，实现 IRotarySource 可继续向下传递。
 */
public class ClutchBlockEntity extends BlockEntity implements com.owner.techdemo.api.IRotarySource {

    private float rpm = 0f;
    private float sourceRpm = 0f;
    private float angle = 0f;
    private boolean engaged = false;

    public ClutchBlockEntity(BlockPos pos, BlockState state) {
        super(HighSpeedBlockEntities.CLUTCH, pos, state);
    }

    @Override public float getOutputRpm() { return rpm; }
    public float getAngle() { return angle; }
    public boolean isRunning() { return rpm > 0.01f; }

    public static void tick(World world, BlockPos pos, BlockState state, ClutchBlockEntity be) {
        if (world.isClient) return;
        // 从相邻旋转动力源/传动部件收集最大转速
        float src = 0f;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof com.owner.techdemo.api.IRotarySource s && n != be) {
                src = Math.max(src, s.getOutputRpm());
            }
            if (n instanceof ClutchBlockEntity && n != be) {
                src = Math.max(src, ((ClutchBlockEntity) n).rpm * 0.9f);
            }
        }
        be.sourceRpm = src;

        // 离合器：红石信号控制是否接合（有信号才传递转速）
        boolean engaged = world.isReceivingRedstonePower(pos);
        float target = engaged ? be.sourceRpm : 0f;
        be.rpm += (target - be.rpm) * 0.25f;
        be.engaged = engaged;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putFloat("rpm", rpm);
        nbt.putFloat("angle", angle);
        nbt.putBoolean("engaged", engaged);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rpm = nbt.getFloat("rpm");
        angle = nbt.getFloat("angle");
        engaged = nbt.getBoolean("engaged");
    }
}
