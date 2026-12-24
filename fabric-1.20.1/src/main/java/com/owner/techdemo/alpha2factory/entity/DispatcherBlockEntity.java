package com.owner.techdemo.alpha2factory.entity;

import com.owner.techdemo.alpha2factory.Alpha2FactoryBlockEntities;
import com.owner.techdemo.alpha2factory.Alpha2FactoryBlocks;
import com.owner.techdemo.alpha2factory.FactoryGrid;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 生产调度器：读取动态行情 + 四网健康度，计算配额并下发到继电器与安全联锁器。 */
public final class DispatcherBlockEntity extends FactoryMachineBlockEntity {

    public String priorityItem = "";
    public String lastReason = "待机";
    public boolean interlocked = false;

    public DispatcherBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2FactoryBlockEntities.DISPATCHER, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, DispatcherBlockEntity be) {
        be.onTick(world, pos);
    }

    @Override public String factoryRole() { return "dispatcher"; }

    @Override
    protected void onCycle(World world, BlockPos pos) {
        FactoryGrid.Domain d = FactoryGrid.at(world, pos);
        signal = d.quotaLevel;
        priorityItem = d.priorityItem;
        lastReason = d.reason;
        interlocked = d.interlocked;
        for (BlockPos rp : d.relays) {
            if (world.getBlockEntity(rp) instanceof RelayBlockEntity relay) {
                relay.setQuota(d.quotaLevel);
                relay.setInterlocked(d.interlocked);
            }
        }
        for (BlockPos sp : d.safeties) {
            if (world.getBlockEntity(sp) instanceof SafetyBlockEntity safety) {
                safety.setInterlocked(d.interlocked);
            }
        }
        markDirty();
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        priorityItem = nbt.getString("priority");
        lastReason = nbt.getString("reason");
        interlocked = nbt.getBoolean("interlocked");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("priority", priorityItem);
        nbt.putString("reason", lastReason);
        nbt.putBoolean("interlocked", interlocked);
    }
}
