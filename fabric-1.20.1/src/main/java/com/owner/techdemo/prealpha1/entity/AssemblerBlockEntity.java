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

/** 1.3 build43a: 组装机器 —— 真消耗相邻容器中的材料物品完成组装 */
public class AssemblerBlockEntity extends BlockEntity {
    private int parts = 0;
    private int progress = 0;
    private int assembled = 0;
    private boolean ready = false;
    private final net.minecraft.inventory.SimpleInventory buffer = new net.minecraft.inventory.SimpleInventory(9);

    public AssemblerBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.ASSEMBLER, pos, state); }
    public int getParts() { return parts; }
    public void setParts(int v) { this.parts = v; markDirty(); }
    public int getProgress() { return progress; }
    public void setProgress(int v) { this.progress = v; markDirty(); }
    public int getAssembled() { return assembled; }
    public void setAssembled(int v) { this.assembled = v; markDirty(); }
    public boolean getReady() { return ready; }
    public boolean isReady() { return ready; }
    public void setReady(boolean v) { this.ready = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, AssemblerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        // 真清点 buffer 里的材料数量（从相邻容器抽入）
        int count = 0;
        for (int i = 0; i < be.buffer.size(); i++) { ItemStack s = be.buffer.getStack(i); if (!s.isEmpty()) count += s.getCount(); }
        for (Direction d : Direction.values()) {
            BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (e instanceof Inventory inv) {
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack s = inv.getStack(i);
                    if (!s.isEmpty()) { ItemStack one = s.copy(); one.setCount(1);
                        if (insert(be.buffer, one)) { s.decrement(1); count++; break; } }
                }
            }
        }
        be.parts = count;
        be.ready = count >= 3;
        if (be.ready) {
            be.progress += 10;
            if (be.progress >= 100) {
                be.progress = 0;
                be.assembled++;
                // 消耗 3 个材料
                int toConsume = 3;
                for (int i = 0; i < be.buffer.size() && toConsume > 0; i++) {
                    ItemStack s = be.buffer.getStack(i);
                    if (!s.isEmpty()) { int n = Math.min(s.getCount(), toConsume); s.decrement(n); toConsume -= n; }
                }
                // 产出到相邻容器
                for (Direction d : Direction.values()) {
                    BlockEntity e = world.getBlockEntity(pos.offset(d));
                    if (e instanceof Inventory inv) { ItemStack out = new ItemStack(net.minecraft.item.Items.IRON_INGOT, 1); insert(inv, out); break; }
                }
            }
        }
        be.markDirty();
    }

    private static boolean insert(Inventory inv, ItemStack stack) {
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

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("parts", parts); nbt.putInt("progress", progress);
        nbt.putInt("assembled", assembled); nbt.putBoolean("ready", ready);
        NbtCompound inv = new NbtCompound();
        for (int i = 0; i < buffer.size(); i++) { ItemStack s = buffer.getStack(i);
            if (!s.isEmpty()) inv.put("s" + i, s.writeNbt(new NbtCompound())); }
        nbt.put("buffer", inv);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        parts = nbt.getInt("parts"); progress = nbt.getInt("progress");
        assembled = nbt.getInt("assembled"); ready = nbt.getBoolean("ready");
        NbtCompound inv = nbt.getCompound("buffer");
        for (int i = 0; i < buffer.size(); i++) if (inv.contains("s" + i, 10))
            buffer.setStack(i, ItemStack.fromNbt(inv.getCompound("s" + i)));
    }
}
