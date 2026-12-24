package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

/** 蒸馏塔：热网 ≥220°C + 140 kJ + 背面水 500 mB，蜂蜜瓶 → 糖 ×3。 */
public class DistillationTowerBlockEntity extends ProcessMachineBlockEntity {
    public DistillationTowerBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.DISTILLATION_TOWER, pos, state);
    }

    @Override public double minTemp() { return 220.0; }
    @Override public double heatPerCycle() { return 140.0; }
    @Override public int cycleTicks() { return 100; }
    @Override public String fluidRequirement() { return Fluid220b.WATER; }
    @Override public int fluidMb() { return 500; }
    @Override public Item input0() { return Items.HONEY_BOTTLE; }
    @Override public ItemStack outputStack() { return new ItemStack(Items.SUGAR, 3); }
}
