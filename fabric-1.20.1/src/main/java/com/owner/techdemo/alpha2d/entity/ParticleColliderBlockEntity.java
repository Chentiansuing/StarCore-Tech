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

public class ParticleColliderBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int luminosity = 0;
    private int collisions = 0;
    private int events = 0;
    private boolean running = false;

    public ParticleColliderBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2dBlockEntities.PARTICLE_COLLIDER, pos, state);
    }

    public int getLuminosity() {
        return this.luminosity;
    }

    public void setLuminosity(int v) {
        this.luminosity = v;
        this.markDirty();
    }

    public int getCollisions() {
        return this.collisions;
    }

    public void setCollisions(int v) {
        this.collisions = v;
        this.markDirty();
    }

    public int getEvents() {
        return this.events;
    }

    public void setEvents(int v) {
        this.events = v;
        this.markDirty();
    }

    public boolean getRunning() {
        return this.running;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setRunning(boolean v) {
        this.running = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ParticleColliderBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.luminosity = Math.min(1000, be.luminosity + 5);
        be.collisions = Math.min(1000000000, be.collisions + be.luminosity / 10);
        be.events = Math.min(1000000000, be.events + be.luminosity / 50);
        be.running = be.luminosity > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("luminosity", this.luminosity);
        nbt.putInt("collisions", this.collisions);
        nbt.putInt("events", this.events);
        nbt.putBoolean("running", this.running);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.luminosity = nbt.getInt("luminosity");
        this.collisions = nbt.getInt("collisions");
        this.events = nbt.getInt("events");
        this.running = nbt.getBoolean("running");
    }
}

