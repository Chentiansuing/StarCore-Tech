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
package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import com.owner.techdemo.greenstone.GreenstoneNetwork;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GreenstonePistonBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private boolean extended = false;
    private int pushes = 0;
    private int force = 15;

    public GreenstonePistonBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(GreenstoneBlockEntities.GREENSTONE_PISTON, pos, state);
    }

    public boolean getExtended() {
        return this.extended;
    }

    public boolean isExtended() {
        return this.extended;
    }

    public void setExtended(boolean v) {
        this.extended = v;
        this.markDirty();
    }

    public int getPushes() {
        return this.pushes;
    }

    public void setPushes(int v) {
        this.pushes = v;
        this.markDirty();
    }

    public int getForce() {
        return this.force;
    }

    public void setForce(int v) {
        this.force = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GreenstonePistonBlockEntity be) {
        boolean now;
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int s = GreenstoneNetwork.signalAt(world, pos.down());
        boolean bl = now = s > 0;
        if (now && !be.isExtended()) {
            be.setExtended(true);
            be.setPushes(be.getPushes() + 1);
        } else if (!now && be.isExtended()) {
            be.setExtended(false);
        }
        be.setForce(s);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("extended", this.extended);
        nbt.putInt("pushes", this.pushes);
        nbt.putInt("force", this.force);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.extended = nbt.getBoolean("extended");
        this.pushes = nbt.getInt("pushes");
        this.force = nbt.getInt("force");
    }
}

