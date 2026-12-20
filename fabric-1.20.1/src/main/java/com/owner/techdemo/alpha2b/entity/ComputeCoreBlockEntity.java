package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 计算核心 - 主处理器，统计算力与负载 */
public class ComputeCoreBlockEntity extends BlockEntity {
    private int frequency = 1000;
    private int load = 0;
    private int cycles = 0;
    private boolean online = false;
    public ComputeCoreBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.COMPUTE_CORE, pos, state); }
    public int getFrequency() { return frequency; }
    public void setFrequency(int v) { this.frequency = v; markDirty(); }
    public int getLoad() { return load; }
    public void setLoad(int v) { this.load = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ComputeCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-5;dx<=5;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-5;dz<=5;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("alpha2b")) n++;
        }
        be.load = n * 5; be.cycles += be.frequency / 20; be.online = n > 0;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("frequency", frequency);
        nbt.putInt("load", load);
        nbt.putInt("cycles", cycles);
        nbt.putBoolean("online", online);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.frequency = nbt.getInt("frequency");
        this.load = nbt.getInt("load");
        this.cycles = nbt.getInt("cycles");
        this.online = nbt.getBoolean("online");
    }
}
