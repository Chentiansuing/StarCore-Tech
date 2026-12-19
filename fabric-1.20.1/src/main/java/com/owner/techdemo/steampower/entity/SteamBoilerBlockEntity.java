package com.owner.techdemo.steampower.entity;

import com.owner.techdemo.steampower.ISteamHandler;
import com.owner.techdemo.steampower.SteamPowerBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 蒸汽锅炉：燃料（煤/炭/木）燃烧 → 产生蒸汽压力。
 * 槽 0 = 燃料，水自动补给（简化：不需水桶，纯燃料驱动）。
 * 蒸汽通过 ISteamHandler 输出给相邻管道/轮机。
 */
public class SteamBoilerBlockEntity extends BlockEntity implements ISteamHandler {

    public static final int CAPACITY = 4000;
    public final SimpleInventory fuelInv = new SimpleInventory(1);
    private int steam = 0;
    private int burnTime = 0;
    private int produced = 0;

    public SteamBoilerBlockEntity(BlockPos pos, BlockState state) {
        super(SteamPowerBlockEntities.BOILER, pos, state);
    }

    @Override public int getSteam() { return steam; }
    @Override public int getCapacity() { return CAPACITY; }
    public int getBurnTime() { return burnTime; }
    public int getProduced() { return produced; }
    public boolean isBurning() { return burnTime > 0; }

    @Override public int receiveSteam(int amount, boolean simulate) {
        int a = Math.min(Math.max(0, amount), CAPACITY - steam);
        if (!simulate) { steam += a; markDirty(); }
        return a;
    }

    @Override public int extractSteam(int amount, boolean simulate) {
        int a = Math.min(Math.max(0, amount), steam);
        if (!simulate) { steam -= a; markDirty(); }
        return a;
    }

    public static void tick(World world, BlockPos pos, BlockState state, SteamBoilerBlockEntity be) {
        if (world.isClient) return;
        // 燃料补给
        if (be.burnTime <= 0) {
            ItemStack f = be.fuelInv.getStack(0);
            if (!f.isEmpty() && isFuel(f)) {
                be.burnTime = burnTicks(f);
                f.decrement(1);
                be.markDirty();
            }
        }
        // 燃烧产蒸汽
        if (be.burnTime > 0) {
            be.burnTime--;
            if (steamRoom(be) > 0) {
                be.steam = Math.min(CAPACITY, be.steam + 20);
                be.produced += 20;
            }
            be.markDirty();
        }
        // 向相邻蒸汽接口均衡输出（优先给缺汽的）
        if (be.steam > 0) {
            for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
                BlockEntity other = world.getBlockEntity(pos.offset(d));
                if (other instanceof ISteamHandler h && other != be) {
                    int want = h.getCapacity() - h.getSteam();
                    if (want > 0 && be.steam > h.getSteam()) {
                        int send = Math.min(Math.min(100, want), (be.steam - h.getSteam()) / 2);
                        int sent = h.receiveSteam(send, false);
                        be.steam -= sent;
                        if (sent > 0) be.markDirty();
                    }
                }
            }
        }
    }

    private static int steamRoom(SteamBoilerBlockEntity be) { return CAPACITY - be.steam; }

    private static boolean isFuel(ItemStack s) {
        return s.getItem() == Items.COAL || s.getItem() == Items.CHARCOAL
                || s.getItem() == Items.OAK_LOG || s.getItem() == Items.BIRCH_LOG
                || s.getItem() == Items.SPRUCE_LOG || s.getItem() == Items.JUNGLE_LOG
                || s.getItem() == Items.ACACIA_LOG || s.getItem() == Items.DARK_OAK_LOG;
    }

    private static int burnTicks(ItemStack s) {
        if (s.getItem() == Items.COAL || s.getItem() == Items.CHARCOAL) return 1600;
        return 1200; // 原木
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("steam", steam);
        nbt.putInt("burn", burnTime);
        nbt.putInt("produced", produced);
        NbtCompound inv = new NbtCompound();
        ItemStack f = fuelInv.getStack(0);
        if (!f.isEmpty()) inv.put("fuel", f.writeNbt(new NbtCompound()));
        nbt.put("inv", inv);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        steam = nbt.getInt("steam");
        burnTime = nbt.getInt("burn");
        produced = nbt.getInt("produced");
        NbtCompound inv = nbt.getCompound("inv");
        if (inv.contains("fuel", 10)) fuelInv.setStack(0, ItemStack.fromNbt(inv.getCompound("fuel")));
    }
}
