package com.owner.techdemo.frontier2;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.frontier2.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Beta 1 build20a — dynamic machinery block entities */
public final class Frontier2BlockEntities {

    public static final BlockEntityType<ConveyorBlockEntity> CONVEYOR =
            BlockEntityType.Builder.create(ConveyorBlockEntity::new, Frontier2Blocks.CONVEYOR).build(null);
    public static final BlockEntityType<EnergyPipeBlockEntity> ENERGY_PIPE =
            BlockEntityType.Builder.create(EnergyPipeBlockEntity::new, Frontier2Blocks.ENERGY_PIPE).build(null);
    public static final BlockEntityType<RotaryShaftBlockEntity> SHAFT =
            BlockEntityType.Builder.create(RotaryShaftBlockEntity::new, Frontier2Blocks.SHAFT).build(null);
    public static final BlockEntityType<ExtractorBlockEntity> EXTRACTOR =
            BlockEntityType.Builder.create(ExtractorBlockEntity::new, Frontier2Blocks.EXTRACTOR).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("frontier_conveyor"), CONVEYOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("frontier_energy_pipe"), ENERGY_PIPE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("frontier_rotary_shaft"), SHAFT);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("frontier_extractor"), EXTRACTOR);
    }

    private Frontier2BlockEntities() {}
}
