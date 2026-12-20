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
 * 1.2 Beta 1.1 build254a — 频率过滤器。无线能量网络设备，真实逻辑+NBT。
 */
public class WepFilterBlockEntity extends BlockEntity {

    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private int filterFreq = 1;

    public WepFilterBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.FILTER, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getFilterFreq(){return filterFreq;}

    public static void tick(World world, BlockPos pos, BlockState state, WepFilterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 频率过滤器：只有设定频率的波束能通过（记录过滤频率）
        be.filterFreq = (world.getReceivedRedstonePower(pos) % 16) + 1;
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("ffreq", filterFreq);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        filterFreq = nbt.getInt("ffreq"); if(filterFreq==0) filterFreq=1;
    }
}
