package com.owner.techdemo.plc;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.plc.entity.PlcBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 build43a — PLC 方块实体类型 */
public final class PlcBlockEntities {
    public static final BlockEntityType<PlcBlockEntity> PLC = BlockEntityType.Builder
            .create(PlcBlockEntity::new, PlcBlocks.PLC)
            .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("plc43_controller"), PLC);
    }

    private PlcBlockEntities() {}
}
