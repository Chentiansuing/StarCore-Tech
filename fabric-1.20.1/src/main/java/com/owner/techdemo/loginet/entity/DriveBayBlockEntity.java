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
 * 1.2 Beta 1.1 build83a — 驱动仓。智能物流网络节点，真实逻辑+NBT。
 */
public class DriveBayBlockEntity extends BlockEntity {

    private int cycles = 0;
    private int cells = 0;

    public DriveBayBlockEntity(BlockPos pos, BlockState state) {
        super(LogiNetBlockEntities.DRIVE, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getCells(){return cells;}

    /** 在范围内找存储核心 */
    public static StorageCoreBlockEntity findCore(World world, BlockPos pos) {
        for (int x=-6;x<=6;x++) for (int y=-3;y<=3;y++) for (int z=-6;z<=6;z++) {
            BlockEntity be = world.getBlockEntity(pos.add(x,y,z));
            if (be instanceof StorageCoreBlockEntity core) return core;
        }
        return null;
    }

    public static void tick(World world, BlockPos pos, BlockState state, DriveBayBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 驱动仓：统计相邻存储单元数，提供额外容量
        int cells = 0;
        for (Direction d : Direction.values()) {
            if (world.getBlockEntity(pos.offset(d)) instanceof StorageCellBlockEntity) cells++;
        }
        be.cells = cells;
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("cells", cells);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        cells = nbt.getInt("cells");
    }
}
