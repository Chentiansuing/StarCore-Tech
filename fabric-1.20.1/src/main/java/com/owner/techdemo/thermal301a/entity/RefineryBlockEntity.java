package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import com.owner.techdemo.thermal301a.Thermal301aItems;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

/** 合金精炼炉：热网 ≥1000°C + 260 kJ，淬火钢锭 + 铜锭 → 热工合金板 ×2。 */
public class RefineryBlockEntity extends ProcessMachineBlockEntity {
    public RefineryBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.REFINERY, pos, state);
    }

    @Override public double minTemp() { return 1000.0; }
    @Override public double heatPerCycle() { return 260.0; }
    @Override public int cycleTicks() { return 120; }
    @Override public Item input0() { return Thermal301aItems.STEEL_INGOT; }
    @Override public Item input1() { return Items.COPPER_INGOT; }
    @Override public ItemStack outputStack() { return new ItemStack(Thermal301aItems.ALLOY_PLATE, 2); }
}
