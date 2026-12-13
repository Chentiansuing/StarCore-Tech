package com.owner.techdemo.alpha1xb;

import com.owner.techdemo.alpha1xb.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build110a 方块实体注册 */
public final class Alpha1xbBlockEntities {

    public static final BlockEntityType<RedstoneRandomizerBlockEntity> REDSTONE_RANDOMIZER =
            BlockEntityType.Builder.create(RedstoneRandomizerBlockEntity::new, Alpha1xbBlocks.REDSTONE_RANDOMIZER).build(null);
    public static final BlockEntityType<RedstoneRepeaterBlockEntity> REDSTONE_REPEATER =
            BlockEntityType.Builder.create(RedstoneRepeaterBlockEntity::new, Alpha1xbBlocks.REDSTONE_REPEATER).build(null);
    public static final BlockEntityType<IronChestBlockEntity> IRON_CHEST =
            BlockEntityType.Builder.create(IronChestBlockEntity::new, Alpha1xbBlocks.IRON_CHEST).build(null);
    public static final BlockEntityType<NukeFactoryBlockEntity> NUKE_FACTORY =
            BlockEntityType.Builder.create(NukeFactoryBlockEntity::new, Alpha1xbBlocks.NUKE_FACTORY).build(null);
    public static final BlockEntityType<FastFanBlockEntity> FAST_FAN =
            BlockEntityType.Builder.create(FastFanBlockEntity::new, Alpha1xbBlocks.FAST_FAN).build(null);
    public static final BlockEntityType<PrinterBlockEntity> PRINTER =
            BlockEntityType.Builder.create(PrinterBlockEntity::new, Alpha1xbBlocks.PRINTER).build(null);

    public static void register() {
        reg("redstone_randomizer", REDSTONE_RANDOMIZER);
        reg("redstone_repeater", REDSTONE_REPEATER);
        reg("iron_chest", IRON_CHEST);
        reg("nuke_factory", NUKE_FACTORY);
        reg("fast_fan", FAST_FAN);
        reg("printer", PRINTER);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Alpha1xbBlockEntities() {}
}
