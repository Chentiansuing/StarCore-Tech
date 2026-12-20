package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 吸附式机械臂 —— 真抓放容器物品 */
public class SuctionArmBlockEntity extends BlockEntity {
    private int grabs = 0, releases = 0, power = 100, facing = 0;
    private boolean holding = false;
    private ItemStack held = ItemStack.EMPTY;

    public SuctionArmBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.SUCTION_ARM, pos, state); }
    public int getGrabs() { return grabs; }
    public void setGrabs(int v) { this.grabs = v; markDirty(); }
    public int getReleases() { return releases; }
    public void setReleases(int v) { this.releases = v; markDirty(); }
    public boolean isHolding() { return holding; }
    public void setHolding(boolean v) { this.holding = v; markDirty(); }
    public int getPower() { return power; }
    public void setPower(int v) { this.power = v; markDirty(); }
    public ItemStack getHeld() { return held; }
    public Direction facing() { return Direction.values()[Math.floorMod(facing, 6)]; }

    public static void tick(World world, BlockPos pos, BlockState state, SuctionArmBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0 || be.power <= 0) return;
        Direction f = be.facing();
        if (!be.holding) {
            Inventory src = invAt(world, pos.offset(f));
            if (src != null) {
                for (int i = 0; i < src.size(); i++) {
                    ItemStack s = src.getStack(i);
                    if (s.isEmpty()) continue;
                    be.held = s.copy(); be.held.setCount(1); s.decrement(1);
                    be.holding = true; be.grabs++; be.power = Math.max(0, be.power - 1);
                    be.markDirty(); break;
                }
            }
        } else {
            Inventory dst = invAt(world, pos.offset(f.getOpposite()));
            if (dst != null && insertInto(dst, be.held)) {
                be.held = ItemStack.EMPTY; be.holding = false; be.releases++;
                be.power = Math.max(0, be.power - 1); be.markDirty();
            }
        }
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
    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("grabs", grabs); nbt.putInt("releases", releases);
        nbt.putBoolean("holding", holding); nbt.putInt("power", power); nbt.putInt("facing", facing);
        if (!held.isEmpty()) nbt.put("held", held.writeNbt(new NbtCompound()));
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        grabs = nbt.getInt("grabs"); releases = nbt.getInt("releases");
        holding = nbt.getBoolean("holding"); power = nbt.getInt("power"); facing = nbt.getInt("facing");
        held = nbt.contains("held", 10) ? ItemStack.fromNbt(nbt.getCompound("held")) : ItemStack.EMPTY;
    }
}
