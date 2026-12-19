package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 磁约束线圈 - 场强/电流/超导 */
public class MagneticCoilBlockEntity extends BlockEntity {
    private int strength = 0;
    private int current = 100;
    private boolean superconducting = true;
    private int cycles = 0;
    public MagneticCoilBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.MAGNETIC_COIL, pos, state); }
    public int getStrength() { return strength; }
    public void setStrength(int v) { this.strength = v; markDirty(); }
    public int getCurrent() { return current; }
    public void setCurrent(int v) { this.current = v; markDirty(); }
    public boolean getSuperconducting() { return superconducting; }
    public boolean isSuperconducting() { return superconducting; }
    public void setSuperconducting(boolean v) { this.superconducting = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, MagneticCoilBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.cycles++; be.strength = be.current * 2;
        be.superconducting = be.current <= 500;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("strength", strength);
        nbt.putInt("current", current);
        nbt.putBoolean("superconducting", superconducting);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.strength = nbt.getInt("strength");
        this.current = nbt.getInt("current");
        this.superconducting = nbt.getBoolean("superconducting");
        this.cycles = nbt.getInt("cycles");
    }
}
