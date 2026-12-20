package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import com.owner.techdemo.alpha2d.Alpha2dBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 等离子体约束器 - 温度/密度/稳定 */
public class PlasmaContainmentBlockEntity extends BlockEntity {
    private int temperature = 0;
    private int density = 0;
    private int stability = 100;
    private boolean contained = false;
    public PlasmaContainmentBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.PLASMA_CONTAINMENT, pos, state); }
    public int getTemperature() { return temperature; }
    public void setTemperature(int v) { this.temperature = v; markDirty(); }
    public int getDensity() { return density; }
    public void setDensity(int v) { this.density = v; markDirty(); }
    public int getStability() { return stability; }
    public void setStability(int v) { this.stability = v; markDirty(); }
    public boolean getContained() { return contained; }
    public boolean isContained() { return contained; }
    public void setContained(boolean v) { this.contained = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, PlasmaContainmentBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int field=0;
        for (int dx=-3;dx<=3;dx++) for (int dy=-3;dy<=3;dy++) for (int dz=-3;dz<=3;dz++) {
            if (world.getBlockState(pos.add(dx,dy,dz)).getBlock() == Alpha2dBlocks.FORCEFIELD_GENERATOR) field++;
        }
        be.temperature = Math.min(1_000_000_000, be.temperature + field * 1000); be.density = field * 20;
        be.stability = Math.max(0, 100 - field); be.contained = field >= 2;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("temperature", temperature);
        nbt.putInt("density", density);
        nbt.putInt("stability", stability);
        nbt.putBoolean("contained", contained);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.temperature = nbt.getInt("temperature");
        this.density = nbt.getInt("density");
        this.stability = nbt.getInt("stability");
        this.contained = nbt.getBoolean("contained");
    }
}
