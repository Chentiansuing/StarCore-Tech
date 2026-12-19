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
 * 1.2 Beta 1.1 build83a — 输入总线。智能物流网络节点，真实逻辑+NBT。
 */
public class ImportBusBlockEntity extends BlockEntity {

    private int cycles = 0;
    private Direction facing = Direction.NORTH;
    private int moved = 0;

    public ImportBusBlockEntity(BlockPos pos, BlockState state) {
        super(LogiNetBlockEntities.IMPORT, pos, state);
    }

    public int getCycles() { return cycles; }
    public Direction getFacing(){return facing;} public void setFacing(Direction d){facing=d;markDirty();} public int getMoved(){return moved;}

    /** 在范围内找存储核心 */
    public static StorageCoreBlockEntity findCore(World world, BlockPos pos) {
        for (int x=-6;x<=6;x++) for (int y=-3;y<=3;y++) for (int z=-6;z<=6;z++) {
            BlockEntity be = world.getBlockEntity(pos.add(x,y,z));
            if (be instanceof StorageCoreBlockEntity core) return core;
        }
        return null;
    }

    public static void tick(World world, BlockPos pos, BlockState state, ImportBusBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 输入总线：从面向的容器抽物品，存入相邻/范围内存储核心
        BlockEntity front = world.getBlockEntity(pos.offset(be.facing));
        StorageCoreBlockEntity core = findCore(world, pos);
        if (front instanceof Inventory inv && core != null) {
            for (int i = 0; i < inv.size(); i++) {
                ItemStack s = inv.getStack(i);
                if (s.isEmpty()) continue;
                int took = core.insert(s, s.getCount());
                if (took > 0) { s.decrement(took); be.moved += took; be.markDirty(); break; }
            }
        }
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putString("facing", facing.getName()); nbt.putInt("moved", moved);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        Direction d = Direction.byName(nbt.getString("facing")); facing = d==null?Direction.NORTH:d; moved = nbt.getInt("moved");
    }
}
