package com.owner.techdemo.alpha4.entity;

import com.owner.techdemo.alpha4.Alpha4BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** 机械臂 - 抓取前方掉落物放进目标容器 / 从容器取出放到地面 */
public class RoboticArmBlockEntity extends BlockEntity {
    public static final int REACH = 5;
    private boolean running = true;
    private int grabbed = 0;

    public RoboticArmBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha4BlockEntities.ROBOTIC_ARM, pos, state);
    }

    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public int getGrabbed() { return grabbed; }

    public static void tick(World world, BlockPos pos, BlockState state, RoboticArmBlockEntity be) {
        if (world.isClient || !be.running || world.getTime()%10 != 0) return;
        // 目标容器：正下方
        BlockPos targetPos = pos.down();
        net.minecraft.block.entity.BlockEntity te = world.getBlockEntity(targetPos);
        if (!(te instanceof Inventory inv)) return;
        // 抓取附近掉落物放进容器
        Box box = new Box(pos.getX()-REACH, pos.getY()-REACH, pos.getZ()-REACH,
                pos.getX()+REACH+1, pos.getY()+1, pos.getZ()+REACH+1);
        for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, box, e->true)) {
            for (int slot = 0; slot < inv.size(); slot++) {
                if (inv.getStack(slot).isEmpty()) {
                    inv.setStack(slot, item.getStack().copy());
                    item.discard();
                    inv.markDirty();
                    be.grabbed++;
                    be.markDirty();
                    return;
                }
            }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.putBoolean("Running", running); nbt.putInt("Grabbed", grabbed);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt); this.running = nbt.getBoolean("Running"); this.grabbed = nbt.getInt("Grabbed");
    }
}
