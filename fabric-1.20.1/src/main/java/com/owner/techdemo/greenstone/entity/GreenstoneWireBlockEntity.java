package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 绿石线 - 单段 32 格、每格保底 12、六向连接、1 格/tick 传播 */
public class GreenstoneWireBlockEntity extends BlockEntity {
    private int signal = 0;
    public GreenstoneWireBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_WIRE, pos, state); }
    public int getSignal() { return signal; }
    public void setSignal(int v) { this.signal = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstoneWireBlockEntity be) {
        if (world.isClient) return;
        // 绿石线每 tick 传播（比红石中继快一倍）
        int s = com.owner.techdemo.greenstone.GreenstoneNetwork.computeSignal(world, pos);
        if (s != be.getSignal()) { be.setSignal(s); be.markDirty(); }
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("signal", signal); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.signal = nbt.getInt("signal"); }
}
