package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 流体混合器 - 混合两路溶液，输出混合均匀度 */
public class FluidMixerBlockEntity extends BlockEntity {
    private int ratioA = 50;
    private int mix = 0;
    private int batches = 0;    public int getRatioA() { return ratioA; }
    public void setRatioA(int v) { this.ratioA = Math.max(0,Math.min(100,v)); markDirty(); }
    public int getMix() { return mix; }
    public int getBatches() { return batches; }
    public FluidMixerBlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.FLUID_MIXER, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, FluidMixerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 40 != 0) return;
        be.mix = Math.min(100, be.mix + 5);
        if (be.mix >= 100) { be.mix = 0; be.batches++; be.markDirty(); }
        world.updateComparators(pos, state.getBlock());
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("ratioA", ratioA);
        nbt.putInt("mix", mix);
        nbt.putInt("batches", batches);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.ratioA = nbt.getInt("ratioA");
        this.mix = nbt.getInt("mix");
        this.batches = nbt.getInt("batches");
    }
}
