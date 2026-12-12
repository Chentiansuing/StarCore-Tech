package com.owner.techdemo.pa1.entity;

import com.owner.techdemo.pa1.PA1BlockEntities;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/** 方块加热器的方块实体（仅作 ticker 载体，记录加热次数） */
public class HeaterBlockEntity extends BlockEntity {
    private int heats = 0;

    public HeaterBlockEntity(BlockPos pos, BlockState state) {
        super(PA1BlockEntities.HEATER, pos, state);
    }

    public int getHeats() { return heats; }
    public void increment() { this.heats++; markDirty(); }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Heats", heats);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.heats = nbt.getInt("Heats");
    }
}
