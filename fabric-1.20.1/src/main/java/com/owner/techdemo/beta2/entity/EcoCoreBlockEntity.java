package com.owner.techdemo.beta2.entity;

import com.owner.techdemo.beta2.Beta2BlockEntities;
import com.owner.techdemo.beta2.SystemBus;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 生态核心 - SystemBus 中央节点。
 * 吸收全系统事件转化为能量；静态订阅一次，用弱注册表管理活跃核心（避免泄漏）。
 */
public class EcoCoreBlockEntity extends BlockEntity {
    private static final java.util.Set<EcoCoreBlockEntity> ACTIVE = Collections.newSetFromMap(new WeakHashMap<>());
    private static boolean subscribed = false;

    private final EnergyStorage energy = new EnergyStorage(1_000_000, 100_000);
    private int resonance = 0;

    public EcoCoreBlockEntity(BlockPos pos, BlockState state) {
        super(Beta2BlockEntities.ECO_CORE, pos, state);
        if (!subscribed) {
            SystemBus.subscribe(payload -> {
                for (EcoCoreBlockEntity core : ACTIVE) {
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
        ACTIVE.add(be); // 弱引用注册，方块卸载后自动回收（无泄漏）
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); energy.writeNbt(nbt); nbt.putInt("Resonance", resonance);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt); energy.readNbt(nbt); this.resonance = nbt.getInt("Resonance");
    }
}
