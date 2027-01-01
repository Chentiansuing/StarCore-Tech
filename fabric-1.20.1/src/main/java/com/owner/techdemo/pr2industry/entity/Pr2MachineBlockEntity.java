package com.owner.techdemo.pr2industry.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.econ177a.EconLedger;
import com.owner.techdemo.fluid220b.Fluid220bBlocks;
import com.owner.techdemo.fluid220b.FluidGrid;
import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.thermal301a.Thermal301aBlocks;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 Prerelease 2 — 重工业设备公共基类：库存、市电、流体/热网与经济出货。 */
public abstract class Pr2MachineBlockEntity extends BlockEntity implements Inventory, MainsDevice {

    protected final SimpleInventory inventory;
    public boolean enabled = true;
    public int progress = 0;
    public double processedCount = 0.0;
    public double lastPowerKw = 0.0;
    public double lastMetric = 0.0;   // 主要工程读数（t/h、MN、MPa 等，按工位解释）
    public double lastTempC = 25.0;
    public double lastCoins = 0.0;

    protected Pr2MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, net.minecraft.block.BlockState state, int slots) {
        super(type, pos, state);
        this.inventory = new SimpleInventory(slots);
    }

    protected abstract double ratedKw();

    /** 右键显示的实时工程状态行。 */
    public abstract String statusLine();

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return enabled ? ratedKw() * 1000.0 / MainsGrid.NOMINAL_V : 0.0;
    }

    public boolean gridReady() {
        if (!enabled || world == null || pos == null || world.isClient) return false;
        MainsGrid.Grid grid = MainsGrid.at(world, pos);
        if (grid == null || !grid.energized()) return false;
        double availableKw = grid.powerW * grid.supplyA / Math.max(0.001, grid.demandA) / 1000.0;
        return grid.busVoltage >= MainsGrid.NOMINAL_V * 0.75 && availableKw >= ratedKw() * 0.85;
    }

    public void toggle() {
        enabled = !enabled;
        markDirty();
    }

    public static int consumeFluid(ServerWorld sw, BlockPos pos, String fluidId, int mb) {
        int need = mb;
        for (Direction d : Direction.values()) {
            BlockPos np = pos.offset(d);
            if (Fluid220bBlocks.isFluid(sw.getBlockState(np).getBlock())) {
                int got = FluidGrid.at(sw, np).consume(sw, fluidId, need);
                need -= got;
                if (need <= 0) break;
            }
        }
        return mb - need;
    }

    public static double dumpHeat(ServerWorld sw, BlockPos pos, double kj) {
        double left = kj;
        for (Direction d : Direction.values()) {
            BlockPos np = pos.offset(d);
            if (Thermal301aBlocks.isThermal(sw.getBlockState(np).getBlock())) {
                double put = ThermalGrid.at(sw, np).inject(sw, left);
                left -= put;
                if (left <= 1e-6) break;
            }
        }
        return kj - left;
    }

    public static double drawHeat(ServerWorld sw, BlockPos pos, double kj) {
        double left = kj;
        for (Direction d : Direction.values()) {
            BlockPos np = pos.offset(d);
            if (Thermal301aBlocks.isThermal(sw.getBlockState(np).getBlock())) {
                double got = ThermalGrid.at(sw, np).extract(sw, left);
                left -= got;
                if (left <= 1e-6) break;
            }
        }
        return kj - left;
    }

    public static long payout(ServerWorld sw, java.util.UUID uuid, long coins) {
        if (coins <= 0) return 0;
        EconLedger.get(sw).deposit(uuid, coins);
        return coins;
    }

    protected boolean pushOutput(ItemStack out) {
        if (world == null || out.isEmpty()) return false;
        ItemStack toPush = out.copy();
        for (Direction d : Direction.values()) {
            if (world.getBlockEntity(pos.offset(d)) instanceof Inventory inv && inv != inventory) {
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack cur = inv.getStack(i);
                    if (cur.isEmpty() || (cur.isOf(toPush.getItem()) && cur.getCount() + toPush.getCount() <= cur.getMaxCount())) {
                        inv.setStack(i, cur.isEmpty() ? toPush.copy() : cur.copyWithCount(cur.getCount() + toPush.getCount()));
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int signal() {
        double r = ratedKw();
        return (int) Units.clamp(r <= 0 ? 0 : Math.round(lastPowerKw / r * 15), 0, 15);
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putInt("progress", progress);
        nbt.putDouble("processed", processedCount);
        nbt.putDouble("lastPowerKw", lastPowerKw);
        nbt.putDouble("lastMetric", lastMetric);
        nbt.putDouble("lastTempC", lastTempC);
        nbt.putDouble("lastCoins", lastCoins);
        net.minecraft.nbt.NbtList list = new net.minecraft.nbt.NbtList();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (!stack.isEmpty()) {
                NbtCompound c = new NbtCompound();
                c.putInt("Slot", i);
                stack.writeNbt(c);
                list.add(c);
            }
        }
        nbt.put("inventory", list);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = nbt.getBoolean("enabled");
        progress = nbt.getInt("progress");
        processedCount = nbt.getDouble("processed");
        lastPowerKw = nbt.getDouble("lastPowerKw");
        lastMetric = nbt.getDouble("lastMetric");
        lastTempC = nbt.getDouble("lastTempC");
        lastCoins = nbt.getDouble("lastCoins");
        if (nbt.contains("inventory")) {
            inventory.clear();
            net.minecraft.nbt.NbtList list = nbt.getList("inventory", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < list.size(); i++) {
                NbtCompound c = list.getCompound(i);
                int slot = c.getInt("Slot");
                if (slot >= 0 && slot < inventory.size()) inventory.setStack(slot, ItemStack.fromNbt(c));
            }
        }
    }

    // ---- Inventory ----
    @Override public int size() { return inventory.size(); }
    @Override public boolean isEmpty() { return inventory.isEmpty(); }
    @Override public ItemStack getStack(int slot) { return inventory.getStack(slot); }
    @Override public ItemStack removeStack(int slot, int amount) { return inventory.removeStack(slot, amount); }
    @Override public ItemStack removeStack(int slot) { return inventory.removeStack(slot); }
    @Override public void setStack(int slot, ItemStack stack) { inventory.setStack(slot, stack); markDirty(); }
    @Override public boolean canPlayerUse(net.minecraft.entity.player.PlayerEntity player) { return true; }
    @Override public void clear() { inventory.clear(); }
}
