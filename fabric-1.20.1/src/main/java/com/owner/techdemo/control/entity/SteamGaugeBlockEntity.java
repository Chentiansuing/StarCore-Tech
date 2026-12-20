package com.owner.techdemo.control.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.control.ControlBlockEntities;
import com.owner.techdemo.steampower.ISteamHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1.1 build30a — 蒸汽压力表。参与中央监控网络，真实读取相邻系统数据。
 */
public class SteamGaugeBlockEntity extends BlockEntity {

    private int value = 0;

    public SteamGaugeBlockEntity(BlockPos pos, BlockState state) {
        super(ControlBlockEntities.STEAM_GAUGE, pos, state);
    }

    public int getValue() { return value; }

    public static void tick(World world, BlockPos pos, BlockState state, SteamGaugeBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 蒸汽表：统计相邻 5 格蒸汽总量
        int total = 0;
        for (int x=-2;x<=2;x++) for (int y=-1;y<=1;y++) for (int z=-2;z<=2;z++) {
            BlockEntity n = world.getBlockEntity(pos.add(x,y,z));
            if (n instanceof ISteamHandler s) total += s.getSteam();
        }
        be.value = total;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("value", value);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        value = nbt.getInt("value");
    }
}
