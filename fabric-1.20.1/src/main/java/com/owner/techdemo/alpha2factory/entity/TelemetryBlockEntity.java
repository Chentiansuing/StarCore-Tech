package com.owner.techdemo.alpha2factory.entity;

import com.owner.techdemo.alpha2factory.Alpha2FactoryBlockEntities;
import com.owner.techdemo.alpha2factory.FactoryGrid;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 四网遥测台：将工厂配额按 0..15 级输出为红石信号，供外部逻辑使用。 */
public final class TelemetryBlockEntity extends FactoryMachineBlockEntity {

    public TelemetryBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2FactoryBlockEntities.TELEMETRY, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, TelemetryBlockEntity be) {
        be.onTick(world, pos);
    }

    @Override public String factoryRole() { return "telemetry"; }

    @Override
    protected void onCycle(World world, BlockPos pos) {
        signal = FactoryGrid.at(world, pos).quotaLevel;
    }
}
