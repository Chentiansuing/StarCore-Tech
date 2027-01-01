package com.owner.techdemo.b4transmission.entity;

import com.owner.techdemo.a3industry.A3Industry;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.b4transmission.PowerUnits;
import com.owner.techdemo.fluid220b.Fluid220bBlocks;
import com.owner.techdemo.fluid220b.FluidGrid;
import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.thermal301a.Thermal301aBlocks;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 Beta 4 — 传动设备公共基类：库存委托、市电接入、流体/热网协同。 */
public abstract class B4MachineBlockEntity extends BlockEntity implements Inventory, MainsDevice {

    protected final SimpleInventory inventory;
    public boolean enabled = true;
    public boolean tripped = false;
    public int progress = 0;
    public double lastPowerKw = 0.0;
    public double lastTorqueNm = 0.0;
    public double lastRpm = 0.0;
    public double processedCount = 0.0;

    protected B4MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, net.minecraft.block.BlockState state, int slots) {
        super(type, pos, state);
        this.inventory = new SimpleInventory(slots);
    }

    protected abstract double ratedKw();

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return enabled && !tripped ? ratedKw() * 1000.0 / MainsGrid.NOMINAL_V : 0.0;
    }

    public boolean gridReady() {
        if (!enabled || tripped || world == null || pos == null || world.isClient) return false;
        MainsGrid.Grid grid = MainsGrid.at(world, pos);
        if (grid == null || !grid.energized()) return false;
        double availableKw = grid.powerW * grid.supplyA / Math.max(0.001, grid.demandA) / 1000.0;
        return grid.busVoltage >= MainsGrid.NOMINAL_V * 0.75
                && availableKw >= ratedKw() * 0.85;
    }

    public void toggle() {
        enabled = !enabled;
        if (enabled) tripped = false;
        markDirty();
    }

    public boolean isEnabled() { return enabled; }

    public String statusLine() {
        return "§b[Beta 4 传动] §7状态 §f" + (enabled ? (tripped ? "过载跳闸" : "运行") : "关闭")
                + " §7| 轴功率 §f" + PowerUnits.kilowatt(lastPowerKw)
                + " §7| 扭矩 §f" + PowerUnits.torque(lastTorqueNm)
                + " §7| 转速 §f" + PowerUnits.speedRot(lastRpm);
    }

    public int signal() {
        double r = ratedKw();
        return (int) Units.clamp(r <= 0 ? 0 : Math.round(lastPowerKw / r * 15), 0, 15);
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

    protected boolean pushOutput(ItemStack out) {
        if (world == null || out.isEmpty()) return false;
        ItemStack toPush = out.copy();
        for (Direction d : Direction.values()) {
            if (world.getBlockEntity(pos.offset(d)) instanceof Inventory inv && inv != inventory) {
                int left = A3Industry.copyInsert(inv, toPush);
                if (left < toPush.getCount()) {
                    toPush.setCount(left);
                    if (left == 0) return true;
                }
            }
        }
        return false;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = !nbt.contains("enabled") || nbt.getBoolean("enabled");
        tripped = nbt.getBoolean("tripped");
        progress = nbt.getInt("progress");
        lastPowerKw = nbt.getDouble("lastPowerKw");
        lastTorqueNm = nbt.getDouble("lastTorqueNm");
        lastRpm = nbt.getDouble("lastRpm");
        processedCount = nbt.getDouble("processedCount");
        inventory.readNbtList(nbt.getList("Items", net.minecraft.nbt.NbtElement.COMPOUND_TYPE));
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putBoolean("tripped", tripped);
        nbt.putInt("progress", progress);
        nbt.putDouble("lastPowerKw", lastPowerKw);
        nbt.putDouble("lastTorqueNm", lastTorqueNm);
        nbt.putDouble("lastRpm", lastRpm);
        nbt.putDouble("processedCount", processedCount);
        nbt.put("Items", inventory.toNbtList());
    }

    @Override public int size() { return inventory.size(); }
    @Override public boolean isEmpty() { return inventory.isEmpty(); }
    @Override public ItemStack getStack(int slot) { return inventory.getStack(slot); }
    @Override public ItemStack removeStack(int slot, int amount) { return inventory.removeStack(slot, amount); }
    @Override public ItemStack removeStack(int slot) { return inventory.removeStack(slot); }
    @Override public void setStack(int slot, ItemStack stack) { inventory.setStack(slot, stack); }
    @Override public boolean canPlayerUse(PlayerEntity player) { return Inventory.canPlayerUse(this, player); }
    @Override public void clear() { inventory.clear(); }
}
