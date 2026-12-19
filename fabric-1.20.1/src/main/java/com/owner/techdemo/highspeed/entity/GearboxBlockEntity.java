package com.owner.techdemo.highspeed.entity;

import com.owner.techdemo.highspeed.HighSpeedBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 109a — 变速齿轮箱。红石信号设定变速比（减速/直传/增速）。
 * 从相邻的高速马达/传动部件继承转速并处理，实现 IRotarySource 可继续向下传递。
 */
public class GearboxBlockEntity extends BlockEntity implements com.owner.techdemo.api.IRotarySource {

    private float rpm = 0f;
    private float sourceRpm = 0f;
    private float angle = 0f;
    private float ratio = 1.0f;

    public GearboxBlockEntity(BlockPos pos, BlockState state) {
        super(HighSpeedBlockEntities.GEARBOX, pos, state);
    }

    @Override public float getOutputRpm() { return rpm; }
    public float getAngle() { return angle; }
    public boolean isRunning() { return rpm > 0.01f; }

    public static void tick(World world, BlockPos pos, BlockState state, GearboxBlockEntity be) {
        if (world.isClient) return;
        // 从相邻旋转动力源/传动部件收集最大转速
        float src = 0f;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof com.owner.techdemo.api.IRotarySource s && n != be) {
                src = Math.max(src, s.getOutputRpm());
            }
            if (n instanceof GearboxBlockEntity && n != be) {
                src = Math.max(src, ((GearboxBlockEntity) n).rpm * 0.9f);
            }
        }
        be.sourceRpm = src;

        // 齿轮箱：按档位放大/缩小转速（档位由红石信号设定）
        int gear = Math.max(1, world.getReceivedRedstonePower(pos));
        be.ratio = gear <= 5 ? 0.5f : (gear <= 10 ? 1.0f : 2.0f);
        be.rpm = be.sourceRpm * be.ratio;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putFloat("rpm", rpm);
        nbt.putFloat("angle", angle);
        nbt.putFloat("ratio", ratio);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rpm = nbt.getFloat("rpm");
        angle = nbt.getFloat("angle");
        ratio = nbt.getFloat("ratio");
    }
}
