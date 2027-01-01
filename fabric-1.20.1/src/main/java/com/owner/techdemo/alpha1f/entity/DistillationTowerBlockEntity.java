/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1f.Alpha1fBlockEntities
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import com.owner.techdemo.alpha1f.entity.SolutionTankBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DistillationTowerBlockEntity
extends BlockEntity {
    private int purity = 0;
    private int distilled = 0;

    public int getPurity() {
        return this.purity;
    }

    public int getDistilled() {
        return this.distilled;
    }

    public DistillationTowerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1fBlockEntities.DISTILLATION_TOWER, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, DistillationTowerBlockEntity be) {
        SolutionTankBlockEntity tank;
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 40L != 0L) {
            return;
        }
        BlockEntity below = world.getBlockEntity(pos.down());
        if (below instanceof SolutionTankBlockEntity && (tank = (SolutionTankBlockEntity)below).getFluid() > 0) {
            int got = tank.extract(10);
            be.purity = Math.min(15, be.purity + got);
            be.distilled += got;
            be.markDirty();
        }
        world.updateComparators(pos, state.getBlock());
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("purity", this.purity);
        nbt.putInt("distilled", this.distilled);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.purity = nbt.getInt("purity");
        this.distilled = nbt.getInt("distilled");
    }
}

