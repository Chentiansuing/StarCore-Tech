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
 * 1.2 Beta 1.1 build254a — 网络控制器。无线能量网络设备，真实逻辑+NBT。
 */
public class WepControllerBlockEntity extends BlockEntity {

    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private boolean enabled = false;

    public WepControllerBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.CONTROLLER, pos, state);
    }

    public int getCycles() { return cycles; }
    public boolean isEnabled(){return enabled;}

    public static void tick(World world, BlockPos pos, BlockState state, WepControllerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 控制器：红石信号全局开关（相邻设备查询）
        be.enabled = world.getReceivedRedstonePower(pos) > 0;
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putBoolean("enabled", enabled);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        enabled = nbt.getBoolean("enabled");
    }
}
