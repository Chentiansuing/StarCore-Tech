package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 build43a: 组装机床 —— 真从相邻容器抽材料、加工、产出到容器 */
public class AssemblyMachineToolBlockEntity extends BlockEntity {
    private int progress = 0;
    private int crafted = 0;
    private int speed = 10;
    private boolean running = false;
    private final net.minecraft.inventory.SimpleInventory buffer = new net.minecraft.inventory.SimpleInventory(9);

    public AssemblyMachineToolBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.ASSEMBLY_MACHINE_TOOL, pos, state); }
    public int getProgress() { return progress; }
    public void setProgress(int v) { this.progress = v; markDirty(); }
    public int getCrafted() { return crafted; }
    public void setCrafted(int v) { this.crafted = v; markDirty(); }
    public int getSpeed() { return speed; }
    public void setSpeed(int v) { this.speed = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, AssemblyMachineToolBlockEntity be) {
        if (world.isClient) return;
        int interval = Math.max(1, 20 - be.speed);
        if (world.getTime() % interval != 0) return;
        // 从相邻容器抽 1 个物品进 buffer
        boolean hasInput = false;
        for (Direction d : Direction.values()) {
            BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (e instanceof Inventory inv) {
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack s = inv.getStack(i);
                    if (!s.isEmpty()) { ItemStack one = s.copy(); one.setCount(1);
                        if (insert(be.buffer, one)) { s.decrement(1); hasInput = true; break; } }
                }
            }
            if (hasInput) break;
        }
        // 加工进度
        if (hasInput || !be.buffer.isEmpty()) {
            be.running = true;
            be.progress += 10;
            if (be.progress >= 100) {
                be.progress = 0;
                be.crafted++;
                // 产出：把 buffer 第一个物品翻倍后塞回相邻容器（模拟加工增值）
                for (int i = 0; i < be.buffer.size(); i++) {
                    ItemStack s = be.buffer.getStack(i);
                    if (!s.isEmpty()) { ItemStack out = s.copy(); out.setCount(Math.min(out.getMaxCount(), s.getCount() + 1));
                        for (Direction d : Direction.values()) {
                            BlockEntity e = world.getBlockEntity(pos.offset(d));
                            if (e instanceof Inventory inv && insert(inv, out)) { be.buffer.setStack(i, ItemStack.EMPTY); break; }
                        }
                        break; }
                }
            }
            be.markDirty();
        } else { be.running = false; be.markDirty(); }
    }

    private static boolean insert(Inventory inv, ItemStack stack) {
        for (int i = 0; i < inv.size(); i++) {
            ItemSlot:
            {
                ItemStack slot = inv.getStack(i);
                if (slot.isEmpty()) { inv.setStack(i, stack.copy()); stack.setCount(0); return true; }
                if (slot.getItem() == stack.getItem() && slot.getCount() < slot.getMaxCount()) {
                    int n = Math.min(slot.getMaxCount() - slot.getCount(), stack.getCount());
                    slot.increment(n); stack.decrement(n); return true;
                }
            }
        }
        return false;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("progress", progress); nbt.putInt("crafted", crafted);
        nbt.putInt("speed", speed); nbt.putBoolean("running", running);
        NbtCompound inv = new NbtCompound();
        for (int i = 0; i < buffer.size(); i++) { ItemStack s = buffer.getStack(i);
            if (!s.isEmpty()) inv.put("s" + i, s.writeNbt(new NbtCompound())); }
        nbt.put("buffer", inv);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        progress = nbt.getInt("progress"); crafted = nbt.getInt("crafted");
        speed = nbt.getInt("speed"); running = nbt.getBoolean("running");
        NbtCompound inv = nbt.getCompound("buffer");
        for (int i = 0; i < buffer.size(); i++) if (inv.contains("s" + i, 10))
            buffer.setStack(i, ItemStack.fromNbt(inv.getCompound("s" + i)));
    }
}
