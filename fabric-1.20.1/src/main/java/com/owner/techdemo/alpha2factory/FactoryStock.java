package com.owner.techdemo.alpha2factory;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 1.3 Alpha 2 — 世界级工厂库存账本：只记录从真实容器/产线吸收的物品，随世界存档。 */
public final class FactoryStock extends PersistentState {

    public static final String KEY = Alpha2Factory.STOCK_KEY;
    /** 工厂公共账户：出售产成品的收入先进入此账户，再用于订单结算与分红。 */
    public static final UUID FACTORY_UUID = UUID.nameUUIDFromBytes("starcoretech-alpha2-factory".getBytes(StandardCharsets.UTF_8));

    private final Map<String, Integer> items = new HashMap<>();
    public long inbound;
    public long shipped;
    public long revenue;
    public long ordersDone;
    public long ordersFailed;

    public static FactoryStock get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                FactoryStock::fromNbt, FactoryStock::new, KEY);
    }

    public static FactoryStock fromNbt(NbtCompound nbt) {
        FactoryStock s = new FactoryStock();
        s.inbound = nbt.getLong("inbound");
        s.shipped = nbt.getLong("shipped");
        s.revenue = nbt.getLong("revenue");
        s.ordersDone = nbt.getLong("ordersDone");
        s.ordersFailed = nbt.getLong("ordersFailed");
        NbtCompound inv = nbt.getCompound("items");
        for (String k : inv.getKeys()) s.items.put(k, inv.getInt(k));
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putLong("inbound", inbound);
        nbt.putLong("shipped", shipped);
        nbt.putLong("revenue", revenue);
        nbt.putLong("ordersDone", ordersDone);
        nbt.putLong("ordersFailed", ordersFailed);
        NbtCompound inv = new NbtCompound();
        items.forEach((k, v) -> { if (v > 0) inv.putInt(k, v); });
        nbt.put("items", inv);
        return nbt;
    }

    public int count(String id) { return items.getOrDefault(id, 0); }

    public int add(String id, int n) {
        if (id == null || id.isEmpty() || n <= 0) return 0;
        int next = count(id) + n;
        items.put(id, next);
        inbound += n;
        markDirty();
        return n;
    }

    /** 按订单/出货真实扣除库存，返回实际扣除量。 */
    public int take(String id, int n) {
        if (id == null || n <= 0) return 0;
        int have = count(id);
        int got = Math.min(have, n);
        if (got <= 0) return 0;
        if (got == have) items.remove(id);
        else items.put(id, have - got);
        shipped += got;
        markDirty();
        return got;
    }

    public Map<String, Integer> view() { return Collections.unmodifiableMap(items); }

    public boolean isEmpty() {
        for (int v : items.values()) if (v > 0) return false;
        return true;
    }

    private FactoryStock() {}
}
