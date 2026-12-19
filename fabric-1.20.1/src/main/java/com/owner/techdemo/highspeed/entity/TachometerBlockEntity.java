package com.owner.techdemo.highspeed.entity;

import com.owner.techdemo.highspeed.HighSpeedBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 109a — 转速表。测量并显示传动链转速等级。
 * 从相邻的高速马达/传动部件继承转速并处理，实现 IRotarySource 可继续向下传递。
 */
public class TachometerBlockEntity extends BlockEntity implements com.owner.techdemo.api.IRotarySource {

    private float rpm = 0f;
    private float sourceRpm = 0f;
    private float angle = 0f;
    private int reading = 0;

    public TachometerBlockEntity(BlockPos pos, BlockState state) {
        super(HighSpeedBlockEntities.TACHOMETER, pos, state);
    }

    @Override public float getOutputRpm() { return rpm; }
    public float getAngle() { return angle; }
    public boolean isRunning() { return rpm > 0.01f; }

    public static void tick(World world, BlockPos pos, BlockState state, TachometerBlockEntity be) {
        if (world.isClient) return;
        // 从相邻旋转动力源/传动部件收集最大转速
        float src = 0f;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof com.owner.techdemo.api.IRotarySource s && n != be) {
                src = Math.max(src, s.getOutputRpm());
            }
            if (n instanceof TachometerBlockEntity && n != be) {
                src = Math.max(src, ((TachometerBlockEntity) n).rpm * 0.9f);
            }
        }
        be.sourceRpm = src;

        // 转速表：测量相邻最大转速，显示分级
        be.rpm = be.sourceRpm;
        be.reading = be.rpm < 1f ? 0 : (be.rpm < 2f ? 1 : (be.rpm < 3.5f ? 2 : 3));
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putFloat("rpm", rpm);
        nbt.putFloat("angle", angle);
        nbt.putInt("reading", reading);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rpm = nbt.getFloat("rpm");
        angle = nbt.getFloat("angle");
        reading = nbt.getInt("reading");
    }
}
