package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build379a: 自动合成核心 - 维护任务队列，逐步完成合成 */
public class NetCraftCoreBlockEntity extends BlockEntity {
    private int queued = 0;
    private int progress = 0;
    private int completed = 0;
    private int speed = 1;
    public NetCraftCoreBlockEntity(BlockPos pos, BlockState state) { super(Alpha1gBlockEntities.NET_CRAFT_CORE, pos, state); }
    public int getQueued() { return queued; }
    public void setQueued(int v) { this.queued = v; markDirty(); }
    public int getProgress() { return progress; }
    public void setProgress(int v) { this.progress = v; markDirty(); }
    public int getCompleted() { return completed; }
    public void setCompleted(int v) { this.completed = v; markDirty(); }
    public int getSpeed() { return speed; }
    public void setSpeed(int v) { this.speed = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NetCraftCoreBlockEntity be) {
        if (world.isClient) return;
        if (be.queued > 0) {
            be.progress += be.speed;
            if (be.progress >= 100) { be.progress = 0; be.queued--; be.completed++; be.markDirty(); }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("queued", queued);
        nbt.putInt("progress", progress);
        nbt.putInt("completed", completed);
        nbt.putInt("speed", speed);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.queued = nbt.getInt("queued");
        this.progress = nbt.getInt("progress");
        this.completed = nbt.getInt("completed");
        this.speed = nbt.getInt("speed");
    }
}
