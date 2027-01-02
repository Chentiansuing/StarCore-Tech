package com.owner.techdemo.tf4field;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.tf4field.entity.Tf4WorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 2.0 原型 4 — 30 个场物理方块共用一类 BlockEntityType。 */
public final class Tf4BlockEntities {

    public static final BlockEntityType<Tf4WorkBlockEntity> WORK = BlockEntityType.Builder.create(
            (p, s) -> new Tf4WorkBlockEntity(p, s, Tf4Blocks.kindOf(s.getBlock())),
            Tf4Blocks.ALL).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("tf4_work"), WORK);
    }

    private Tf4BlockEntities() {}
}
