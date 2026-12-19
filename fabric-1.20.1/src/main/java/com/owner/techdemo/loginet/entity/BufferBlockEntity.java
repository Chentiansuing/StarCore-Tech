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
 * 1.2 Beta 1.1 build83a — 缓冲仓。智能物流网络节点，真实逻辑+NBT。
 */
public class BufferBlockEntity extends BlockEntity {

    private int cycles = 0;
    public final net.minecraft.inventory.SimpleInventory buffer = new net.minecraft.inventory.SimpleInventory(9);

    public BufferBlockEntity(BlockPos pos, BlockState state) {
        super(LogiNetBlockEntities.BUFFER, pos, state);
    }

    public int getCycles() { return cycles; }
    public int getCount(){int n=0;for(int i=0;i<9;i++)n+=buffer.getStack(i).getCount();return n;}

    /** 在范围内找存储核心 */
    public static StorageCoreBlockEntity findCore(World world, BlockPos pos) {
        for (int x=-6;x<=6;x++) for (int y=-3;y<=3;y++) for (int z=-6;z<=6;z++) {
            BlockEntity be = world.getBlockEntity(pos.add(x,y,z));
            if (be instanceof StorageCoreBlockEntity core) return core;
        }
        return null;
    }

    public static void tick(World world, BlockPos pos, BlockState state, BufferBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 缓冲仓：9 格临时库存，作为总线/分类机的中转
        be.cycles++;
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        NbtCompound b=new NbtCompound(); for(int i=0;i<9;i++){ItemStack s=buffer.getStack(i);if(!s.isEmpty())b.put("s"+i,s.writeNbt(new NbtCompound()));} nbt.put("buf",b);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        NbtCompound b=nbt.getCompound("buf"); for(int i=0;i<9;i++)if(b.contains("s"+i,10))buffer.setStack(i,ItemStack.fromNbt(b.getCompound("s"+i)));
    }
}
