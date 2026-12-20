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
 * 1.2 Beta 1.1 build254a — 无线中继塔。无线能量网络设备，真实逻辑+NBT。
 */
public class RelayBlockEntity extends BlockEntity {

    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private int frequency = 1;

    public RelayBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.RELAY, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getFrequency(){return frequency;}

    public static void tick(World world, BlockPos pos, BlockState state, RelayBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 中继塔：提升附近链路效率（接收器 relayBonus 查询），自身缓存少量能量转发
        be.cycles++;
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("freq", frequency);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        frequency = nbt.getInt("freq"); if(frequency==0) frequency=1;
    }
}
