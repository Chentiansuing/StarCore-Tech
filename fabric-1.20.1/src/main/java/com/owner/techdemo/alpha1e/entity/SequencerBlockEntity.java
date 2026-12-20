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

/** build203a: 红石序列器 - 16 步时序，每 stepTicks 推进一步，按位图输出 */
public class SequencerBlockEntity extends BlockEntity {
    private int stepTicks = 10;
    private int step = 0;
    private int pattern = 0xAAAA;
    private int cycles = 0;
    public SequencerBlockEntity(BlockPos pos, BlockState state) { super(Alpha1eBlockEntities.SEQUENCER, pos, state); }
    public int getStepTicks() { return stepTicks; }
    public void setStepTicks(int v) { this.stepTicks = Math.max(1, v); markDirty(); }
    public int getStep() { return step; }
    public void setPattern(int v) { this.pattern = v; markDirty(); }
    public int getPattern() { return pattern; }
    public int getCycles() { return cycles; }
    public boolean isStepOn() { return ((pattern >> step) & 1) == 1; }
    public static void tick(World world, BlockPos pos, BlockState state, SequencerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % be.stepTicks != 0) return;
        be.step = (be.step + 1) % 16;
        if (be.step == 0) be.cycles++;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("stepTicks", stepTicks);
        nbt.putInt("step", step);
        nbt.putInt("pattern", pattern);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.stepTicks = nbt.getInt("stepTicks");
        this.step = nbt.getInt("step");
        this.pattern = nbt.getInt("pattern");
        this.cycles = nbt.getInt("cycles");
    }
}
