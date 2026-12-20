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
 * 1.2 Beta 1.1 build254a — 信号天线。无线能量网络设备，真实逻辑+NBT。
 */
public class AntennaBlockEntity extends BlockEntity {

    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private int gain = 0;

    public AntennaBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.ANTENNA, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getGain(){return gain;}

    public static void tick(World world, BlockPos pos, BlockState state, AntennaBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 天线：增加发射塔有效射程（记录增强等级）
        be.gain = world.getReceivedRedstonePower(pos) / 5;
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("gain", gain);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        gain = nbt.getInt("gain");
    }
}
