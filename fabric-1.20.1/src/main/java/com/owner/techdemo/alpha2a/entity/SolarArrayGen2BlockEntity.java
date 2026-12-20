package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build15a: 太阳能阵列MK2 - 按光照产出电力 */
public class SolarArrayGen2BlockEntity extends BlockEntity {
    private int output = 0;
    private boolean skyVisible = true;
    private int peak = 0;
    public SolarArrayGen2BlockEntity(BlockPos pos, BlockState state) { super(Alpha2aBlockEntities.SOLAR_ARRAY_GEN2, pos, state); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public boolean getSkyVisible() { return skyVisible; }
    public boolean isSkyVisible() { return skyVisible; }
    public int getPeak() { return peak; }
    public void setPeak(int v) { this.peak = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, SolarArrayGen2BlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        boolean sky = world.getDimension().hasSkyLight() && world.isDay() && !world.isRaining() && world.getLightLevel(pos.up()) > 7;
        be.skyVisible = sky;
        be.output = sky ? 120 : 0;
        if (be.output > be.peak) be.peak = be.output;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("output", output);
        nbt.putBoolean("skyVisible", skyVisible);
        nbt.putInt("peak", peak);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.output = nbt.getInt("output");
        this.skyVisible = nbt.getBoolean("skyVisible");
        this.peak = nbt.getInt("peak");
    }
}
