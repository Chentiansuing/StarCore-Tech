package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build15a: 燃气轮机MK2 - 消耗燃料产出大量电力 */
public class GasTurbineGen2BlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int fuel = 0;
    private int output = 0;
    private int maxFuel = 1000;
    private boolean burning = false;
    public GasTurbineGen2BlockEntity(BlockPos pos, BlockState state) { super(Alpha2aBlockEntities.GAS_TURBINE_GEN2, pos, state); }
    public int getFuel() { return fuel; }
    public void setFuel(int v) { this.fuel = v; markDirty(); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getMaxFuel() { return maxFuel; }
    public void setMaxFuel(int v) { this.maxFuel = v; markDirty(); }
    public boolean getBurning() { return burning; }
    public boolean isBurning() { return burning; }
    public static void tick(World world, BlockPos pos, BlockState state, GasTurbineGen2BlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        if (be.fuel > 0) { be.fuel -= 1; be.output = 240; be.burning = true; }
        else { be.output = 0; be.burning = false; }
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("fuel", fuel);
        nbt.putInt("output", output);
        nbt.putInt("maxFuel", maxFuel);
        nbt.putBoolean("burning", burning);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.fuel = nbt.getInt("fuel");
        this.output = nbt.getInt("output");
        this.maxFuel = nbt.getInt("maxFuel");
        this.burning = nbt.getBoolean("burning");
    }
}
