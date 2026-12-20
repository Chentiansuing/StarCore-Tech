package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Pre-Alpha 1 build 11a: 组装机床 - 精密加工，进度条驱动，完成后产出计数 */
public class AssemblyMachineToolBlockEntity extends BlockEntity {
    private int progress = 0;
    private int crafted = 0;
    private int speed = 10;
    private boolean running = false;
    public AssemblyMachineToolBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.ASSEMBLY_MACHINE_TOOL, pos, state); }
    public int getProgress() { return progress; }
    public void setProgress(int v) { this.progress = v; markDirty(); }
    public int getCrafted() { return crafted; }
    public void setCrafted(int v) { this.crafted = v; markDirty(); }
    public int getSpeed() { return speed; }
    public void setSpeed(int v) { this.speed = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, AssemblyMachineToolBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.setProgress(be.getProgress()+be.getSpeed());
        if (be.getProgress()>=100) { be.setProgress(0); be.setCrafted(be.getCrafted()+1); }
        be.setRunning(true); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("progress", progress);
        nbt.putInt("crafted", crafted);
        nbt.putInt("speed", speed);
        nbt.putBoolean("running", running); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.progress = nbt.getInt("progress");
        this.crafted = nbt.getInt("crafted");
        this.speed = nbt.getInt("speed");
        this.running = nbt.getBoolean("running"); }
}
