package com.owner.techdemo.frontier2.entity;

import com.owner.techdemo.frontier2.Frontier2BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1 build20a — 物流传送带（真实机器联动）。
 *
 * facing = 输出方向。每 tick 从背面容器拉 1 个物品进 buffer，
 * 再从 buffer 推 1 个物品到正面容器。多条传送带串联即形成物流线。
 * buffer 用 NBT 持久化。客户端在带面上画移动物品粒子。
 */
public class ConveyorBlockEntity extends BlockEntity {

    public final SimpleInventory buffer = new SimpleInventory(9);
    private Direction facing = Direction.NORTH;
    private int moved = 0;

    public ConveyorBlockEntity(BlockPos pos, BlockState state) {
        super(Frontier2BlockEntities.CONVEYOR, pos, state);
    }

    public Direction getFacing() { return facing; }
    public void setFacing(Direction d) { this.facing = d; markDirty(); }
    public int getMoved() { return moved; }

    public static void tick(World world, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        if (world.isClient) return;
        // 每 8 tick 搬运一次
        if (world.getTime() % 8 != 0) return;

        BlockPos front = pos.offset(be.facing);
        BlockPos back = pos.offset(be.facing.getOpposite());

        // 1) 从 buffer 推物品到正面容器
        Inventory target = inventoryAt(world, front);
        if (target != null) {
            for (int i = 0; i < be.buffer.size(); i++) {
                ItemStack stack = be.buffer.getStack(i);
                if (stack.isEmpty()) continue;
                if (insertInto(target, stack, be.facing.getOpposite())) {
                    be.moved++;
                    be.markDirty();
                    break;
                }
            }
        }

        // 2) 从背面容器拉物品进 buffer
        Inventory source = inventoryAt(world, back);
        if (source != null && !be.isFull()) {
            for (int i = 0; i < source.size(); i++) {
                ItemStack stack = source.getStack(i);
                if (stack.isEmpty()) continue;
                ItemStack copy = stack.copy();
                copy.setCount(1);
                if (be.insert(copy)) {
                    stack.decrement(1);
                    be.markDirty();
                    break;
                }
            }
        }
    }

    /** 插入一个物品到库存（任意槽），成功 true */
    private boolean insert(ItemStack stack) {
        for (int i = 0; i < buffer.size(); i++) {
            ItemStack slot = buffer.getStack(i);
            if (slot.isEmpty()) { buffer.setStack(i, stack.copy()); return true; }
            if (slot.getItem() == stack.getItem() && slot.getCount() < slot.getMaxCount()) {
                slot.increment(1); return true;
            }
        }
        return false;
    }

    private boolean isFull() {
        for (int i = 0; i < buffer.size(); i++) {
            ItemStack s = buffer.getStack(i);
            if (s.isEmpty() || s.getCount() < s.getMaxCount()) return false;
        }
        return true;
    }

    /** 推入目标库存，side 可为 null */
    private static boolean insertInto(Inventory inv, ItemStack stack, Direction side) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack slot = inv.getStack(i);
            if (slot.isEmpty()) { inv.setStack(i, stack.copy()); stack.decrement(stack.getCount()); return true; }
            if (slot.getItem() == stack.getItem() && slot.getCount() < slot.getMaxCount()) {
                int room = slot.getMaxCount() - slot.getCount();
                int n = Math.min(room, stack.getCount());
                slot.increment(n); stack.decrement(n); return true;
            }
        }
        return false;
    }

    private static Inventory inventoryAt(World world, BlockPos pos) {
        BlockEntity be = world.getBlockEntity(pos);
        return be instanceof Inventory inv ? inv : null;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("facing", facing.getName());
        nbt.putInt("moved", moved);
        NbtCompound inv = new NbtCompound();
        for (int i = 0; i < buffer.size(); i++) {
            ItemStack s = buffer.getStack(i);
            if (!s.isEmpty()) inv.put("s" + i, s.writeNbt(new NbtCompound()));
        }
        nbt.put("buffer", inv);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        Direction d = Direction.byName(nbt.getString("facing"));
        facing = d == null ? Direction.NORTH : d;
        moved = nbt.getInt("moved");
        NbtCompound inv = nbt.getCompound("buffer");
        for (int i = 0; i < buffer.size(); i++) {
            if (inv.contains("s" + i, 10)) buffer.setStack(i, ItemStack.fromNbt(inv.getCompound("s" + i)));
        }
    }
}
