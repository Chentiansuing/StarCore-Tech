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
package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class NeutronBeamBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int intensity = 0;
    private int flux = 0;
    private int target = 0;
    private boolean firing = false;

    public NeutronBeamBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2dBlockEntities.NEUTRON_BEAM, pos, state);
    }

    public int getIntensity() {
        return this.intensity;
    }

    public void setIntensity(int v) {
        this.intensity = v;
        this.markDirty();
    }

    public int getFlux() {
        return this.flux;
    }

    public void setFlux(int v) {
        this.flux = v;
        this.markDirty();
    }

    public int getTarget() {
        return this.target;
    }

    public void setTarget(int v) {
        this.target = v;
        this.markDirty();
    }

    public boolean getFiring() {
        return this.firing;
    }

    public boolean isFiring() {
        return this.firing;
    }

    public void setFiring(boolean v) {
        this.firing = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NeutronBeamBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.intensity = Math.min(100, be.intensity + 2);
        be.flux = Math.min(1000000000, be.flux + be.intensity * 10);
        be.target = Math.min(1000000000, be.target + be.intensity / 20);
        be.firing = be.intensity > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("intensity", this.intensity);
        nbt.putInt("flux", this.flux);
        nbt.putInt("target", this.target);
        nbt.putBoolean("firing", this.firing);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.intensity = nbt.getInt("intensity");
        this.flux = nbt.getInt("flux");
        this.target = nbt.getInt("target");
        this.firing = nbt.getBoolean("firing");
    }
}

