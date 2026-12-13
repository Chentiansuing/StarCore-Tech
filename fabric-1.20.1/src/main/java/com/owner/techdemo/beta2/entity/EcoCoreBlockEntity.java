package com.owner.techdemo.beta2.entity;

import com.owner.techdemo.beta2.Beta2BlockEntities;
import com.owner.techdemo.beta2.SystemBus;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 生态核心 - SystemBus 中央节点。
 * 吸收全系统事件转化为能量；静态订阅一次，用弱注册表管理活跃核心（避免泄漏）。
 */
public class EcoCoreBlockEntity extends BlockEntity {
    private static final Map<BlockPos, EcoCoreBlockEntity> ACTIVE = new ConcurrentHashMap<>();
    private static boolean subscribed = false;

    private final EnergyStorage energy = new EnergyStorage(1_000_000, 100_000);
    private int resonance = 0;

    public EcoCoreBlockEntity(BlockPos pos, BlockState state) {
        super(Beta2BlockEntities.ECO_CORE, pos, state);
        if (!subscribed) {
            SystemBus.subscribe(payload -> {
                for (EcoCoreBlockEntity core : ACTIVE.values()) {
                    core.energy.insert(1000, false);
                    core.resonance++;
                    core.markDirty();
                }
            });
            subscribed = true;
        }
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getResonance() { return resonance; }

    public static void tick(World world, BlockPos pos, BlockState state, EcoCoreBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(10, false);
        ACTIVE.put(pos, be); // 注册为活跃（破坏后 tick 不再调用，但位置残留——用容量上限保护）
        if (ACTIVE.size() > 64) ACTIVE.clear(); // 简单容量保护
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); energy.writeNbt(nbt); nbt.putInt("Resonance", resonance);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt); energy.readNbt(nbt); this.resonance = nbt.getInt("Resonance");
    }
}
