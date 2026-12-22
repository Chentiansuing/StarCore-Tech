package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** 拍卖行：最多 9 个挂单（含物品、要价、卖家），买家可买入最低价挂单，NBT 持久化。 */
public class AuctionBlockEntity extends BlockEntity {
    public static final int MAX_LOTS = 9;

    public static final class Lot {
        public ItemStack stack = ItemStack.EMPTY;
        public long price;
        public UUID owner;
        public String ownerName = "";
    }

    private final List<Lot> lots = new ArrayList<>();
    private long deals = 0;

    public AuctionBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.AUCTION, pos, state);
    }

    public List<Lot> getLots() { return lots; }
    public long getDeals() { return deals; }

    public boolean list(ItemStack stack, long price, PlayerEntity seller) {
        if (stack.isEmpty() || price <= 0 || lots.size() >= MAX_LOTS) return false;
        Lot lot = new Lot();
        lot.stack = stack.copy();
        lot.price = price;
        lot.owner = seller.getUuid();
        lot.ownerName = seller.getName().getString();
        lots.add(lot);
        markDirty();
        return true;
    }

    /** 买入当前最低价且买得起的挂单；成功返回该挂单（物品由调用方交给玩家）。 */
    public Lot buyCheapest(PlayerEntity buyer, EconLedger ledger) {
        Lot best = null;
        for (Lot lot : lots) {
            if (lot.price > ledger.balance(buyer.getUuid())) continue;
            if (best == null || lot.price < best.price) best = lot;
        }
        if (best == null) return null;
        if (!ledger.pay(buyer.getUuid(), best.owner, best.price)) return null;
        lots.remove(best);
        deals++;
        markDirty();
        return best;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        NbtList list = new NbtList();
        for (Lot lot : lots) {
            NbtCompound c = new NbtCompound();
            c.put("stack", lot.stack.writeNbt(new NbtCompound()));
            c.putLong("price", lot.price);
            c.putString("owner", lot.owner.toString());
            c.putString("ownerName", lot.ownerName);
            list.add(c);
        }
        nbt.put("lots", list);
        nbt.putLong("deals", deals);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        lots.clear();
        NbtList list = nbt.getList("lots", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound c = list.getCompound(i);
            Lot lot = new Lot();
            lot.stack = ItemStack.fromNbt(c.getCompound("stack"));
            lot.price = c.getLong("price");
            try { lot.owner = UUID.fromString(c.getString("owner")); } catch (Exception ignored) { continue; }
            lot.ownerName = c.getString("ownerName");
            if (!lot.stack.isEmpty()) lots.add(lot);
        }
        deals = nbt.getLong("deals");
    }
}
