package com.owner.techdemo.frontier;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.frontier.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Beta 1 — block entity registration */
public final class FrontierBlockEntities {

    public static final BlockEntityType<SmelterCoreBlockEntity> SMELTER_CORE =
            BlockEntityType.Builder.create(SmelterCoreBlockEntity::new, FrontierBlocks.SMELTER_CORE).build(null);
    public static final BlockEntityType<ResearchTableBlockEntity> RESEARCH_TABLE =
            BlockEntityType.Builder.create(ResearchTableBlockEntity::new, FrontierBlocks.RESEARCH_TABLE).build(null);
    public static final BlockEntityType<FrontierMinerBlockEntity> MINER =
            BlockEntityType.Builder.create(FrontierMinerBlockEntity::new, FrontierBlocks.MINER).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("frontier_smelter_core"), SMELTER_CORE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("frontier_research_table"), RESEARCH_TABLE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("frontier_miner"), MINER);
    }

    private FrontierBlockEntities() {}
}
