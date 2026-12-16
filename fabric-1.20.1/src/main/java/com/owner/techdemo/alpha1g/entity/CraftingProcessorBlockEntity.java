package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build379a: 合成处理器 - 为邻近合成核心提供加速 */
public class CraftingProcessorBlockEntity extends BlockEntity {
    private int boost = 1;
    private boolean linked = false;
    private int cycles = 0;
    public CraftingProcessorBlockEntity(BlockPos pos, BlockState state) { super(Alpha1gBlockEntities.CRAFTING_PROCESSOR, pos, state); }
    public int getBoost() { return boost; }
    public void setBoost(int v) { this.boost = v; markDirty(); }
    public boolean getLinked() { return linked; }
    public boolean isLinked() { return linked; }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, CraftingProcessorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        boolean linked = false;
        for (int dx=-3;dx<=3;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-3;dz<=3;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof NetCraftCoreBlockEntity) linked = true;
        }
        be.linked = linked; if (linked) be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("boost", boost);
        nbt.putBoolean("linked", linked);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.boost = nbt.getInt("boost");
        this.linked = nbt.getBoolean("linked");
        this.cycles = nbt.getInt("cycles");
    }
}
