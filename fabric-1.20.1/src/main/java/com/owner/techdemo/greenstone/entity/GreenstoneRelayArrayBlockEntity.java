package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import com.owner.techdemo.greenstone.IGreenstoneOutput;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 绿石中继阵列 - 多通道满强度重生，统计已中继次数 */
public class GreenstoneRelayArrayBlockEntity extends BlockEntity implements IGreenstoneOutput {
    private int output = 0;
    private int relayed = 0;
    public GreenstoneRelayArrayBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_RELAY_ARRAY, pos, state); }
    @Override public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getRelayed() { return relayed; }
    public void setRelayed(int v) { this.relayed = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstoneRelayArrayBlockEntity be) {
        if (world.isClient) return;
        int in = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.DOWN);
        be.setOutput(in > 0 ? 15 : 0);
        if (in > 0) be.setRelayed(be.getRelayed()+1);
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("output", output);
        nbt.putInt("relayed", relayed); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.output = nbt.getInt("output");
        this.relayed = nbt.getInt("relayed"); }
}
