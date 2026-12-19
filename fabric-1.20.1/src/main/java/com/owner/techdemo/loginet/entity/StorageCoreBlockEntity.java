package com.owner.techdemo.loginet.entity;

import com.owner.techdemo.loginet.LogiNetBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.2 Beta 1.1 build83a — 智能物流存储核心（统一物品账本）。
 *
 * 全网络共享一个物品账本：输入总线存入、输出总线/请求终端取出。
 * 账本容量由相邻存储单元数量决定（每单元 +4096 槽位价值）。
 * NBT 持久化，掉电不丢物品。
 */
public class StorageCoreBlockEntity extends BlockEntity {

    /** 账本条目：物品 + 数量（可超过 64，堆叠存储） */
    public static final class Entry {
        public ItemStack stack;
        public int count;
        Entry(ItemStack s, int c) { stack = s; count = c; }
    }

    public final List<Entry> ledger = new ArrayList<>();
    private int capacity = 64; // 基础容量（条目种类上限）
    private int cellCount = 0;
    private int totalStored = 0;
    private int inserted = 0, extracted = 0;

    public StorageCoreBlockEntity(BlockPos pos, BlockState state) {
        super(LogiNetBlockEntities.CORE, pos, state);
    }

    public int getCapacity() { return capacity; }
    public int getCellCount() { return cellCount; }
    public int getTotalStored() { return totalStored; }
    public int getInserted() { return inserted; }
    public int getExtracted() { return extracted; }
    public int getTypes() { return ledger.size(); }

    /** 存入物品，返回实际存入数量 */
    public int insert(ItemStack stack, int maxAmount) {
        if (stack.isEmpty()) return 0;
        int toInsert = Math.min(maxAmount, stack.getCount());
        // 找同类条目合并
        for (Entry e : ledger) {
            if (ItemStack.areItemsEqual(e.stack, stack)) {
                e.count += toInsert;
                inserted += toInsert; recalc(); markDirty();
                return toInsert;
            }
        }
        // 新条目（受种类容量限制）
        if (ledger.size() >= capacity) return 0;
        ItemStack copy = stack.copy(); copy.setCount(1);
        ledger.add(new Entry(copy, toInsert));
        inserted += toInsert; recalc(); markDirty();
        return toInsert;
    }

    /** 取出物品，返回取出的 ItemStack（数量受 64 限制） */
    public ItemStack extract(ItemStack target, int maxAmount) {
        if (target.isEmpty()) return ItemStack.EMPTY;
        for (Entry e : ledger) {
            if (ItemStack.areItemsEqual(e.stack, target)) {
                int take = Math.min(Math.min(maxAmount, 64), e.count);
                if (take <= 0) return ItemStack.EMPTY;
                ItemStack out = e.stack.copy(); out.setCount(take);
                e.count -= take;
                extracted += take;
                if (e.count <= 0) ledger.remove(e);
                recalc(); markDirty();
                return out;
            }
        }
        return ItemStack.EMPTY;
    }

    /** 取出账本第一种物品（请求终端快捷取物） */
    public ItemStack extractFirst(int maxAmount) {
        if (ledger.isEmpty()) return ItemStack.EMPTY;
        Entry e = ledger.get(0);
        return extract(e.stack, maxAmount);
    }

    /** 按物品名搜索取出（请求终端用） */
    public ItemStack extractByName(String name, int maxAmount) {
        for (Entry e : ledger) {
            String id = net.minecraft.registry.Registries.ITEM.getId(e.stack.getItem()).getPath();
            if (id.contains(name.toLowerCase())) return extract(e.stack, maxAmount);
        }
        return ItemStack.EMPTY;
    }

    private void recalc() {
        totalStored = 0;
        for (Entry e : ledger) totalStored += e.count;
    }

    public static void tick(World world, BlockPos pos, BlockState state, StorageCoreBlockEntity be) {
        if (world.isClient) return;
        // 统计相邻存储单元，扩容
        int cells = 0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof StorageCellBlockEntity) cells++;
        }
        int newCap = 64 + cells * 32;
        if (newCap != be.capacity) { be.capacity = newCap; be.cellCount = cells; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("capacity", capacity); nbt.putInt("cellCount", cellCount);
        nbt.putInt("inserted", inserted); nbt.putInt("extracted", extracted);
        NbtList list = new NbtList();
        for (Entry e : ledger) {
            NbtCompound c = new NbtCompound();
            e.stack.writeNbt(c);
            c.putInt("count", e.count);
            list.add(c);
        }
        nbt.put("ledger", list);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        capacity = nbt.getInt("capacity"); cellCount = nbt.getInt("cellCount");
        inserted = nbt.getInt("inserted"); extracted = nbt.getInt("extracted");
        ledger.clear();
        NbtList list = nbt.getList("ledger", 10);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound c = list.getCompound(i);
            ItemStack s = ItemStack.fromNbt(c);
            ledger.add(new Entry(s, c.getInt("count")));
        }
        recalc();
    }
}
