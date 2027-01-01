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

public class DemoConveyorHubBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int items = 0;
    private int inbound = 0;
    private int outbound = 0;
    private boolean flowing = false;

    public DemoConveyorHubBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Demo1BlockEntities.DEMO_CONVEYOR_HUB, pos, state);
    }

    public int getItems() {
        return this.items;
    }

    public void setItems(int v) {
        this.items = v;
        this.markDirty();
    }

    public int getInbound() {
        return this.inbound;
    }

    public void setInbound(int v) {
        this.inbound = v;
        this.markDirty();
    }

    public int getOutbound() {
        return this.outbound;
    }

    public void setOutbound(int v) {
        this.outbound = v;
        this.markDirty();
    }

    public boolean getFlowing() {
        return this.flowing;
    }

    public boolean isFlowing() {
        return this.flowing;
    }

    public void setFlowing(boolean v) {
        this.flowing = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DemoConveyorHubBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.inbound += 4;
        be.outbound += 4;
        be.items += 4;
        be.flowing = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("items", this.items);
        nbt.putInt("inbound", this.inbound);
        nbt.putInt("outbound", this.outbound);
        nbt.putBoolean("flowing", this.flowing);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.items = nbt.getInt("items");
        this.inbound = nbt.getInt("inbound");
        this.outbound = nbt.getInt("outbound");
        this.flowing = nbt.getBoolean("flowing");
    }
}

