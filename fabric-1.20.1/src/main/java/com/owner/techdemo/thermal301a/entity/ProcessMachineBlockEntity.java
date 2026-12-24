package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.fluid220b.FluidGrid;
import com.owner.techdemo.thermal301a.Thermal301aBlocks;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 热工工艺设备基类：温度门槛 + 真实耗热 + 可选流体消耗 + 槽位配方。 */
public abstract class ProcessMachineBlockEntity extends ThermalMachineBlockEntity {

    protected ProcessMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 3);
    }

    public abstract Item input0();
    public Item input1() { return null; }
    public abstract ItemStack outputStack();

    /** 需要从背面流体网消耗的工艺流体 ID；空串表示不需要。 */
    public String fluidRequirement() { return ""; }
    public int fluidMb() { return 0; }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }
    @Override public int outputSlot() { return 2; }

    protected Direction fluidSide(World world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        Direction f = s.contains(Thermal301aBlocks.FacingMachineBlock.FACING)
                ? s.get(Thermal301aBlocks.FacingMachineBlock.FACING) : Direction.NORTH;
        return f.getOpposite();
    }

    private boolean hasInputs() {
        if (!inventory.getStack(0).isOf(input0())) return false;
        if (input1() != null && !inventory.getStack(1).isOf(input1())) return false;
        ItemStack out = inventory.getStack(outputSlot());
        ItemStack prod = outputStack();
        return out.isEmpty() || (out.isOf(prod.getItem()) && out.getCount() + prod.getCount() <= out.getMaxCount());
    }

    private void consumeInputs() {
        inventory.getStack(0).decrement(1);
        if (input1() != null) inventory.getStack(1).decrement(1);
        ItemStack out = inventory.getStack(outputSlot());
        ItemStack prod = outputStack();
        if (out.isEmpty()) inventory.setStack(outputSlot(), prod);
        else out.increment(prod.getCount());
        inventory.markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, ProcessMachineBlockEntity be) {
        if (world.isClient || world.getTime() % be.cycleTicks() != 0) return;
        if (!be.refreshPower(world, pos) || !be.heatReady(world, pos) || !be.hasInputs()) {
            be.active = false;
            return;
        }
        String fluid = be.fluidRequirement();
        int mb = be.fluidMb();
        if (!fluid.isEmpty() && mb > 0) {
            FluidGrid.Grid fg = FluidGrid.at(world, pos.offset(be.fluidSide(world, pos)));
            if (!fg.hasFluid(fluid) || fg.peakPressure < 60.0) { be.active = false; return; }
        }
        if (!be.consumeCycleHeat(world, pos)) { be.active = false; return; }
        if (!fluid.isEmpty() && mb > 0) {
            FluidGrid.Grid fg = FluidGrid.at(world, pos.offset(be.fluidSide(world, pos)));
            if (fg.consume(world, fluid, mb) != mb) {
                ThermalGrid.at(world, pos).inject(world, be.heatPerCycle());
                be.active = false;
                return;
            }
        }
        be.consumeInputs();
        be.active = true;
        be.countWork();
        be.pushOutput(world, pos);
    }
}
