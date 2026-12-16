package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build15a: 电网分配器 - 把输入电力均分到多条输出 */
public class GridDistributorBlockEntity extends BlockEntity {
    private int input = 0;
    private int channels = 4;
    private int perChannel = 0;
    private int distributed = 0;
    public GridDistributorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2aBlockEntities.GRID_DISTRIBUTOR, pos, state); }
    public int getInput() { return input; }
    public void setInput(int v) { this.input = v; markDirty(); }
    public int getChannels() { return channels; }
    public void setChannels(int v) { this.channels = v; markDirty(); }
    public int getPerChannel() { return perChannel; }
    public void setPerChannel(int v) { this.perChannel = v; markDirty(); }
    public int getDistributed() { return distributed; }
    public void setDistributed(int v) { this.distributed = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GridDistributorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        be.input = world.getReceivedRedstonePower(pos) * 16;
        be.perChannel = be.input / Math.max(1, be.channels);
        be.distributed += be.perChannel;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("input", input);
        nbt.putInt("channels", channels);
        nbt.putInt("perChannel", perChannel);
        nbt.putInt("distributed", distributed);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.input = nbt.getInt("input");
        this.channels = nbt.getInt("channels");
        this.perChannel = nbt.getInt("perChannel");
        this.distributed = nbt.getInt("distributed");
    }
}
