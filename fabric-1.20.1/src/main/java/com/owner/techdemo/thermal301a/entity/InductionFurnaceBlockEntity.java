package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

/** 感应炉：12 A / ≥180 V，热源 1050°C，每 20 tick 向热网注入 400 kJ；粗铜 → 铜锭。 */
public class InductionFurnaceBlockEntity extends HeatSourceBlockEntity {
    public InductionFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.INDUCTION_FURNACE, pos, state);
    }

    @Override public double ratedAmps() { return 12.0; }
    @Override public double minVoltage() { return 180.0; }
    @Override protected double sourceTemperature() { return 1050.0; }
    @Override public double heatOutputKj() { return 400.0; }
    @Override public net.minecraft.item.Item inputItem() { return Items.RAW_COPPER; }
    @Override public net.minecraft.item.Item outputItem() { return Items.COPPER_INGOT; }
}
