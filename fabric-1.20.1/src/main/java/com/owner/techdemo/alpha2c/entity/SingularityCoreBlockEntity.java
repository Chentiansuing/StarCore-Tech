package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 奇点核心 - 奇点能量输出与稳定场 */
public class SingularityCoreBlockEntity extends BlockEntity {
    private int mass = 1000;
    private int output = 0;
    private boolean contained = true;
    private int events = 0;
    public SingularityCoreBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.SINGULARITY_CORE, pos, state); }
    public int getMass() { return mass; }
    public void setMass(int v) { this.mass = v; markDirty(); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public boolean getContained() { return contained; }
    public boolean isContained() { return contained; }
    public void setContained(boolean v) { this.contained = v; markDirty(); }
    public int getEvents() { return events; }
    public void setEvents(int v) { this.events = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, SingularityCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.output = be.contained ? be.mass/10 : 0;
        if (!be.contained) be.events++;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("mass", mass);
        nbt.putInt("output", output);
        nbt.putBoolean("contained", contained);
        nbt.putInt("events", events);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.mass = nbt.getInt("mass");
        this.output = nbt.getInt("output");
        this.contained = nbt.getBoolean("contained");
        this.events = nbt.getInt("events");
    }
}
