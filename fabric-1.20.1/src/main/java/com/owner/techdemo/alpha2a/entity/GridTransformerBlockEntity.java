package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build15a: 电网变压器 - 在高压/低压间变换，带损耗 */
public class GridTransformerBlockEntity extends BlockEntity {
    private int input = 0;
    private int output = 0;
    private int ratio = 4;
    private int losses = 0;
    public GridTransformerBlockEntity(BlockPos pos, BlockState state) { super(Alpha2aBlockEntities.GRID_TRANSFORMER, pos, state); }
    public int getInput() { return input; }
    public void setInput(int v) { this.input = v; markDirty(); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getRatio() { return ratio; }
    public void setRatio(int v) { this.ratio = v; markDirty(); }
    public int getLosses() { return losses; }
    public void setLosses(int v) { this.losses = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GridTransformerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        be.input = world.getReceivedRedstonePower(pos) * 16;
        be.output = Math.max(0, be.input / Math.max(1, be.ratio) - 2);
        be.losses += 2;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("input", input);
        nbt.putInt("output", output);
        nbt.putInt("ratio", ratio);
        nbt.putInt("losses", losses);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.input = nbt.getInt("input");
        this.output = nbt.getInt("output");
        this.ratio = nbt.getInt("ratio");
        this.losses = nbt.getInt("losses");
    }
}
