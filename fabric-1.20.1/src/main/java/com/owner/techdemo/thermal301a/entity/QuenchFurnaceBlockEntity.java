package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import com.owner.techdemo.thermal301a.Thermal301aItems;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

/** 淬火炉：热网 ≥700°C + 180 kJ + 背面冷却液 500 mB，铁锭 → 淬火钢锭。 */
public class QuenchFurnaceBlockEntity extends ProcessMachineBlockEntity {
    public QuenchFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.QUENCH_FURNACE, pos, state);
    }

    @Override public double minTemp() { return 700.0; }
    @Override public double heatPerCycle() { return 180.0; }
    @Override public int cycleTicks() { return 100; }
    @Override public String fluidRequirement() { return Fluid220b.COOLANT; }
    @Override public int fluidMb() { return 500; }
    @Override public Item input0() { return Items.IRON_INGOT; }
    @Override public ItemStack outputStack() { return new ItemStack(Thermal301aItems.STEEL_INGOT, 1); }
}
