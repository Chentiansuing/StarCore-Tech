package com.owner.techdemo.p20b;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p20b.entity.P20bWorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 2.0 原型 2 — 多方块核心与轨道信号方块实体注册。 */
public final class P20bBlockEntities {

    public static final BlockEntityType<P20bWorkBlockEntity> WORK = BlockEntityType.Builder.create(
            (p, s) -> new P20bWorkBlockEntity(p, s, P20bBlocks.kindOf(s.getBlock())),
            P20bBlocks.DEPOT_CORE, P20bBlocks.SCALE_CORE, P20bBlocks.LAYER_CORE,
            P20bBlocks.TOWER_CORE, P20bBlocks.AXLE_COUNTER, P20bBlocks.BLOCK_SIGNAL,
            P20bBlocks.RAIL_TERMINAL).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("p20b_work"), WORK);
    }

    private P20bBlockEntities() {}
}
