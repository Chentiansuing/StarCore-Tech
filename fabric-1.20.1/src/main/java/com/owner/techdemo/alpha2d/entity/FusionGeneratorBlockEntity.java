package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 聚变发电机 - 输出/效率/燃料 */
public class FusionGeneratorBlockEntity extends BlockEntity {
    private int output = 0;
    private int efficiency = 85;
    private int fuel = 1000;
    private boolean online = false;
    public FusionGeneratorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.FUSION_GENERATOR, pos, state); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getEfficiency() { return efficiency; }
    public void setEfficiency(int v) { this.efficiency = v; markDirty(); }
    public int getFuel() { return fuel; }
    public void setFuel(int v) { this.fuel = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, FusionGeneratorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.fuel > 0) {
            be.output = Math.min(1_000_000_000, be.output + be.efficiency * 10); be.fuel = Math.max(0, be.fuel - 1); be.online = true;
        } else { be.online = false; be.output = 0; }
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("output", output);
        nbt.putInt("efficiency", efficiency);
        nbt.putInt("fuel", fuel);
        nbt.putBoolean("online", online);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.output = nbt.getInt("output");
        this.efficiency = nbt.getInt("efficiency");
        this.fuel = nbt.getInt("fuel");
        this.online = nbt.getBoolean("online");
    }
}
