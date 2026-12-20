package com.owner.techdemo.steampower.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.steampower.ISteamHandler;
import com.owner.techdemo.steampower.SteamPowerBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 蒸汽轮机发电机：消耗蒸汽 → 输出电能到相邻 IEnergyHandler（20a 能量管道/电池）。
 * 这是蒸汽动力闭环的关键——把蒸汽转成能进电网的电。转子角速度随负荷变化。
 */
public class SteamTurbineGenBlockEntity extends BlockEntity implements ISteamHandler, com.owner.techdemo.api.IRotarySource {

    public static final int CAPACITY = 1000;
    private int steam = 0;
    private int generated = 0;
    private float rotorAngle = 0f;
    private float rpm = 0f;

    public SteamTurbineGenBlockEntity(BlockPos pos, BlockState state) {
        super(SteamPowerBlockEntities.TURBINE, pos, state);
    }

    @Override public int getSteam() { return steam; }
    @Override public int getCapacity() { return CAPACITY; }
    public int getGenerated() { return generated; }
    public float getRotorAngle() { return rotorAngle; }
    public float getRpm() { return rpm; }
    public boolean isRunning() { return rpm > 0.01f; }

    // build109a: 作为旋转动力源，让蒸汽轮机也能驱动相邻传动轴
    @Override public float getOutputRpm() { return rpm * 2.0f; }

    @Override public int receiveSteam(int amount, boolean simulate) {
        int a = Math.min(Math.max(0, amount), CAPACITY - steam);
        if (!simulate) { steam += a; markDirty(); }
        return a;
    }

    @Override public int extractSteam(int amount, boolean simulate) {
        int a = Math.min(Math.max(0, amount), steam);
        if (!simulate) { steam -= a; markDirty(); }
        return a;
    }

    public static void tick(World world, BlockPos pos, BlockState state, SteamTurbineGenBlockEntity be) {
        if (world.isClient) return;
        // 每 2 tick 消耗蒸汽发电
        if (world.getTime() % 2 == 0 && be.steam >= 10) {
            int power = 40; // 每 10 蒸汽 → 40 EU
            int steamUse = 10;
            // 找相邻能量接口输出（优先缺电的）
            boolean delivered = false;
            for (Direction d : Direction.values()) {
                BlockEntity other = world.getBlockEntity(pos.offset(d));
                if (other instanceof IEnergyHandler h && other != be) {
                    int room = h.getCapacity() - h.getEnergy();
                    if (room > 0) {
                        int send = Math.min(power, room);
                        int sent = h.receiveEnergy(send, false);
                        if (sent > 0) {
                            be.generated += sent;
                            be.steam -= steamUse;
                            delivered = true;
                            be.markDirty();
                        }
                        break;
                    }
                }
            }
            // 无电网也能空转消耗少量蒸汽（转子动画）
            if (!delivered && be.steam > 0) {
                be.steam = Math.max(0, be.steam - 2);
                be.markDirty();
            }
        }
        // 转子动画：有蒸汽就加速，无则减速
        float target = be.steam > 0 ? 1.0f : 0f;
        be.rpm += (target - be.rpm) * 0.2f;
        if (be.rpm < 0.01f) be.rpm = 0f;
        be.rotorAngle = (be.rotorAngle + be.rpm * 18f) % 360f;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("steam", steam);
        nbt.putInt("generated", generated);
        nbt.putFloat("rpm", rpm);
        nbt.putFloat("angle", rotorAngle);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        steam = Math.max(0, Math.min(CAPACITY, nbt.getInt("steam")));
        generated = nbt.getInt("generated");
        rpm = nbt.getFloat("rpm");
        rotorAngle = nbt.getFloat("angle");
    }
}
