package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 传送带 —— 真搬运物品（背面抽→buffer→正面推） */
public class ConveyorBlockEntity extends BlockEntity {
    private int items = 0;
    private int speed = 8;
    private boolean running = false;
    private int direction = 0;
    public final SimpleInventory buffer = new SimpleInventory(9);

    public ConveyorBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.CONVEYOR, pos, state); }
    public int getItems() { return items; }
    public void setItems(int v) { this.items = v; markDirty(); }
    public int getSpeed() { return speed; }
    public void setSpeed(int v) { this.speed = v; markDirty(); }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public int getDirection() { return direction; }
    public void setDirection(int v) { this.direction = v; markDirty(); }
    public Direction facing() { return Direction.values()[Math.floorMod(direction, 6)]; }

    public static void tick(World world, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        if (world.isClient) return;
        int interval = Math.max(1, 16 - be.speed);
        if (world.getTime() % interval != 0) return;
        Direction f = be.facing();
        Inventory target = invAt(world, pos.offset(f));
        Inventory source = invAt(world, pos.offset(f.getOpposite()));
        if (target != null) {
            for (int i = 0; i < be.buffer.size(); i++) {
                ItemStack stack = be.buffer.getStack(i);
                if (stack.isEmpty()) continue;
                if (insertInto(target, stack)) { be.items++; be.setRunning(true); be.markDirty(); break; }
            }
        }
        if (source != null && !isFull(be.buffer)) {
            for (int i = 0; i < source.size(); i++) {
                ItemStack stack = source.getStack(i);
                if (stack.isEmpty()) continue;
                ItemStack one = stack.copy(); one.setCount(1);
                if (insertInto(be.buffer, one)) { stack.decrement(1); be.markDirty(); break; }
            }
        }
        if (target == null && source == null) be.setRunning(false);
    }
    private static Inventory invAt(World w, BlockPos p) {
        BlockEntity be = w.getBlockEntity(p);
        return be instanceof Inventory inv ? inv : null;
    }
    private static boolean insertInto(Inventory inv, ItemStack stack) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack slot = inv.getStack(i);
            if (slot.isEmpty()) { inv.setStack(i, stack.copy()); stack.setCount(0); return true; }
            if (slot.getItem() == stack.getItem() && slot.getCount() < slot.getMaxCount()) {
                int n = Math.min(slot.getMaxCount() - slot.getCount(), stack.getCount());
                slot.increment(n); stack.decrement(n); return true;
            }
        }
        return false;
    }
    private static boolean isFull(Inventory inv) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isEmpty() || s.getCount() < s.getMaxCount()) return false;
        }
        return true;
    }
    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("items", items); nbt.putInt("speed", speed);
        nbt.putBoolean("running", running); nbt.putInt("direction", direction);
        NbtCompound inv = new NbtCompound();
        for (int i = 0; i < buffer.size(); i++) {
            ItemStack s = buffer.getStack(i);
            if (!s.isEmpty()) inv.put("s" + i, s.writeNbt(new NbtCompound()));
        }
        nbt.put("buffer", inv);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        items = nbt.getInt("items"); speed = nbt.getInt("speed");
        running = nbt.getBoolean("running"); direction = nbt.getInt("direction");
        NbtCompound inv = nbt.getCompound("buffer");
        for (int i = 0; i < buffer.size(); i++) {
            if (inv.contains("s" + i, 10)) buffer.setStack(i, ItemStack.fromNbt(inv.getCompound("s" + i)));
        }
    }
}
