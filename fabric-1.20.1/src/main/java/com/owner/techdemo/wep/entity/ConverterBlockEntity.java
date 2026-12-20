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
 * 1.2 Beta 1.1 build254a — 能量转换器。无线能量网络设备，真实逻辑+NBT。
 */
public class ConverterBlockEntity extends BlockEntity {

    private int cycles = 0;
    private int energy = 0;
    private int converted = 0;
    public static final int CAPACITY = 8000;

    public ConverterBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.CONVERTER, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getEnergy(){return energy;} public int getConverted(){return converted;}
    public int extractEnergy(int a,boolean s){int x=Math.min(a,energy);if(!s){energy-=x;markDirty();}return x;}

    public static void tick(World world, BlockPos pos, BlockState state, ConverterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 转换器：把蒸汽接口能量转成电能输出（跨系统）
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof com.owner.techdemo.steampower.ISteamHandler s && s.getSteam() >= 20) {
                s.extractSteam(20, false);
                be.energy = Math.min(8000, be.energy + 80); be.converted += 80; be.markDirty();
                break;
            }
        }
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("energy", energy); nbt.putInt("conv", converted);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        energy = nbt.getInt("energy"); converted = nbt.getInt("conv");
    }
}
