package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build193a: 无线红石接收器 - 接收同频道发射器信号并输出 */
public class WirelessReceiverBlockEntity extends BlockEntity {
    private int channel = 1;
    private int signal = 0;
    private int rxCount = 0;
    public WirelessReceiverBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.WIRELESS_RECEIVER, pos, state); }
    public int getChannel() { return channel; }
    public int getSignal() { return signal; }
    public int getRxCount() { return rxCount; }
    public void setChannel(int v) { this.channel = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, WirelessReceiverBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return; // 降频，避免每 tick 扫 2 万格
        int best = 0;
        for (int dx = -16; dx <= 16; dx++) for (int dz = -16; dz <= 16; dz++) {
            for (int dy = -4; dy <= 16; dy++) {
                BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                if (e instanceof WirelessTransmitterBlockEntity t
                        && t.getChannel() == be.channel && t.getSignal() > best) best = t.getSignal();
            }
        }
        be.signal = best;
        if (be.signal > 0) be.rxCount++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channel", channel);
        nbt.putInt("signal", signal);
        nbt.putInt("rxCount", rxCount);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.channel = nbt.getInt("channel");
        this.signal = nbt.getInt("signal");
        this.rxCount = nbt.getInt("rxCount");
    }
}
