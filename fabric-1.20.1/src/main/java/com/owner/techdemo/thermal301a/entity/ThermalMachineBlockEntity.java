package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.thermal301a.Thermal301a;
import com.owner.techdemo.thermal301a.ThermalGrid;
import com.owner.techdemo.thermal301a.ThermalNode;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 build 301a — 热工设备基类：统一热容模型、市电接入、库存与 NBT。
 *
 * <p>热源只给出 {@link #sourceTemp} 并通过 {@link ThermalGrid.Grid#inject} 向热网放热；
 * 蓄热器/工艺设备以 {@link #temp} + {@link #heatCap} 存储真实热量（kJ = cap × ΔT），
 * 加工必须真实消耗 kJ，保证能量守恒。
 */
public abstract class ThermalMachineBlockEntity extends BlockEntity implements ThermalNode, MainsDevice {
    protected boolean enabled = true;
    protected boolean active = false;
    protected double temp = Thermal301a.AMBIENT;
    protected double heatCap = 0.0;
    protected double sourceTemp = Thermal301a.AMBIENT;
    protected double lastGridTemp = Thermal301a.AMBIENT;
    protected long worked = 0;
    protected final SimpleInventory inventory;

    protected ThermalMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        this.inventory = new SimpleInventory(slots);
    }

    public boolean isEnabled() { return enabled; }
    public boolean isActive() { return active; }
    public double getTemp() { return temp; }
    public double getLastGridTemp() { return lastGridTemp; }
    public double getSourceTemp() { return sourceTemp; }
    public long getWorked() { return worked; }
    public SimpleInventory getInventory() { return inventory; }

    public void toggle() { enabled = !enabled; markDirty(); }

    public abstract double ratedAmps();
    public abstract double minVoltage();

    /** 工艺所需的最低热网传导温度（°C）；0 表示无温度门槛。 */
    public double minTemp() { return 0.0; }

    /** 每轮工艺消耗的网格热量（kJ）；0 表示不耗热。 */
    public double heatPerCycle() { return 0.0; }

    /** 工艺周期（tick）。 */
    public int cycleTicks() { return 100; }

    /** 热源每 20 tick 向热网注入的热量（kJ）；非热源为 0。 */
    public double heatOutputKj() { return 0.0; }

    /** 输出槽索引；-1 表示无输出槽。 */
    public int outputSlot() { return 1; }

    public boolean conductsSide(Direction toward) { return true; }

    @Override public boolean thermalConducts(World world, BlockPos pos, Direction toward) { return conductsSide(toward); }
    @Override public double sideTemperature(World world, BlockPos pos, Direction toward) {
        return conductsSide(toward) ? sourceTemp : Thermal301a.AMBIENT;
    }
    @Override public double thermalTemp() { return temp; }
    @Override public double thermalCapacity() { return heatCap; }

    @Override public double extractHeat(World world, BlockPos pos, double kj) {
        if (heatCap <= 0.0 || kj <= 0.0) return 0.0;
        double avail = Math.max(0.0, temp - Thermal301a.AMBIENT) * heatCap;
        double got = Math.min(avail, kj);
        if (got > 1e-9) { temp -= got / heatCap; markDirty(); }
        return got;
    }

    @Override public double injectHeat(World world, BlockPos pos, double kj) {
        if (heatCap <= 0.0 || kj <= 0.0) return 0.0;
        double room = Math.max(0.0, Thermal301a.MAX_TEMP - temp) * heatCap;
        double put = Math.min(room, kj);
        if (put > 1e-9) { temp += put / heatCap; markDirty(); }
        return put;
    }

    @Override public double mainsDemand(World world, BlockPos pos) { return enabled ? ratedAmps() : 0.0; }

    /** 通过市电求解器判定是否得电运行。 */
    protected boolean refreshPower(World world, BlockPos pos) {
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double v = g.voltageAt(pos);
        boolean on = enabled && (ratedAmps() <= 0.0 || (v >= minVoltage() && g.current > 0.001));
        active = on;
        return on;
    }

    /** 检查热网传导温度是否达到工艺门槛，并刷新表观读数。 */
    protected boolean heatReady(World world, BlockPos pos) {
        ThermalGrid.Grid g = ThermalGrid.at(world, pos);
        lastGridTemp = g.temperatureAt(pos);
        return lastGridTemp + 1e-3 >= minTemp();
    }

    /** 扣除本轮工艺所需热量；返回是否足额获得。 */
    protected boolean consumeCycleHeat(World world, BlockPos pos) {
        double need = heatPerCycle();
        if (need <= 0.0) return true;
        return ThermalGrid.at(world, pos).extract(world, need) >= need - 1e-4;
    }

    protected void countWork() { worked++; markDirty(); }

    /** 若有输出槽，把产物推送到相邻容器（漏斗/箱子）。 */
    protected void pushOutput(World world, BlockPos pos) {
        int slot = outputSlot();
        if (slot < 0 || slot >= inventory.size()) return;
        ItemStack out = inventory.getStack(slot);
        if (out.isEmpty()) return;
        for (Direction d : Direction.values()) {
            BlockEntity be = world.getBlockEntity(pos.offset(d));
            if (!(be instanceof Inventory inv) || inv == inventory) continue;
            ItemStack remain = insertInto(inv, out);
            if (remain.getCount() < out.getCount()) {
                out.setCount(remain.getCount());
                inventory.markDirty();
                markDirty();
                if (out.isEmpty()) return;
            }
        }
    }

    /** 向任意容器插入物品，返回未能放入的剩余部分（1.20.1 Inventory 无 addStack）。 */
    private static ItemStack insertInto(Inventory inv, ItemStack stack) {
        ItemStack remain = stack.copy();
        for (int i = 0; i < inv.size() && !remain.isEmpty(); i++) {
            ItemStack cur = inv.getStack(i);
            if (cur.isEmpty()) {
                inv.setStack(i, remain.copy());
                remain.setCount(0);
                break;
            }
            if (cur.isOf(remain.getItem()) && cur.getCount() < cur.getMaxCount()) {
                int move = Math.min(remain.getCount(), cur.getMaxCount() - cur.getCount());
                cur.increment(move);
                remain.decrement(move);
            }
        }
        inv.markDirty();
        return remain;
    }

    /** 从相邻容器消耗 1 个指定物品（用于不需内部库存的辅助设备）。 */
    protected static boolean consumeAdjacentItem(World world, BlockPos pos, Item item) {
        for (Direction d : Direction.values()) {
            if (!(world.getBlockEntity(pos.offset(d)) instanceof Inventory inv)) continue;
            for (int i = 0; i < inv.size(); i++) {
                ItemStack s = inv.getStack(i);
                if (s.isOf(item) && !s.isEmpty()) {
                    s.decrement(1);
                    inv.markDirty();
                    return true;
                }
            }
        }
        return false;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putBoolean("active", active);
        nbt.putDouble("temp", temp);
        nbt.putDouble("heatCap", heatCap);
        nbt.putDouble("sourceTemp", sourceTemp);
        nbt.putLong("worked", worked);
        nbt.put("Inventory", inventory.toNbtList());
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = !nbt.contains("enabled") || nbt.getBoolean("enabled");
        active = nbt.getBoolean("active");
        temp = nbt.getDouble("temp");
        heatCap = nbt.getDouble("heatCap");
        sourceTemp = nbt.getDouble("sourceTemp");
        worked = nbt.getLong("worked");
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
    }
}
