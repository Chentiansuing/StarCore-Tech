package com.owner.techdemo.highspeed.entity;

import com.owner.techdemo.highspeed.HighSpeedBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 109a — 惯性飞轮。储存旋转动能，断电后惯性维持传动。
 * 从相邻的高速马达/传动部件继承转速并处理，实现 IRotarySource 可继续向下传递。
 */
public class FlywheelBlockEntity extends BlockEntity implements com.owner.techdemo.api.IRotarySource {

    private float rpm = 0f;
    private float sourceRpm = 0f;
    private float angle = 0f;
    private int stored = 0;

    public FlywheelBlockEntity(BlockPos pos, BlockState state) {
        super(HighSpeedBlockEntities.FLYWHEEL, pos, state);
    }

    @Override public float getOutputRpm() { return rpm; }
    public float getAngle() { return angle; }
    public boolean isRunning() { return rpm > 0.01f; }

    public static void tick(World world, BlockPos pos, BlockState state, FlywheelBlockEntity be) {
        if (world.isClient) return;
        // 从相邻旋转动力源/传动部件收集最大转速
        float src = 0f;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof com.owner.techdemo.api.IRotarySource s && n != be) {
                src = Math.max(src, s.getOutputRpm());
            }
            if (n instanceof FlywheelBlockEntity && n != be) {
                src = Math.max(src, ((FlywheelBlockEntity) n).rpm * 0.9f);
            }
        }
        be.sourceRpm = src;

        // 飞轮：储能，转速越高储能越多，断电后缓慢释放维持传动
        float target = be.sourceRpm;
        if (target < be.rpm) target = be.rpm * 0.97f; // 惯性缓释
        be.rpm += (target - be.rpm) * 0.1f;
        be.stored = (int)(be.rpm * 100);
        be.angle = (be.angle + be.rpm * 16f) % 360f;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putFloat("rpm", rpm);
        nbt.putFloat("angle", angle);
        nbt.putInt("stored", stored);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rpm = nbt.getFloat("rpm");
        angle = nbt.getFloat("angle");
        stored = nbt.getInt("stored");
    }
}
