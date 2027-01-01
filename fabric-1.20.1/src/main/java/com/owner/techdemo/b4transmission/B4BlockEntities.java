package com.owner.techdemo.b4transmission;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.b4transmission.entity.B4WorkBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Beta 4 — 1 类 BlockEntityType 覆盖 12 个传动设备。 */
public final class B4BlockEntities {

    public static final BlockEntityType<B4WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new B4WorkBlockEntity(p, s, B4Blocks.workKind(s.getBlock())),
                    B4Blocks.DRIVE_SHAFT, B4Blocks.GEAR_PAIR, B4Blocks.PLANETARY_GEAR,
                    B4Blocks.BELT_DRIVE, B4Blocks.CHAIN_DRIVE, B4Blocks.CLUTCH,
                    B4Blocks.COUPLING, B4Blocks.FLYWHEEL, B4Blocks.BEARING_BLOCK,
                    B4Blocks.STEAM_TURBINE, B4Blocks.DYNAMOMETER, B4Blocks.CENTRIFUGAL_GOVERNOR).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("b4t_work"), WORK);
    }

    private B4BlockEntities() {}
}
