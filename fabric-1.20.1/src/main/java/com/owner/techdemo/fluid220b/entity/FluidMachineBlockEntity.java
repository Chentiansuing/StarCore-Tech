package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.FluidNode;
import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 build 220b — 流体设备基类：统一 NBT、供电判定与各面流体接口。 */
public abstract class FluidMachineBlockEntity extends BlockEntity implements FluidNode, MainsDevice {
    protected boolean enabled = true;
    protected boolean active = false;
    protected String fluidId = "";
    protected int amountMb = 0;
    protected double lastPressure = 0.0;
    protected long worked = 0;

    protected FluidMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isEnabled() { return enabled; }
    public boolean isActive() { return active; }
    public String getFluidId() { return fluidId; }
    public int getAmountMb() { return amountMb; }
    public double getLastPressure() { return lastPressure; }
    public long getWorked() { return worked; }

    public void toggle() { enabled = !enabled; markDirty(); }

    public abstract double ratedAmps();
    public abstract double minVoltage();

    /** 可存储容量（mB）；0 表示非容器（阀门/仪表/过滤器/分配器）。 */
    public int capacityMb() { return 0; }

    /** 作为流体源时的增压（kPa）。 */
    public double pressureBoost() { return 0.0; }

    /** 是否所有面呈现同一流体（转换器/汽轮机等按面区分，返回 false）。 */
    public boolean uniformSides() { return true; }

    @Override
    public double mainsDemand(World world, BlockPos pos) { return enabled ? ratedAmps() : 0.0; }

    protected boolean refreshPower(World world, BlockPos pos) {
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double v = g.voltageAt(pos);
        boolean on = enabled && (ratedAmps() <= 0.0 || (v >= minVoltage() && g.current > 0.001));
        active = on;
        return on;
    }

    @Override
    public String sideFluid(World world, BlockPos pos, Direction toward) {
        return uniformSides() ? fluidId : "";
    }

    @Override
    public int sideAmount(World world, BlockPos pos, Direction toward) {
        return uniformSides() ? amountMb : 0;
    }

    @Override
    public double sidePressure(World world, BlockPos pos, Direction toward) {
        return uniformSides() && amountMb > 0 ? pressureBoost() : 0.0;
    }

    @Override
    public int drainSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (!uniformSides() || !id.equals(fluidId)) return 0;
        int take = Math.min(amountMb, mb);
        amountMb -= take;
        if (amountMb <= 0) { amountMb = 0; fluidId = ""; }
        if (take > 0) markDirty();
        return take;
    }

    @Override
    public int fillSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (!uniformSides() || capacityMb() <= 0) return 0;
        if (!fluidId.isEmpty() && !fluidId.equals(id)) return 0;
        int put = Math.min(capacityMb() - amountMb, mb);
        if (put <= 0) return 0;
        fluidId = id;
        amountMb += put;
        markDirty();
        return put;
    }

    protected void countWork() { worked++; markDirty(); }

    /** 检查相邻容器是否有指定物品（不消耗）。 */
    protected static boolean hasAdjacentItem(World world, BlockPos pos, net.minecraft.item.Item item) {
        for (Direction d : Direction.values()) {
            if (!(world.getBlockEntity(pos.offset(d)) instanceof net.minecraft.inventory.Inventory inv)) continue;
            for (int i = 0; i < inv.size(); i++) {
                if (inv.getStack(i).isOf(item)) return true;
            }
        }
        return false;
    }

    /** 从相邻容器取出 1 个指定物品（用于混合器/冷却器消耗材料）。 */
    protected static boolean consumeAdjacentItem(World world, BlockPos pos, net.minecraft.item.Item item) {
        for (Direction d : Direction.values()) {
            if (!(world.getBlockEntity(pos.offset(d)) instanceof net.minecraft.inventory.Inventory inv)) continue;
            for (int i = 0; i < inv.size(); i++) {
                net.minecraft.item.ItemStack s = inv.getStack(i);
                if (s.isOf(item) && !s.isEmpty()) {
                    s.decrement(1);
                    inv.markDirty();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putBoolean("active", active);
        nbt.putString("fluidId", fluidId);
        nbt.putInt("amountMb", amountMb);
        nbt.putDouble("lastPressure", lastPressure);
        nbt.putLong("worked", worked);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = !nbt.contains("enabled") || nbt.getBoolean("enabled");
        active = nbt.getBoolean("active");
        fluidId = nbt.getString("fluidId");
        amountMb = nbt.getInt("amountMb");
        lastPressure = nbt.getDouble("lastPressure");
        worked = nbt.getLong("worked");
    }
}
