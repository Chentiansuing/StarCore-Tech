package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** build203a: 循环计时器 - 在 period 内 onTicks 时间输出高电平 */
public class CycleTimerBlockEntity extends BlockEntity {
    private int period = 200;
    private int onTicks = 100;
    private int elapsed = 0;
    private int cycles = 0;
    public CycleTimerBlockEntity(BlockPos pos, BlockState state) { super(Alpha1eBlockEntities.CYCLE_TIMER, pos, state); }
    public int getPeriod() { return period; }
    public void setPeriod(int v) { this.period = Math.max(2, v); markDirty(); }
    public int getOnTicks() { return onTicks; }
    public void setOnTicks(int v) { this.onTicks = Math.max(0, Math.min(period, v)); markDirty(); }
    public int getElapsed() { return elapsed; }
    public boolean isOn() { return elapsed < onTicks; }
    public int getCycles() { return cycles; }
    public static void tick(World world, BlockPos pos, BlockState state, CycleTimerBlockEntity be) {
        if (world.isClient) return;
        be.elapsed++;
        if (be.elapsed >= be.period) { be.elapsed = 0; be.cycles++; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("period", period);
        nbt.putInt("onTicks", onTicks);
        nbt.putInt("elapsed", elapsed);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.period = nbt.getInt("period");
        this.onTicks = nbt.getInt("onTicks");
        this.elapsed = nbt.getInt("elapsed");
        this.cycles = nbt.getInt("cycles");
    }
}
