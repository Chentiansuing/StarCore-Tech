package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build193a: 无线红石发射器 - 把红石信号编码为频道广播 */
public class WirelessTransmitterBlockEntity extends BlockEntity {
    private int channel = 1;
    private int signal = 0;
    private int txCount = 0;
    public WirelessTransmitterBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.WIRELESS_TRANSMITTER, pos, state); }
    public int getTxCount() { return txCount; }
    public void setChannel(int v) { this.channel = v; markDirty(); }
    public int getChannel() { return channel; }
    public int getSignal() { return signal; }

    public static void tick(World world, BlockPos pos, BlockState state, WirelessTransmitterBlockEntity be) {
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        be.signal = power;
        be.txCount++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channel", channel);
        nbt.putInt("signal", signal);
        nbt.putInt("txCount", txCount);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.channel = nbt.getInt("channel");
        this.signal = nbt.getInt("signal");
        this.txCount = nbt.getInt("txCount");
    }
}
