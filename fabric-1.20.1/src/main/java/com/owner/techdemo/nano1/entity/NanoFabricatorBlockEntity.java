package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 纳米制造机 - 从原子库存制造物质，统计产出 */
public class NanoFabricatorBlockEntity extends BlockEntity {
    private int fabricated = 0;
    private int atoms = 0;
    private int tier = 1;
    private boolean online = true;
    public NanoFabricatorBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_FABRICATOR, pos, state); }
    public int getFabricated() { return fabricated; }
    public void setFabricated(int v) { this.fabricated = v; markDirty(); }
    public int getAtoms() { return atoms; }
    public void setAtoms(int v) { this.atoms = v; markDirty(); }
    public int getTier() { return tier; }
    public void setTier(int v) { this.tier = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoFabricatorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.atoms >= 64) { be.atoms -= 64; be.fabricated++; }
        else be.atoms += 128;
        be.online = true; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("fabricated", fabricated);
        nbt.putInt("atoms", atoms);
        nbt.putInt("tier", tier);
        nbt.putBoolean("online", online); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.fabricated = nbt.getInt("fabricated");
        this.atoms = nbt.getInt("atoms");
        this.tier = nbt.getInt("tier");
        this.online = nbt.getBoolean("online"); }
}
