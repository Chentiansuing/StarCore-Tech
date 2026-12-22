package com.owner.techdemo.econ177a;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 1.3 build 177a — 经济学：持久化账本（余额/债务/国库/动态市场），随世界存档。 */
public final class EconLedger extends PersistentState {
    public static final String KEY = "starcoretech_econ177a";
    public static final String CURRENCY = "starcoretech:corp_coin";
    public static final long LOAN_PRINCIPAL = 500;
    public static final double TAX_RATE = 0.01;
    public static final double DAILY_INTEREST = 0.05;
    public static final long DAY_TICKS = 24000L;

    private static final String[] IDS = {
            "minecraft:coal", "minecraft:copper_ingot", "minecraft:iron_ingot", "minecraft:redstone",
            "minecraft:gold_ingot", "minecraft:wheat", "minecraft:diamond",
            "starcoretech:p58z_coil", "starcoretech:m113a_motor"
    };
    private static final double[] BASE = {4, 6, 12, 8, 32, 5, 96, 40, 120};
    private static final int[] STOCK = {800, 768, 512, 640, 256, 512, 96, 128, 64};

    private final Map<UUID, Long> balances = new HashMap<>();
    private final Map<UUID, Long> debts = new HashMap<>();
    private final Map<UUID, String> selected = new HashMap<>();
    private final Map<String, MarketEntry> market = new LinkedHashMap<>();
    private long treasury = 0;
    private long taxCollected = 0;
    private long interestCollected = 0;
    private long lastDay = -1;

    public EconLedger() {
        for (int i = 0; i < IDS.length; i++) {
            MarketEntry e = new MarketEntry();
            e.id = IDS[i];
            e.base = BASE[i];
            e.price = BASE[i];
            e.stock = STOCK[i];
            market.put(e.id, e);
        }
    }

    public static EconLedger get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                nbt -> fromNbt(nbt), EconLedger::new, KEY);
    }

    public static EconLedger fromNbt(NbtCompound nbt) {
        EconLedger l = new EconLedger();
        l.treasury = nbt.getLong("treasury");
        l.taxCollected = nbt.getLong("tax");
        l.interestCollected = nbt.getLong("interest");
        l.lastDay = nbt.getLong("lastDay");
        NbtCompound bal = nbt.getCompound("balances");
        for (String k : bal.getKeys()) {
            try { l.balances.put(UUID.fromString(k), bal.getLong(k)); } catch (Exception ignored) {}
        }
        NbtCompound deb = nbt.getCompound("debts");
        for (String k : deb.getKeys()) {
            try { l.debts.put(UUID.fromString(k), deb.getLong(k)); } catch (Exception ignored) {}
        }
        NbtCompound sel = nbt.getCompound("selected");
        for (String k : sel.getKeys()) {
            try { l.selected.put(UUID.fromString(k), sel.getString(k)); } catch (Exception ignored) {}
        }
        NbtList goods = nbt.getList("market", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < goods.size(); i++) {
            NbtCompound c = goods.getCompound(i);
            MarketEntry e = l.market.get(c.getString("id"));
            if (e == null) continue;
            e.price = c.getDouble("price");
            e.stock = c.getInt("stock");
            e.demand = c.getInt("demand");
            e.volume = c.getLong("volume");
        }
        return l;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putLong("treasury", treasury);
        nbt.putLong("tax", taxCollected);
        nbt.putLong("interest", interestCollected);
        nbt.putLong("lastDay", lastDay);
        NbtCompound bal = new NbtCompound();
        balances.forEach((k, v) -> bal.putLong(k.toString(), v));
        nbt.put("balances", bal);
        NbtCompound deb = new NbtCompound();
        debts.forEach((k, v) -> deb.putLong(k.toString(), v));
        nbt.put("debts", deb);
        NbtCompound sel = new NbtCompound();
        selected.forEach((k, v) -> sel.putString(k.toString(), v));
        nbt.put("selected", sel);
        NbtList goods = new NbtList();
        for (MarketEntry e : market.values()) {
            NbtCompound c = new NbtCompound();
            c.putString("id", e.id);
            c.putDouble("price", e.price);
            c.putInt("stock", e.stock);
            c.putInt("demand", e.demand);
            c.putLong("volume", e.volume);
            goods.add(c);
        }
        nbt.put("market", goods);
        return nbt;
    }

    /** 一种商品的动态行情：价格随买卖冲击并每天向基准价回归。 */
    public static final class MarketEntry {
        public String id;
        public double base;
        public double price;
        public int stock;
        public int demand;
        public long volume;

        public Item item() {
            Identifier idp = Identifier.tryParse(id);
            if (idp == null) return null;
            return Registries.ITEM.getOrEmpty(idp).orElse(null);
        }

        public long unitPrice() { return Math.max(1L, Math.round(price)); }

        public double changePercent() { return (price / base - 1.0) * 100.0; }
    }

    public Collection<MarketEntry> entries() { return market.values(); }

    public MarketEntry entry(String id) { return market.get(id); }

    public MarketEntry selectedEntry(UUID uuid) {
        String id = selected.getOrDefault(uuid, IDS[2]);
        MarketEntry e = market.get(id);
        return e != null ? e : market.get(IDS[2]);
    }

    public void select(UUID uuid, String id) {
        if (market.containsKey(id)) {
            selected.put(uuid, id);
            markDirty();
        }
    }

    public long balance(UUID uuid) { return balances.getOrDefault(uuid, 0L); }

    public long debt(UUID uuid) { return debts.getOrDefault(uuid, 0L); }

    public long treasury() { return treasury; }

    public long taxCollected() { return taxCollected; }

    public long interestCollected() { return interestCollected; }

    public int creditScore(UUID uuid) {
        long b = balance(uuid);
        long d = debt(uuid);
        long score = 300 + b / 10 - d / 5;
        return (int) Math.max(300, Math.min(850, score));
    }

    public long loanLimit(UUID uuid) {
        return LOAN_PRINCIPAL * 4 + Math.max(0, creditScore(uuid) - 300) * 4;
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public long deposit(UUID uuid, long coins) {
        if (coins <= 0) return 0;
        balances.put(uuid, balance(uuid) + coins);
        markDirty();
        return coins;
    }

    public long withdraw(UUID uuid, long want) {
        long n = Math.min(want, balance(uuid));
        if (n <= 0) return 0;
        balances.put(uuid, balance(uuid) - n);
        markDirty();
        return n;
    }

    public boolean pay(UUID from, UUID to, long amount) {
        if (amount <= 0 || balance(from) < amount) return false;
        balances.put(from, balance(from) - amount);
        balances.put(to, balance(to) + amount);
        markDirty();
        return true;
    }

    public boolean buy(UUID uuid, String id, int qty) {
        MarketEntry e = market.get(id);
        if (e == null || qty <= 0 || e.stock < qty) return false;
        long cost = e.unitPrice() * qty;
        if (balance(uuid) < cost) return false;
        balances.put(uuid, balance(uuid) - cost);
        e.stock -= qty;
        e.demand += qty;
        e.volume += qty;
        e.price = clamp(e.price * (1.0 + 0.03 * qty / Math.max(1, e.stock)), e.base * 0.4, e.base * 2.5);
        tax(cost);
        markDirty();
        return true;
    }

    public long sell(UUID uuid, String id, int qty) {
        MarketEntry e = market.get(id);
        if (e == null || qty <= 0) return 0;
        long gross = e.unitPrice() * qty;
        long payout = Math.max(1, (long) (gross * 0.98));
        balances.put(uuid, balance(uuid) + payout);
        e.stock += qty;
        e.volume += qty;
        e.price = clamp(e.price * (1.0 - 0.03 * qty / Math.max(1, e.stock)), e.base * 0.4, e.base * 2.5);
        tax(gross);
        markDirty();
        return payout;
    }

    private void tax(long amount) {
        long t = Math.max(1, Math.round(amount * TAX_RATE));
        treasury += t;
        taxCollected += t;
    }

    public boolean borrow(UUID uuid) {
        if (debt(uuid) + LOAN_PRINCIPAL > loanLimit(uuid)) return false;
        debts.put(uuid, debt(uuid) + LOAN_PRINCIPAL);
        balances.put(uuid, balance(uuid) + LOAN_PRINCIPAL);
        markDirty();
        return true;
    }

    public long repay(UUID uuid, long want) {
        long n = Math.min(Math.min(want, debt(uuid)), balance(uuid));
        if (n <= 0) return 0;
        debts.put(uuid, debt(uuid) - n);
        balances.put(uuid, balance(uuid) - n);
        markDirty();
        return n;
    }

    public long dividend(UUID uuid, long max) {
        long n = Math.min(Math.max(0, max), treasury);
        if (n <= 0) return 0;
        treasury -= n;
        balances.put(uuid, balance(uuid) + n);
        markDirty();
        return n;
    }

    public long mint(UUID uuid, long amount, long reward) {
        if (amount <= 0) return 0;
        treasury += amount;
        if (reward > 0) balances.put(uuid, balance(uuid) + reward);
        markDirty();
        return amount;
    }

    public List<Map.Entry<UUID, Long>> ranking() {
        List<Map.Entry<UUID, Long>> list = new ArrayList<>(balances.entrySet());
        list.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        return list;
    }

    /** 每个 Minecraft 日（24000 tick）结算利息与价格均值回归，最多补 30 天。 */
    public void settle(long day) {
        if (lastDay < 0) {
            lastDay = day;
            return;
        }
        if (day <= lastDay) return;
        long days = Math.min(30, day - lastDay);
        lastDay = day;
        double factor = Math.pow(1.0 + DAILY_INTEREST, days);
        for (Map.Entry<UUID, Long> e : debts.entrySet()) {
            long next = Math.round(e.getValue() * factor);
            interestCollected += next - e.getValue();
            e.setValue(next);
        }
        for (MarketEntry e : market.values()) {
            for (long i = 0; i < days; i++) e.price = e.price * 0.9 + e.base * 0.1;
            e.demand /= 2;
        }
        markDirty();
    }
}
