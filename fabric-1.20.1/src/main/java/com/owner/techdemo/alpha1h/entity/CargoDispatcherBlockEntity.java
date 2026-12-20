package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 货运调度器 - 维护运输任务队列与优先级 */
public class CargoDispatcherBlockEntity extends BlockEntity {
    private int queued = 0;
    private int active = 0;
    private int completed = 0;
    private int priority = 1;
    public CargoDispatcherBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.CARGO_DISPATCHER, pos, state); }
    public int getQueued() { return queued; }
    public void setQueued(int v) { this.queued = v; markDirty(); }
    public int getActive() { return active; }
    public void setActive(int v) { this.active = v; markDirty(); }
    public int getCompleted() { return completed; }
    public void setCompleted(int v) { this.completed = v; markDirty(); }
    public int getPriority() { return priority; }
    public void setPriority(int v) { this.priority = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, CargoDispatcherBlockEntity be) {
        if (world.isClient) return;
        if (be.queued > 0 && be.active < 3) {
            be.queued--; be.active++;
            if (world.getTime() % 40 == 0) { be.active--; be.completed++; be.markDirty(); }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("queued", queued);
        nbt.putInt("active", active);
        nbt.putInt("completed", completed);
        nbt.putInt("priority", priority);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.queued = nbt.getInt("queued");
        this.active = nbt.getInt("active");
        this.completed = nbt.getInt("completed");
        this.priority = nbt.getInt("priority");
    }
}
