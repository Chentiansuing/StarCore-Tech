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
 * 1.2 Beta 1.1 build254a — 波束监视器。无线能量网络设备，真实逻辑+NBT。
 */
public class WepMonitorBlockEntity extends BlockEntity {

    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private int linkedCount = 0;
    private float peakEff = 0f;

    public WepMonitorBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.MONITOR, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getLinkedCount(){return linkedCount;} public float getPeakEff(){return peakEff;}

    public static void tick(World world, BlockPos pos, BlockState state, WepMonitorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 监视器：扫描附近接收器的链路效率与频率
        int linked = 0; float eff = 0f;
        for (int x=-8;x<=8;x+=2) for (int y=-4;y<=4;y+=2) for (int z=-8;z<=8;z+=2) {
            BlockEntity n = world.getBlockEntity(pos.add(x,y,z));
            if (n instanceof ReceiverBlockEntity r && r.isLinked()) { linked++; eff = Math.max(eff, r.getEfficiency()); }
        }
        be.linkedCount = linked; be.peakEff = eff;
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("linked", linkedCount); nbt.putFloat("eff", peakEff);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        linkedCount = nbt.getInt("linked"); peakEff = nbt.getFloat("eff");
    }
}
