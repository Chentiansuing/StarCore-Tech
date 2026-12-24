package com.owner.techdemo.alpha2factory.entity;

import com.owner.techdemo.alpha2factory.Alpha2Factory;
import com.owner.techdemo.alpha2factory.FactoryNode;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Alpha 2 — 工厂总控方块实体基类（每 20 tick 执行一次周期逻辑）。 */
public abstract class FactoryMachineBlockEntity extends BlockEntity implements FactoryNode {

    protected boolean enabled = true;
    protected long worked = 0;
    protected int signal = 0;

    protected FactoryMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void onTick(World world, BlockPos pos) {
        if (world.isClient) return;
        if ((world.getTime() + pos.getX() + pos.getZ()) % Alpha2Factory.TICK_INTERVAL != 0) return;
        if (!enabled) return;
        onCycle(world, pos);
        worked++;
        markDirty();
    }

    protected abstract void onCycle(World world, BlockPos pos);

    public void toggle() { enabled = !enabled; markDirty(); }
    public boolean isEnabled() { return enabled; }
    public long getWorked() { return worked; }

    @Override public boolean factoryEnabled() { return enabled; }
    @Override public int factorySignal() { return signal; }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = !nbt.contains("enabled") || nbt.getBoolean("enabled");
        worked = nbt.getLong("worked");
        signal = nbt.getInt("signal");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putLong("worked", worked);
        nbt.putInt("signal", signal);
    }
}
