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
 * 1.2 Beta 1.1 build254a — 信号放大器。无线能量网络设备，真实逻辑+NBT。
 */
public class AmplifierBlockEntity extends BlockEntity {

    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private int energy = 0;
    private int amplified = 0;

    public AmplifierBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.AMPLIFIER, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getEnergy(){return energy;} public int getAmplified(){return amplified;}
    public int receiveEnergy(int a,boolean s){int x=Math.min(a,8000-energy);if(!s){energy+=x;markDirty();}return x;}

    public static void tick(World world, BlockPos pos, BlockState state, AmplifierBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 放大器：消耗自身缓存能量，增强发射功率（向相邻发射塔注入）
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof TransmitterBlockEntity t && be.energy > 0) {
                int give = Math.min(50, be.energy);
                t.receiveEnergy(give, false);
                be.energy -= give; be.amplified += give; be.markDirty();
                break;
            }
        }
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("energy", energy); nbt.putInt("amp", amplified);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        energy = nbt.getInt("energy"); amplified = nbt.getInt("amp");
    }
}
