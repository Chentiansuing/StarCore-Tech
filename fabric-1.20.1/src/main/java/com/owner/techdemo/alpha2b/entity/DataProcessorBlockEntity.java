package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 数据处理器 - 处理数据包统计吞吐 */
public class DataProcessorBlockEntity extends BlockEntity {
    private int processed = 0;
    private int rate = 64;
    private int queued = 0;
    public DataProcessorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.DATA_PROCESSOR, pos, state); }
    public int getProcessed() { return processed; }
    public void setProcessed(int v) { this.processed = v; markDirty(); }
    public int getRate() { return rate; }
    public void setRate(int v) { this.rate = v; markDirty(); }
    public int getQueued() { return queued; }
    public void setQueued(int v) { this.queued = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DataProcessorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        be.processed += be.rate;
        if (be.queued > 0) be.queued--;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("processed", processed);
        nbt.putInt("rate", rate);
        nbt.putInt("queued", queued);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.processed = nbt.getInt("processed");
        this.rate = nbt.getInt("rate");
        this.queued = nbt.getInt("queued");
    }
}
