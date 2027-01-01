/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class ProgramEncoderBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int programs = 0;
    private int encoded = 0;
    private int slots = 9;

    public ProgramEncoderBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.PROGRAM_ENCODER, pos, state);
    }

    public int getPrograms() {
        return this.programs;
    }

    public void setPrograms(int v) {
        this.programs = v;
        this.markDirty();
    }

    public int getEncoded() {
        return this.encoded;
    }

    public void setEncoded(int v) {
        this.encoded = v;
        this.markDirty();
    }

    public int getSlots() {
        return this.slots;
    }

    public void setSlots(int v) {
        this.slots = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ProgramEncoderBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int c = 0;
        for (int i = 0; i < be.inventory.size(); ++i) {
            if (be.inventory.getStack(i).isEmpty()) continue;
            ++c;
        }
        be.programs = c;
        be.encoded = c;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("programs", this.programs);
        nbt.putInt("encoded", this.encoded);
        nbt.putInt("slots", this.slots);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.programs = nbt.getInt("programs");
        this.encoded = nbt.getInt("encoded");
        this.slots = nbt.getInt("slots");
    }
}

