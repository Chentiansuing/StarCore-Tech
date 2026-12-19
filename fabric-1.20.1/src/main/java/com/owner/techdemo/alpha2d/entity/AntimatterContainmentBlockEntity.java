package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 反物质约束器 - 质量/约束/湮灭 */
public class AntimatterContainmentBlockEntity extends BlockEntity {
    private int mass = 0;
    private int confinement = 100;
    private int annihilations = 0;
    private boolean stable = true;
    public AntimatterContainmentBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.ANTIMATTER_CONTAINMENT, pos, state); }
    public int getMass() { return mass; }
    public void setMass(int v) { this.mass = v; markDirty(); }
    public int getConfinement() { return confinement; }
    public void setConfinement(int v) { this.confinement = v; markDirty(); }
    public int getAnnihilations() { return annihilations; }
    public void setAnnihilations(int v) { this.annihilations = v; markDirty(); }
    public boolean getStable() { return stable; }
    public boolean isStable() { return stable; }
    public void setStable(boolean v) { this.stable = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, AntimatterContainmentBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int mag=0;
        for (int dx=-4;dx<=4;dx++) for (int dy=-4;dy<=4;dy++) for (int dz=-4;dz<=4;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof MagneticCoilBlockEntity) mag++;
        }
        be.mass = Math.min(1_000_000_000, be.mass + 1); be.confinement = Math.max(0, Math.min(100, 100 - be.mass/10 + mag*5));
        be.stable = be.confinement > 20;
        if (!be.stable) be.annihilations++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("mass", mass);
        nbt.putInt("confinement", confinement);
        nbt.putInt("annihilations", annihilations);
        nbt.putBoolean("stable", stable);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.mass = nbt.getInt("mass");
        this.confinement = nbt.getInt("confinement");
        this.annihilations = nbt.getInt("annihilations");
        this.stable = nbt.getBoolean("stable");
    }
}
