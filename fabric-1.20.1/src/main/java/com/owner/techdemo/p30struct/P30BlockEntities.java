package com.owner.techdemo.p30struct;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p30struct.entity.P30WorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.Arrays;

/** 2.0 原型 3 — 22 种结构构件共用一类 BlockEntityType。 */
public final class P30BlockEntities {

    public static final BlockEntityType<P30WorkBlockEntity> WORK = BlockEntityType.Builder.create(
            (p, s) -> new P30WorkBlockEntity(p, s, P30Blocks.kindOf(s.getBlock())),
            P30Blocks.ALL).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("p30_work"), WORK);
    }

    private P30BlockEntities() {}
}
