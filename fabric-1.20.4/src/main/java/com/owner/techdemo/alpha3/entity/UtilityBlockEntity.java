package com.owner.techdemo.alpha3.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * 通用工具方块实体 - 承载多种小功能（按 kind）：
 * trash(垃圾桶) / collector(收集器) / magnet(磁吸器) / buffer(缓存器) /
 * timer(定时器) / counter(计数器) / distributor(分配器)
 */
public class UtilityBlockEntity extends BlockEntity {
    private final String kind;
    private final SimpleInventory inventory = new SimpleInventory(9);
    private int counter = 0;
    private boolean active = false;

    public UtilityBlockEntity(BlockPos pos, BlockState state, String kind,
                              net.minecraft.block.entity.BlockEntityType<?> type) {
        super(type, pos, state);
        this.kind = kind;
    }

    public SimpleInventory getInventory() { return inventory; }
    public String getKind() { return kind; }
    public int getCounter() { return counter; }
    public boolean isActive() { return active; }

    public static void tick(World world, BlockPos pos, BlockState state, UtilityBlockEntity be) {
        if (world.isClient) return;
        be.counter++;
        switch (be.kind) {
            case "trash" -> {
                // 每 tick 清空库存（销毁物品）
                for (int i = 0; i < be.inventory.size(); i++) be.inventory.setStack(i, ItemStack.EMPTY);
            }
            case "collector" -> {
                // 吸取周围 2 格掉落物
                if (world.getTime()%5==0) {
                    Box box = new Box(pos.getX()-2,pos.getY()-1,pos.getZ()-2,
                            pos.getX()+3,pos.getY()+2,pos.getZ()+3);
                    for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, box, e->true)) {
                        ItemStack rem = be.inventory.addStack(item.getStack().copy());
                        item.setStack(rem);
                        if (rem.isEmpty()) { item.discard(); break; }
                    }
                }
            }
            case "magnet" -> {
                // 吸引 5 格内掉落物向自身移动
                Box box = new Box(pos.getX()-5,pos.getY()-2,pos.getZ()-5,
                        pos.getX()+6,pos.getY()+3,pos.getZ()+6);
                for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, box, e->true)) {
                    double dx = pos.getX()+0.5-item.getX(), dy = pos.getY()+1-item.getY(), dz = pos.getZ()+0.5-item.getZ();
                    double d = Math.sqrt(dx*dx+dy*dy+dz*dz);
                    if (d>0.1) item.setVelocity(dx/d*0.15, dy/d*0.15, dz/d*0.15);
                }
            }
            case "timer" -> {
                // 每 100 tick 切换激活状态
                be.active = (be.counter % 100) < 50;
            }
            case "counter" -> {
                // 统计周围掉落物数量
                Box box = new Box(pos.getX()-3,pos.getY(),pos.getZ()-3,
                        pos.getX()+4,pos.getY()+3,pos.getZ()+4);
                be.counter = world.getEntitiesByClass(ItemEntity.class, box, e->true).size();
            }
            default -> {}
        }
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("Kind", kind); nbt.putInt("Counter", counter); nbt.putBoolean("Active", active);
        nbt.put("Inventory", inventory.toNbtList());
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.counter = nbt.getInt("Counter"); this.active = nbt.getBoolean("Active");
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
    }
}
