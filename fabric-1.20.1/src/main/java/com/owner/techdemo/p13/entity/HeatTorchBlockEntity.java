package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 热度火把 - 持续发热的工业火把，记录热量输出与燃烧时长 */
public class HeatTorchBlockEntity extends BlockEntity {
    private int heat = 0;
    private int burnTicks = 0;
    private boolean active = true;
    public HeatTorchBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.HEAT_TORCH, pos, state); }
    public int getHeat() { return heat; }
    public void setHeat(int v) { this.heat = v; markDirty(); }
    public int getBurnTicks() { return burnTicks; }
    public void setBurnTicks(int v) { this.burnTicks = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, HeatTorchBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.isActive()) { be.setHeat(Math.min(100, be.getHeat()+1)); be.setBurnTicks(be.getBurnTicks()+1); }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("heat", heat);
        nbt.putInt("burnTicks", burnTicks);
        nbt.putBoolean("active", active); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.heat = nbt.getInt("heat");
        this.burnTicks = nbt.getInt("burnTicks");
        this.active = nbt.getBoolean("active"); }
}
