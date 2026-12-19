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
 * 1.2 Beta 1.1 build83a — 访问终端。智能物流网络节点，真实逻辑+NBT。
 */
public class AccessTerminalBlockEntity extends BlockEntity {

    private int cycles = 0;
    private int types = 0;

    public AccessTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(LogiNetBlockEntities.ACCESS, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getTypes(){return types;}

    /** 在范围内找存储核心 */
    public static StorageCoreBlockEntity findCore(World world, BlockPos pos) {
        for (int x=-6;x<=6;x++) for (int y=-3;y<=3;y++) for (int z=-6;z<=6;z++) {
            BlockEntity be = world.getBlockEntity(pos.add(x,y,z));
            if (be instanceof StorageCoreBlockEntity core) return core;
        }
        return null;
    }

    public static void tick(World world, BlockPos pos, BlockState state, AccessTerminalBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 访问终端：显示范围内核心的库存摘要
        StorageCoreBlockEntity core = findCore(world, pos);
        be.types = core == null ? 0 : core.getTypes();
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putInt("types", types);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        types = nbt.getInt("types");
    }
}
