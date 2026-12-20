package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Pre-Alpha 1 build 11a: 组装机器 - 多方块组装中心，统计相邻部件与组装进度 */
public class AssemblerBlockEntity extends BlockEntity {
    private int parts = 0;
    private int progress = 0;
    private int assembled = 0;
    private boolean ready = false;
    public AssemblerBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.ASSEMBLER, pos, state); }
    public int getParts() { return parts; }
    public void setParts(int v) { this.parts = v; markDirty(); }
    public int getProgress() { return progress; }
    public void setProgress(int v) { this.progress = v; markDirty(); }
    public int getAssembled() { return assembled; }
    public void setAssembled(int v) { this.assembled = v; markDirty(); }
    public boolean getReady() { return ready; }
    public boolean isReady() { return ready; }
    public void setReady(boolean v) { this.ready = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, AssemblerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-2;dx<=2;dx++) for (int dz=-2;dz<=2;dz++) {
            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx,0,dz));
            if (e!=null && e.getClass().getName().contains("prealpha1")) n++; }
        be.setParts(n); be.setReady(n>=3);
        if (be.isReady()) { be.setProgress(be.getProgress()+10);
            if (be.getProgress()>=100) { be.setProgress(0); be.setAssembled(be.getAssembled()+1); } }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("parts", parts);
        nbt.putInt("progress", progress);
        nbt.putInt("assembled", assembled);
        nbt.putBoolean("ready", ready); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.parts = nbt.getInt("parts");
        this.progress = nbt.getInt("progress");
        this.assembled = nbt.getInt("assembled");
        this.ready = nbt.getBoolean("ready"); }
}
