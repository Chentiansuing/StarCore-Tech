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
package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DemoRobotArmBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int angle = 0;
    private int picks = 0;
    private int places = 0;
    private boolean active = false;

    public DemoRobotArmBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Demo1BlockEntities.DEMO_ROBOT_ARM, pos, state);
    }

    public int getAngle() {
        return this.angle;
    }

    public void setAngle(int v) {
        this.angle = v;
        this.markDirty();
    }

    public int getPicks() {
        return this.picks;
    }

    public void setPicks(int v) {
        this.picks = v;
        this.markDirty();
    }

    public int getPlaces() {
        return this.places;
    }

    public void setPlaces(int v) {
        this.places = v;
        this.markDirty();
    }

    public boolean getActive() {
        return this.active;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean v) {
        this.active = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DemoRobotArmBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.angle = (be.angle + 15) % 360;
        ++be.picks;
        ++be.places;
        be.active = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("angle", this.angle);
        nbt.putInt("picks", this.picks);
        nbt.putInt("places", this.places);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.angle = nbt.getInt("angle");
        this.picks = nbt.getInt("picks");
        this.places = nbt.getInt("places");
        this.active = nbt.getBoolean("active");
    }
}

