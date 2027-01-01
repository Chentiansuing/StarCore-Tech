/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.p13.entity;

import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GearboxBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int ratio = 1;
    private int rpm = 0;
    private int torque = 10;
    private boolean engaged = false;

    public GearboxBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(P13BlockEntities.GEARBOX, pos, state);
    }

    public int getRatio() {
        return this.ratio;
    }

    public void setRatio(int v) {
        this.ratio = v;
        this.markDirty();
    }

    public int getRpm() {
        return this.rpm;
    }

    public void setRpm(int v) {
        this.rpm = v;
        this.markDirty();
    }

    public int getTorque() {
        return this.torque;
    }

    public void setTorque(int v) {
        this.torque = v;
        this.markDirty();
    }

    public boolean getEngaged() {
        return this.engaged;
    }

    public boolean isEngaged() {
        return this.engaged;
    }

    public void setEngaged(boolean v) {
        this.engaged = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GearboxBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        IRotarySource src = null;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            IRotarySource r;
            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (!(e instanceof IRotarySource) || !(r = (IRotarySource)e).isOutputting()) continue;
            src = r;
            break;
        }
        if (src != null) {
            be.setRpm((int)(src.getOutputRpm() * 100.0f));
            be.setEngaged(true);
            be.setTorque((int)((float)(10 * be.getRatio()) * src.getOutputRpm()));
        } else {
            be.setRpm(0);
            be.setEngaged(false);
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("ratio", this.ratio);
        nbt.putInt("rpm", this.rpm);
        nbt.putInt("torque", this.torque);
        nbt.putBoolean("engaged", this.engaged);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.ratio = nbt.getInt("ratio");
        this.rpm = nbt.getInt("rpm");
        this.torque = nbt.getInt("torque");
        this.engaged = nbt.getBoolean("engaged");
    }
}

