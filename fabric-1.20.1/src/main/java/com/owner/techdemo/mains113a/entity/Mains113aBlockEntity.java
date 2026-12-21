package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 build 113a — 市电负载设备基类：额定电流 / 最低工作电压 / 通电判定 / NBT。 */
public abstract class Mains113aBlockEntity extends BlockEntity implements MainsDevice {
    protected boolean enabled = true;
    protected boolean active = false;
    protected double lastVoltage = 0.0;
    protected long worked = 0;

    protected Mains113aBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isEnabled() { return enabled; }
    public boolean isActive() { return active; }
    public double getLastVoltage() { return lastVoltage; }
    public long getWorked() { return worked; }

    public void toggle() {
        enabled = !enabled;
        markDirty();
    }

    /** 额定负载电流（A） */
    public abstract double ratedAmps();

    /** 最低工作电压（V） */
    public abstract double minVoltage();

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return enabled ? ratedAmps() : 0.0;
    }

    /** 刷新电压与工作态；返回当前是否通电工作。active 变化时回调 onActiveChanged。 */
    protected boolean refreshPower(World world, BlockPos pos) {
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double v = g.voltageAt(pos);
        lastVoltage = v;
        boolean on = enabled && v >= minVoltage() && g.current > 0.001;
        if (on != active) {
            active = on;
            markDirty();
            onActiveChanged(world, pos);
        }
        return on;
    }

    protected void onActiveChanged(World world, BlockPos pos) {}

    protected void countWork() {
        worked++;
        markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putBoolean("active", active);
        nbt.putLong("worked", worked);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = !nbt.contains("enabled") || nbt.getBoolean("enabled");
        active = nbt.getBoolean("active");
        worked = nbt.getLong("worked");
    }
}
