package com.owner.techdemo.alpha1c;

import com.owner.techdemo.alpha1c.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build157a 方块实体注册 */
public final class Alpha1cBlockEntities {

    public static final BlockEntityType<RocketPadBlockEntity> ROCKET_PAD =
            BlockEntityType.Builder.create(RocketPadBlockEntity::new, Alpha1cBlocks.ROCKET_PAD).build(null);
    public static final BlockEntityType<OxygenGeneratorBlockEntity> OXYGEN_GENERATOR =
            BlockEntityType.Builder.create(OxygenGeneratorBlockEntity::new, Alpha1cBlocks.OXYGEN_GENERATOR).build(null);
    public static final BlockEntityType<SpaceStationCoreBlockEntity> SPACE_STATION_CORE =
            BlockEntityType.Builder.create(SpaceStationCoreBlockEntity::new, Alpha1cBlocks.SPACE_STATION_CORE).build(null);
    public static final BlockEntityType<DeepSpaceRadarBlockEntity> DEEP_SPACE_RADAR =
            BlockEntityType.Builder.create(DeepSpaceRadarBlockEntity::new, Alpha1cBlocks.DEEP_SPACE_RADAR).build(null);
    public static final BlockEntityType<LunarExtractorBlockEntity> LUNAR_EXTRACTOR =
            BlockEntityType.Builder.create(LunarExtractorBlockEntity::new, Alpha1cBlocks.LUNAR_EXTRACTOR).build(null);

    public static void register() {
        reg("rocket_pad", ROCKET_PAD);
        reg("oxygen_generator", OXYGEN_GENERATOR);
        reg("space_station_core", SPACE_STATION_CORE);
        reg("deep_space_radar", DEEP_SPACE_RADAR);
        reg("lunar_extractor", LUNAR_EXTRACTOR);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Alpha1cBlockEntities() {}
}
