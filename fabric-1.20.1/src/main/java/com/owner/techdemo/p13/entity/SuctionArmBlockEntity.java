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

/**
 * 1.3 Prototype 2: 吸附式机械臂 —— 真抓放。
 * 从面向的容器抓 1 个物品到内部 held，再放到背面的容器。真·物品搬运，
 * 抓取/释放计数基于真实成功的操作（不再是空转计数）。
 */
public class SuctionArmBlockEntity extends BlockEntity {
    private int grabs = 0;
    private int releases = 0;
    private boolean holding = false;
    private int power = 100;
    private ItemStack held = ItemStack.EMPTY;
    private int facing = 0;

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
        if (world.getTime() % 10 != 0) return;
        if (be.power <= 0) return;

        Direction f = be.facing();
        BlockPos front = pos.offset(f);
        BlockPos back = pos.offset(f.getOpposite());

        if (!be.holding) {
            // 抓取：从面前容器抽 1 个物品
            Inventory src = invAt(world, front);
            if (src != null) {
                for (int i = 0; i < src.size(); i++) {
                    ItemStack s = src.getStack(i);
                    if (s.isEmpty()) continue;
                    be.held = s.copy(); be.held.setCount(1);
                    s.decrement(1);
                    be.holding = true; be.grabs++;
                    be.power = Math.max(0, be.power - 1);
                    be.markDirty();
                    break;
                }
            }
        } else {
            // 放置：把 held 塞进背后容器
            Inventory dst = invAt(world, back);
            if (dst != null && insertInto(dst, be.held)) {
                be.held = ItemStack.EMPTY;
                be.holding = false; be.releases++;
                be.power = Math.max(0, be.power - 1);
                be.markDirty();
            }
        }
    }

    private static Inventory invAt(World world, BlockPos pos) {
        BlockEntity be = world.getBlockEntity(pos);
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
        nbt.putBoolean("holding", holding); nbt.putInt("power", power);
        nbt.putInt("facing", facing);
        if (!held.isEmpty()) nbt.put("held", held.writeNbt(new NbtCompound()));
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        grabs = nbt.getInt("grabs"); releases = nbt.getInt("releases");
        holding = nbt.getBoolean("holding"); power = nbt.getInt("power");
        facing = nbt.getInt("facing");
        held = nbt.contains("held", 10) ? ItemStack.fromNbt(nbt.getCompound("held")) : ItemStack.EMPTY;
    }
}
