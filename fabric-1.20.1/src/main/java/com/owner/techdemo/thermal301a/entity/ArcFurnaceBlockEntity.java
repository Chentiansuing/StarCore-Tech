package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

/** 电弧炉：16 A / ≥220 V，热源 1350°C，每 20 tick 向热网注入 600 kJ；粗铁 → 铁锭。 */
public class ArcFurnaceBlockEntity extends HeatSourceBlockEntity {
    public ArcFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.ARC_FURNACE, pos, state);
    }

    @Override public double ratedAmps() { return 16.0; }
    @Override public double minVoltage() { return 220.0; }
    @Override protected double sourceTemperature() { return 1350.0; }
    @Override public double heatOutputKj() { return 600.0; }
    @Override public net.minecraft.item.Item inputItem() { return Items.RAW_IRON; }
    @Override public net.minecraft.item.Item outputItem() { return Items.IRON_INGOT; }
}
