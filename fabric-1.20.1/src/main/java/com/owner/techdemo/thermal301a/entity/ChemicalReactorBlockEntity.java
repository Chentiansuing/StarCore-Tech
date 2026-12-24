package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import com.owner.techdemo.thermal301a.Thermal301aItems;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

/** 化工反应釜：热网 ≥280°C + 160 kJ + 背面电解液 500 mB，煤炭 → 聚合物颗粒 ×2。 */
public class ChemicalReactorBlockEntity extends ProcessMachineBlockEntity {
    public ChemicalReactorBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.CHEMICAL_REACTOR, pos, state);
    }

    @Override public double minTemp() { return 280.0; }
    @Override public double heatPerCycle() { return 160.0; }
    @Override public int cycleTicks() { return 100; }
    @Override public String fluidRequirement() { return Fluid220b.ELECTROLYTE; }
    @Override public int fluidMb() { return 500; }
    @Override public Item input0() { return Items.COAL; }
    @Override public ItemStack outputStack() { return new ItemStack(Thermal301aItems.POLYMER, 2); }
}
