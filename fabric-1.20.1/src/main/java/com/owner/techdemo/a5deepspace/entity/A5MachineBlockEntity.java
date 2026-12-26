package com.owner.techdemo.a5deepspace.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Alpha 5 — 深空设备公共基类：库存委托 + 市电接入 + 启停/进度持久化。 */
public abstract class A5MachineBlockEntity extends BlockEntity implements Inventory, MainsDevice {

    protected final SimpleInventory inventory;
    public boolean enabled = true;
    public int progress = 0;
    public double lastPowerKw = 0.0;
    public long workTicks = 0;

    protected A5MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        this.inventory = new SimpleInventory(slots);
    }

    /** 额定负载功率 (kW)。 */
    protected abstract double ratedKw();

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return enabled ? ratedKw() * 1000.0 / MainsGrid.NOMINAL_V : 0.0;
    }

    /** 市电是否健康且容量足以驱动本设备。 */
    public boolean gridReady() {
        if (!enabled || world == null || pos == null || world.isClient) return false;
        MainsGrid.Grid grid = MainsGrid.at(world, pos);
        if (grid == null || !grid.energized()) return false;
        double availableKw = grid.powerW * grid.supplyA / Math.max(0.001, grid.demandA) / 1000.0;
        return grid.busVoltage >= MainsGrid.NOMINAL_V * 0.75
                && availableKw >= ratedKw() * 0.85;
    }

    public void toggle() { enabled = !enabled; markDirty(); }
    public boolean isEnabled() { return enabled; }

    /** 右键状态读数（各子类覆写）。 */
    public String statusLine() {
        return "§b[深空设备] §7状态 §f" + (enabled ? "启用" : "关闭")
                + " §7| 功率 §f" + Units.power(lastPowerKw);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = !nbt.contains("enabled") || nbt.getBoolean("enabled");
        progress = nbt.getInt("progress");
        lastPowerKw = nbt.getDouble("lastPowerKw");
        workTicks = nbt.getLong("workTicks");
        inventory.readNbtList(nbt.getList("Items", net.minecraft.nbt.NbtElement.COMPOUND_TYPE));
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putInt("progress", progress);
        nbt.putDouble("lastPowerKw", lastPowerKw);
        nbt.putLong("workTicks", workTicks);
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
