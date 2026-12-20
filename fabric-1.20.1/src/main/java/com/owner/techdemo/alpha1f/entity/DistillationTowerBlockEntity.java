package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 蒸馏塔 - 提升溶液纯度，输出纯度等级 0-15 */
public class DistillationTowerBlockEntity extends BlockEntity {
    private int purity = 0;
    private int distilled = 0;    public int getPurity() { return purity; }
    public int getDistilled() { return distilled; }
    public DistillationTowerBlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.DISTILLATION_TOWER, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, DistillationTowerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 40 != 0) return;
        BlockEntity below = world.getBlockEntity(pos.down());
        if (below instanceof SolutionTankBlockEntity tank && tank.getFluid() > 0) {
            int got = tank.extract(10);
            be.purity = Math.min(15, be.purity + got);
            be.distilled += got; be.markDirty();
        }
        world.updateComparators(pos, state.getBlock());
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("purity", purity);
        nbt.putInt("distilled", distilled);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.purity = nbt.getInt("purity");
        this.distilled = nbt.getInt("distilled");
    }
}
