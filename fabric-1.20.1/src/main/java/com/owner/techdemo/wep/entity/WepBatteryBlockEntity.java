package com.owner.techdemo.wep.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.wep.WepBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1.1 build254a — 无线储能电池。无线能量网络设备，真实逻辑+NBT。
 */
public class WepBatteryBlockEntity extends BlockEntity {

    private int cycles = 0;
    private int energy = 0;
    public static final int CAPACITY = 20000;

    public WepBatteryBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.BATTERY, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getEnergy(){return energy;}
    public int getCapacity(){return CAPACITY;}
    public int receiveEnergy(int a,boolean s){int x=Math.min(a,CAPACITY-energy);if(!s){energy+=x;markDirty();}return x;}
    public int extractEnergy(int a,boolean s){int x=Math.min(a,energy);if(!s){energy-=x;markDirty();}return x;}

    public static void tick(World world, BlockPos pos, BlockState state, WepBatteryBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 无线电池：大容量储能，自动从相邻能量接口充放电
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler h && n != be) {
                if (be.energy < CAPACITY && h.getEnergy() > be.energy) {
                    be.energy += h.extractEnergy(Math.min(200, CAPACITY - be.energy), false);
                } else if (be.energy > 0 && h.getCapacity() - h.getEnergy() > 0) {
                    be.energy -= h.receiveEnergy(Math.min(200, be.energy), false);
                }
                be.markDirty(); break;
            }
        }
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("energy", energy);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        energy = nbt.getInt("energy");
    }
}
