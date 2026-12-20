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
 * 1.2 Beta 1.1 build83a — 输出总线。智能物流网络节点，真实逻辑+NBT。
 */
public class ExportBusBlockEntity extends BlockEntity {

    private int cycles = 0;
    private Direction facing = Direction.NORTH;
    private int moved = 0;
    private final net.minecraft.inventory.SimpleInventory request = new net.minecraft.inventory.SimpleInventory(1);

    public ExportBusBlockEntity(BlockPos pos, BlockState state) {
        super(LogiNetBlockEntities.EXPORT, pos, state);
    }

    public int getCycles() { return cycles; }
    public Direction getFacing(){return facing;} public void setFacing(Direction d){facing=d;markDirty();} public int getMoved(){return moved;} public net.minecraft.inventory.SimpleInventory getRequest(){return request;}

    /** 在范围内找存储核心 */
    public static StorageCoreBlockEntity findCore(World world, BlockPos pos) {
        for (int x=-6;x<=6;x++) for (int y=-3;y<=3;y++) for (int z=-6;z<=6;z++) {
            BlockEntity be = world.getBlockEntity(pos.add(x,y,z));
            if (be instanceof StorageCoreBlockEntity core) return core;
        }
        return null;
    }

    public static void tick(World world, BlockPos pos, BlockState state, ExportBusBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 输出总线：从存储核心取指定物品，放入面向的容器
        StorageCoreBlockEntity core = findCore(world, pos);
        BlockEntity front = world.getBlockEntity(pos.offset(be.facing));
        if (core != null && front instanceof Inventory inv && !be.request.isEmpty()) {
            ItemStack got = core.extract(be.request.getStack(0), 64);
            if (!got.isEmpty()) {
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack slot = inv.getStack(i);
                    if (slot.isEmpty()) { inv.setStack(i, got); be.moved += got.getCount(); be.markDirty(); break; }
                    if (ItemStack.areItemsEqual(slot, got) && slot.getCount() < slot.getMaxCount()) {
                        int n = Math.min(got.getCount(), slot.getMaxCount() - slot.getCount());
                        slot.increment(n); got.decrement(n); be.moved += n; be.markDirty(); break;
                    }
                }
            }
        }
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putString("facing", facing.getName()); nbt.putInt("moved", moved);
        ItemStack r = request.getStack(0); if(!r.isEmpty()) nbt.put("req", r.writeNbt(new NbtCompound()));
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        Direction d = Direction.byName(nbt.getString("facing")); facing = d==null?Direction.NORTH:d; moved = nbt.getInt("moved");
        if(nbt.contains("req",10)) request.setStack(0, ItemStack.fromNbt(nbt.getCompound("req")));
    }
}
