package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 自动机核心 - 执行已编程的自动化任务 */
public class AutomataCoreBlockEntity extends BlockEntity {
    private int tasks = 0;
    private int completed = 0;
    private boolean active = false;
    private int efficiency = 100;
    public AutomataCoreBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.AUTOMATA_CORE, pos, state); }
    public int getTasks() { return tasks; }
    public void setTasks(int v) { this.tasks = v; markDirty(); }
    public int getCompleted() { return completed; }
    public void setCompleted(int v) { this.completed = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public int getEfficiency() { return efficiency; }
    public void setEfficiency(int v) { this.efficiency = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, AutomataCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.tasks > 0) { be.tasks--; be.completed++; be.active = true; }
        else be.active = false;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("tasks", tasks);
        nbt.putInt("completed", completed);
        nbt.putBoolean("active", active);
        nbt.putInt("efficiency", efficiency);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.tasks = nbt.getInt("tasks");
        this.completed = nbt.getInt("completed");
        this.active = nbt.getBoolean("active");
        this.efficiency = nbt.getInt("efficiency");
    }
}
