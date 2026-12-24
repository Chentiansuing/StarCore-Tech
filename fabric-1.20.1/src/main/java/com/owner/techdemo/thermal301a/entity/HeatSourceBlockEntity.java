package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.thermal301a.Thermal301a;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 电热热源基类：消耗市电向热网注入真实 kJ，同时完成粗炼（原料 → 锭）。 */
public abstract class HeatSourceBlockEntity extends ThermalMachineBlockEntity {

    protected HeatSourceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 2);
    }

    protected abstract double sourceTemperature();
    @Override public abstract double heatOutputKj();
    public abstract Item inputItem();
    public abstract Item outputItem();

    @Override public double minTemp() { return 0.0; }
    @Override public double heatPerCycle() { return 0.0; }
    @Override public int outputSlot() { return 1; }

    public static void tick(World world, BlockPos pos, BlockState state, HeatSourceBlockEntity be) {
        if (world.isClient) return;
        long t = world.getTime();
        if (t % 20 == 0) {
            boolean on = be.refreshPower(world, pos);
            be.sourceTemp = on ? be.sourceTemperature() : Thermal301a.AMBIENT;
            if (on) ThermalGrid.at(world, pos).inject(world, be.heatOutputKj());
        }
        if (t % 60 == 0 && be.refreshPower(world, pos)) {
            ItemStack in = be.inventory.getStack(0);
            ItemStack out = be.inventory.getStack(1);
            if (!in.isOf(be.inputItem()) || (!out.isEmpty() && !out.isOf(be.outputItem()))) return;
            in.decrement(1);
            if (out.isEmpty()) be.inventory.setStack(1, new ItemStack(be.outputItem()));
            else out.increment(1);
            be.inventory.markDirty();
            be.countWork();
            be.pushOutput(world, pos);
        }
    }
}
