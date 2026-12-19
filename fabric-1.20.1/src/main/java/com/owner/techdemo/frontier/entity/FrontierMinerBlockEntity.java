package com.owner.techdemo.frontier.entity;

import com.owner.techdemo.frontier.FrontierBlockEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1 — 深层采矿机（实用机器）。
 *
 * 向下钻探，煤炭驱动，钻头磨损停机，矿石入 27 格库存。
 * 与老版 beta1 自动采矿机的区别：燃料驱动 + 磨损系统 + 深度循环 + 大库存。
 */
public class FrontierMinerBlockEntity extends BlockEntity {

    public final SimpleInventory inventory = new SimpleInventory(27);
    private int fuel = 0;
    private int depth = 0;
    private int mined = 0;
    private int wear = 0;
    private boolean running = false;

    public FrontierMinerBlockEntity(BlockPos pos, BlockState state) {
        super(FrontierBlockEntities.MINER, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, FrontierMinerBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;

        // 燃料：煤/炭
        if (be.fuel <= 0) {
            for (int i = 0; i < be.inventory.size(); i++) {
                ItemStack s = be.inventory.getStack(i);
                if (s.getItem() == Items.COAL || s.getItem() == Items.CHARCOAL) {
                    s.decrement(1); be.fuel = 400; break;
                }
            }
        }
        if (be.fuel <= 0) { be.running = false; be.markDirty(); return; }

        be.fuel -= 1;
        be.wear = Math.min(100, be.wear + 1);
        if (be.wear >= 100) { be.running = false; be.markDirty(); return; }

        BlockPos target = pos.add(0, -1 - (be.depth % 16), 0);
        if (target.getY() <= world.getBottomY()) { be.running = false; be.markDirty(); return; }
        BlockState bs = world.getBlockState(target);
        Block b = bs.getBlock();
        if (b == Blocks.AIR || b == Blocks.BEDROCK || b == Blocks.WATER || b == Blocks.LAVA) {
            be.depth++; be.running = true; be.markDirty(); return;
        }

        ItemStack drop = new ItemStack(b.asItem());
        for (int i = 0; i < be.inventory.size(); i++) {
            ItemStack slot = be.inventory.getStack(i);
            if (slot.isEmpty()) { be.inventory.setStack(i, drop); break; }
            if (slot.getItem() == drop.getItem() && slot.getCount() < slot.getMaxCount()) { slot.increment(1); break; }
        }
        world.breakBlock(target, false);
        be.mined++; be.running = true; be.markDirty();
    }

    public int getFuel() { return fuel; }
    public int getDepth() { return depth; }
    public int getMined() { return mined; }
    public int getWear() { return wear; }
    public boolean isRunning() { return running; }
    public void repair() { wear = 0; markDirty(); }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Fuel", fuel); nbt.putInt("Depth", depth);
        nbt.putInt("Mined", mined); nbt.putInt("Wear", wear);
        nbt.putBoolean("Running", running);
        NbtCompound inv = new NbtCompound();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack s = inventory.getStack(i);
            if (!s.isEmpty()) inv.put("s" + i, s.writeNbt(new NbtCompound()));
        }
        nbt.put("Inv", inv);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        fuel = nbt.getInt("Fuel"); depth = nbt.getInt("Depth");
        mined = nbt.getInt("Mined"); wear = nbt.getInt("Wear");
        running = nbt.getBoolean("Running");
        NbtCompound inv = nbt.getCompound("Inv");
        for (int i = 0; i < inventory.size(); i++) {
            if (inv.contains("s" + i, 10)) inventory.setStack(i, ItemStack.fromNbt(inv.getCompound("s" + i)));
        }
    }
}
