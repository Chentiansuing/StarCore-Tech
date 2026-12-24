package com.owner.techdemo.alpha2factory.entity;

import com.owner.techdemo.alpha2factory.Alpha2Factory;
import com.owner.techdemo.alpha2factory.Alpha2FactoryBlockEntities;
import com.owner.techdemo.alpha2factory.Alpha2FactoryItems;
import com.owner.techdemo.alpha2factory.FactoryStock;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 订单终端：按行情发布生产订单，交付时从工厂库存真实扣货并按市场价结算。
 *
 * <p>报酬完全来自商品出售所得（工厂公共账户），不会凭空造币；
 * 逾期订单作废并计入失败统计，市场 1% 交易税自动汇入国库。
 */
public final class OrderBlockEntity extends FactoryMachineBlockEntity {

    private String itemId = "";
    private int qty = 0;
    private long reward = 0;
    private long deadline = 0;
    private UUID owner = null;
    private long done = 0;
    private long failed = 0;

    public OrderBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2FactoryBlockEntities.ORDER, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, OrderBlockEntity be) {
        be.onTick(world, pos);
    }

    @Override public String factoryRole() { return "order"; }

    @Override
    protected void onCycle(World world, BlockPos pos) {
        if (!itemId.isEmpty() && world.getTime() > deadline) {
            itemId = "";
            qty = 0;
            reward = 0;
            owner = null;
            failed++;
            if (world instanceof ServerWorld sw) FactoryStock.get(sw).ordersFailed++;
            signal = 0;
            markDirty();
        } else {
            signal = itemId.isEmpty() ? 0 : Math.min(15, qty);
        }
    }

    /** 接单：优先从工厂已有库存/行情中挑目标商品，期限为 1 个 Minecraft 日。 */
    public String accept(PlayerEntity player, World world) {
        if (!(world instanceof ServerWorld sw)) return "§c只能在服务端接单";
        EconLedger ledger = EconLedger.get(sw);
        FactoryStock stock = FactoryStock.get(sw);
        List<EconLedger.MarketEntry> pool = new ArrayList<>(ledger.entries());
        if (pool.isEmpty()) return "§c行情表为空";

        EconLedger.MarketEntry best = null;
        double bestScore = -1.0;
        for (EconLedger.MarketEntry e : pool) {
            double score = e.price / Math.max(1.0, e.base) + (stock.count(e.id) > 0 ? 0.25 : 0.0);
            if (score > bestScore) { bestScore = score; best = e; }
        }
        if (best == null) return "§c无法生成订单";

        int roll = Math.abs((int) (world.getTime() + pos.asLong() + player.getUuid().hashCode()));
        qty = 4 + roll % 9;
        itemId = best.id;
        reward = Math.round(best.unitPrice() * qty * 1.20);
        deadline = world.getTime() + EconLedger.DAY_TICKS;
        owner = player.getUuid();
        signal = Math.min(15, qty);
        markDirty();
        return "§a已接单：交付 §f" + Alpha2Factory.display(itemId) + " ×" + qty
                + " §7· 预计报酬 §f" + reward + " §7· 1 个 Minecraft 日内完成";
    }

    /** 交付：从 FactoryStock 扣货 → 按市场价出售 → 收益转入接单人账户。 */
    public String deliver(PlayerEntity player, World world, ItemStack held) {
        if (!(world instanceof ServerWorld sw)) return "§c只能在服务端交付";
        if (itemId.isEmpty()) return "§7当前没有待交付订单；空手右键接单";
        EconLedger ledger = EconLedger.get(sw);
        FactoryStock stock = FactoryStock.get(sw);

        int got = stock.take(itemId, qty);
        if (got < qty) {
            if (got > 0) stock.add(itemId, got);
            return "§c库存不足：需要 §f" + Alpha2Factory.display(itemId) + " ×" + qty
                    + " §7，工厂库存仅有 §f" + stock.count(itemId);
        }

        long payout = ledger.sell(FactoryStock.FACTORY_UUID, itemId, qty);
        long bonus = 0;
        if (held.isOf(Alpha2FactoryItems.CONTRACT)) {
            held.decrement(1);
            bonus = Math.max(1, payout / 10);
        }
        long total = payout + bonus;
        long paid = Math.min(total, ledger.balance(FactoryStock.FACTORY_UUID));
        if (paid > 0) ledger.pay(FactoryStock.FACTORY_UUID, player.getUuid(), paid);
        stock.revenue += payout;
        stock.ordersDone++;
        done++;
        itemId = "";
        qty = 0;
        reward = 0;
        owner = null;
        deadline = 0;
        signal = 0;
        markDirty();
        return "§a订单交付完成！§f" + Alpha2Factory.display(itemId) + " ×" + qty
                + " §7→ 结算 §f" + paid + " §7币（含 1% 交易税入国库）";
    }

    public String status() {
        if (itemId.isEmpty()) {
            return "§b订单终端 §7· 空闲 §7· 已完成 §f" + done + " §7· 逾期 §f" + failed;
        }
        long left = Math.max(0, deadline - (pos == null || world == null ? 0 : world.getTime()));
        return "§b订单终端 §7· " + Alpha2Factory.display(itemId) + " ×" + qty
                + " §7· 预计 §f" + reward + " §7币 · 剩余 §f" + (left / 20) + "s §7· 完成 §f" + done;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        itemId = nbt.getString("itemId");
        qty = nbt.getInt("qty");
        reward = nbt.getLong("reward");
        deadline = nbt.getLong("deadline");
        owner = nbt.containsUuid("owner") ? nbt.getUuid("owner") : null;
        done = nbt.getLong("done");
        failed = nbt.getLong("failed");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("itemId", itemId);
        nbt.putInt("qty", qty);
        nbt.putLong("reward", reward);
        nbt.putLong("deadline", deadline);
        if (owner != null) nbt.putUuid("owner", owner);
        nbt.putLong("done", done);
        nbt.putLong("failed", failed);
    }
}
