package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 物质压缩器 - 按压缩比压缩物品，统计节省格数 */
public class MatterCompressorBlockEntity extends BlockEntity {
    private int compressed = 0;
    private int ratio = 4;
    private int saved = 0;
    public MatterCompressorBlockEntity(BlockPos pos, BlockState state) { super(Quantum13BlockEntities.MATTER_COMPRESSOR, pos, state); }
    public int getCompressed() { return compressed; }
    public void setCompressed(int v) { this.compressed = v; markDirty(); }
    public int getRatio() { return ratio; }
    public void setRatio(int v) { this.ratio = v; markDirty(); }
    public int getSaved() { return saved; }
    public void setSaved(int v) { this.saved = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, MatterCompressorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.setCompressed(be.getCompressed()+be.getRatio());
        be.setSaved(be.getCompressed() - be.getCompressed()/be.getRatio());
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("compressed", compressed);
        nbt.putInt("ratio", ratio);
        nbt.putInt("saved", saved); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.compressed = nbt.getInt("compressed");
        this.ratio = nbt.getInt("ratio");
        this.saved = nbt.getInt("saved"); }
}
