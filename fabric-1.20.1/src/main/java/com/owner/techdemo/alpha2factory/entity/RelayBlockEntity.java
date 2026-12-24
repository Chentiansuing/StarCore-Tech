package com.owner.techdemo.alpha2factory.entity;

import com.owner.techdemo.alpha2factory.Alpha2FactoryBlockEntities;
import com.owner.techdemo.alpha2factory.FactoryGrid;
import com.owner.techdemo.mains58z.MainsDevice;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 优先继电器：市电回路中的真实导通/断开器件。
 *
 * <p>通道 0..3 对应配额阈值 1 / 5 / 9 / 13；配额由调度器按市场行情与四网健康度给出，
 * 联锁或过流跳闸时强制断开，直接改变 MainsGrid 的求解结果。
 */
public final class RelayBlockEntity extends FactoryMachineBlockEntity implements MainsDevice {

    private int channel = 0;
    private int quota = 0;
    private boolean interlocked = false;
    private boolean tripped = false;

    public RelayBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2FactoryBlockEntities.RELAY, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, RelayBlockEntity be) {
        be.onTick(world, pos);
    }

    @Override public String factoryRole() { return "relay"; }

    @Override
    protected void onCycle(World world, BlockPos pos) {
        FactoryGrid.Domain d = FactoryGrid.at(world, pos);
        quota = d.quotaLevel;
        interlocked = d.interlocked;
        signal = quota;
    }

    public void setQuota(int q) { quota = Math.max(0, Math.min(15, q)); markDirty(); }
    public void setInterlocked(boolean v) { interlocked = v; markDirty(); }
    public int getQuota() { return quota; }
    public int getChannel() { return channel; }
    public boolean isInterlocked() { return interlocked; }
    public boolean isTripped() { return tripped; }
    public boolean isClosed() { return mainsConducts(null, pos); }

    public void cycleChannel() { channel = (channel + 1) % 4; tripped = false; markDirty(); }
    public void resetTrip() { tripped = false; markDirty(); }

    @Override
    public boolean mainsConducts(World world, BlockPos p) {
        return enabled && !tripped && !interlocked && quota >= channel * 4 + 1;
    }

    @Override
    public double mainsDemand(World world, BlockPos p) { return enabled ? 0.5 : 0.0; }

    @Override
    public double mainsProtectionRating() { return 12.0; }

    @Override
    public boolean mainsTrip(World world, BlockPos p) {
        if (tripped) return false;
        tripped = true;
        markDirty();
        return true;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        channel = nbt.getInt("channel");
        quota = nbt.getInt("quota");
        interlocked = nbt.getBoolean("interlocked");
        tripped = nbt.getBoolean("tripped");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channel", channel);
        nbt.putInt("quota", quota);
        nbt.putBoolean("interlocked", interlocked);
        nbt.putBoolean("tripped", tripped);
    }
}
