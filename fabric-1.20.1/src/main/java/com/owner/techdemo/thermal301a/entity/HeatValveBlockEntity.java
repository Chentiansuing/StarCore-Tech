package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import com.owner.techdemo.thermal301a.Thermal301aBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 热闸阀：右键开关，关闭时切断热网传导。 */
public class HeatValveBlockEntity extends ThermalMachineBlockEntity {
    private boolean open = true;

    public HeatValveBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.HEAT_VALVE, pos, state, 0);
    }

    public boolean isOpen() { return open; }

    public void toggle(World world, BlockPos pos) {
        open = !open;
        markDirty();
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == Thermal301aBlocks.HEAT_VALVE) {
            BlockState ns = s.with(Thermal301aBlocks.HeatValveBlock.OPEN, open);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }
    @Override public boolean conductsSide(Direction toward) { return open; }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("open", open);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        open = !nbt.contains("open") || nbt.getBoolean("open");
    }
}
