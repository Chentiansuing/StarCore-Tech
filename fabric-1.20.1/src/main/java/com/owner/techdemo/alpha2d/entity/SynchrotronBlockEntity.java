package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 同步辐射源 - 能量/束流/辐射 */
public class SynchrotronBlockEntity extends BlockEntity {
    private int energy = 0;
    private int beam = 0;
    private int radiation = 0;
    private boolean active = false;
    public SynchrotronBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.SYNCHROTRON, pos, state); }
    public int getEnergy() { return energy; }
    public void setEnergy(int v) { this.energy = v; markDirty(); }
    public int getBeam() { return beam; }
    public void setBeam(int v) { this.beam = v; markDirty(); }
    public int getRadiation() { return radiation; }
    public void setRadiation(int v) { this.radiation = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, SynchrotronBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.beam = Math.min(1_000_000_000, be.beam + 10); be.energy = be.beam / 2; be.radiation = Math.min(1_000_000_000, be.beam * 3);
        be.active = be.beam > 0; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", energy);
        nbt.putInt("beam", beam);
        nbt.putInt("radiation", radiation);
        nbt.putBoolean("active", active);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.energy = nbt.getInt("energy");
        this.beam = nbt.getInt("beam");
        this.radiation = nbt.getInt("radiation");
        this.active = nbt.getBoolean("active");
    }
}
