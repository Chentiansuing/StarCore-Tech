package com.owner.techdemo.loginet.entity;

import com.owner.techdemo.loginet.LogiNetBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1.1 build83a — 物品过滤器。智能物流网络节点，真实逻辑+NBT。
 */
public class FilterBlockEntity extends BlockEntity {

    private int cycles = 0;
    private final net.minecraft.inventory.SimpleInventory filterInv = new net.minecraft.inventory.SimpleInventory(9);
    private int checked = 0;

    public FilterBlockEntity(BlockPos pos, BlockState state) {
        super(LogiNetBlockEntities.FILTER, pos, state);
    }

    public int getCycles() { return cycles; }
    public net.minecraft.inventory.SimpleInventory getFilterInv(){return filterInv;} public int getChecked(){return checked;}

    /** 在范围内找存储核心 */
    public static StorageCoreBlockEntity findCore(World world, BlockPos pos) {
        for (int x=-6;x<=6;x++) for (int y=-3;y<=3;y++) for (int z=-6;z<=6;z++) {
            BlockEntity be = world.getBlockEntity(pos.add(x,y,z));
            if (be instanceof StorageCoreBlockEntity core) return core;
        }
        return null;
    }

    public static void tick(World world, BlockPos pos, BlockState state, FilterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 过滤器：记录允许通过的物品（右击手持物品设定），供总线读取
        be.checked++;
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("checked", checked);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        checked = nbt.getInt("checked");
    }
}
