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
 * 蒸汽冷凝器：吸收蒸汽 → 冷凝成水桶（回收），形成资源闭环。
 * 每 40 蒸汽 → 1 水桶。输出槽可取出水桶给锅炉/其他机器。
 */
public class SteamCondenserBlockEntity extends BlockEntity implements ISteamHandler {

    public static final int CAPACITY = 2000;
    public final SimpleInventory output = new SimpleInventory(2);
    private int steam = 0;
    private int condensed = 0;

    public SteamCondenserBlockEntity(BlockPos pos, BlockState state) {
        super(SteamPowerBlockEntities.CONDENSER, pos, state);
    }

    @Override public int getSteam() { return steam; }
    @Override public int getCapacity() { return CAPACITY; }
    public int getCondensed() { return condensed; }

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

    public static void tick(World world, BlockPos pos, BlockState state, SteamCondenserBlockEntity be) {
        if (world.isClient) return;
        if (be.steam >= 40) {
            // 找输出槽放水桶
            for (int i = 0; i < be.output.size(); i++) {
                ItemStack s = be.output.getStack(i);
                if (s.isEmpty()) {
                    be.output.setStack(i, new ItemStack(Items.WATER_BUCKET));
                    be.steam -= 40;
                    be.condensed++;
                    be.markDirty();
                    break;
                }
                if (s.getItem() == Items.WATER_BUCKET && s.getCount() < s.getMaxCount()) {
                    s.increment(1);
                    be.steam -= 40;
                    be.condensed++;
                    be.markDirty();
                    break;
                }
            }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("steam", steam);
        nbt.putInt("condensed", condensed);
        NbtCompound inv = new NbtCompound();
        for (int i = 0; i < output.size(); i++) {
            ItemStack s = output.getStack(i);
            if (!s.isEmpty()) inv.put("s" + i, s.writeNbt(new NbtCompound()));
        }
        nbt.put("out", inv);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        steam = Math.max(0, Math.min(CAPACITY, nbt.getInt("steam")));
        condensed = nbt.getInt("condensed");
        NbtCompound inv = nbt.getCompound("out");
        for (int i = 0; i < output.size(); i++) {
            if (inv.contains("s" + i, 10)) output.setStack(i, ItemStack.fromNbt(inv.getCompound("s" + i)));
        }
    }
}
