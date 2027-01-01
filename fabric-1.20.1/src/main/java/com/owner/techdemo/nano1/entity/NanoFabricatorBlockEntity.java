/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class NanoFabricatorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int fabricated = 0;
    private int atoms = 0;
    private int tier = 1;
    private boolean online = true;

    public NanoFabricatorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_FABRICATOR, pos, state);
    }

    public int getFabricated() {
        return this.fabricated;
    }

    public void setFabricated(int v) {
        this.fabricated = v;
        this.markDirty();
    }

    public int getAtoms() {
        return this.atoms;
    }

    public void setAtoms(int v) {
        this.atoms = v;
        this.markDirty();
    }

    public int getTier() {
        return this.tier;
    }

    public void setTier(int v) {
        this.tier = v;
        this.markDirty();
    }

    public boolean getOnline() {
        return this.online;
    }

    public boolean isOnline() {
        return this.online;
    }

    public void setOnline(boolean v) {
        this.online = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoFabricatorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        if (be.atoms >= 64) {
            be.atoms -= 64;
            ++be.fabricated;
        } else {
            be.atoms += 128;
        }
        be.online = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("fabricated", this.fabricated);
        nbt.putInt("atoms", this.atoms);
        nbt.putInt("tier", this.tier);
        nbt.putBoolean("online", this.online);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.fabricated = nbt.getInt("fabricated");
        this.atoms = nbt.getInt("atoms");
        this.tier = nbt.getInt("tier");
        this.online = nbt.getBoolean("online");
    }
}

