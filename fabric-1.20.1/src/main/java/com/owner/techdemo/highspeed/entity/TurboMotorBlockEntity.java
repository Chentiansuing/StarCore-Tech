package com.owner.techdemo.highspeed.entity;

import com.owner.techdemo.highspeed.HighSpeedBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import com.owner.techdemo.api.IRotarySource;

/**
 * 109a — 涡轮增压马达。涡轮马达，需持续供能，转速峰值最高。
 * 红石信号驱动，转速平滑趋近目标值；实现了 IRotarySource，可被相邻传动轴继承转速。
 */
public class TurboMotorBlockEntity extends BlockEntity implements IRotarySource {

    private float rpm = 0f;
    private float angle = 0f;
    private int runtime = 0;

    public TurboMotorBlockEntity(BlockPos pos, BlockState state) {
        super(HighSpeedBlockEntities.TURBO, pos, state);
    }

    @Override public float getOutputRpm() { return rpm; }
    public float getAngle() { return angle; }
    public int getRuntime() { return runtime; }
    public boolean isRunning() { return rpm > 0.01f; }

    public static void tick(World world, BlockPos pos, BlockState state, TurboMotorBlockEntity be) {
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        // 信号强度决定目标转速比例（至少 1）
        float drive = power > 0 ? (float) power / 15f : 0f;
        float target = 5.0f * drive;
        be.rpm += (target - be.rpm) * 0.06f;
        if (be.rpm < 0.01f) be.rpm = 0f;
        be.angle = (be.angle + be.rpm * 20f) % 360f;
        if (be.rpm > 0.01f) be.runtime++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putFloat("rpm", rpm);
        nbt.putFloat("angle", angle);
        nbt.putInt("runtime", runtime);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rpm = nbt.getFloat("rpm");
        angle = nbt.getFloat("angle");
        runtime = nbt.getInt("runtime");
    }
}
