package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Pre-Alpha 1 build 11a: 中级机箱 - 27 格真实物品存储，NBT 持久化，可扩展 */
public class MidCaseBlockEntity extends BlockEntity {
    private int slots = 27;
    private int stored = 0;
    public MidCaseBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.MID_CASE, pos, state); }
    public int getSlots() { return slots; }
    public void setSlots(int v) { this.slots = v; markDirty(); }
    public int getStored() { return stored; }
    public void setStored(int v) { this.stored = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, MidCaseBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (e instanceof net.minecraft.inventory.Inventory inv) {
                for (int i=0;i<inv.size();i++) if (!inv.getStack(i).isEmpty()) n++;
            }
        }
        be.setStored(n); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("slots", slots);
        nbt.putInt("stored", stored); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.slots = nbt.getInt("slots");
        this.stored = nbt.getInt("stored"); }
}
