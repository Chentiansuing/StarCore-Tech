package com.owner.techdemo.alpha1g;

import com.owner.techdemo.alpha1g.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build379a 智能存储网络方块实体注册 */
public final class Alpha1gBlockEntities {
    public static final BlockEntityType<NetStorageCoreBlockEntity> NET_STORAGE_CORE =
            BlockEntityType.Builder.create(NetStorageCoreBlockEntity::new, Alpha1gBlocks.NET_STORAGE_CORE).build(null);
    public static final BlockEntityType<StorageDriveBlockEntity> STORAGE_DRIVE =
            BlockEntityType.Builder.create(StorageDriveBlockEntity::new, Alpha1gBlocks.STORAGE_DRIVE).build(null);
    public static final BlockEntityType<NetControllerBlockEntity> NET_CONTROLLER =
            BlockEntityType.Builder.create(NetControllerBlockEntity::new, Alpha1gBlocks.NET_CONTROLLER).build(null);
    public static final BlockEntityType<NetCraftCoreBlockEntity> NET_CRAFT_CORE =
            BlockEntityType.Builder.create(NetCraftCoreBlockEntity::new, Alpha1gBlocks.NET_CRAFT_CORE).build(null);
    public static final BlockEntityType<CraftingProcessorBlockEntity> CRAFTING_PROCESSOR =
            BlockEntityType.Builder.create(CraftingProcessorBlockEntity::new, Alpha1gBlocks.CRAFTING_PROCESSOR).build(null);
    public static final BlockEntityType<NetItemInterfaceBlockEntity> NET_ITEM_INTERFACE =
            BlockEntityType.Builder.create(NetItemInterfaceBlockEntity::new, Alpha1gBlocks.NET_ITEM_INTERFACE).build(null);
    public static final BlockEntityType<NetPatternEncoderBlockEntity> NET_PATTERN_ENCODER =
            BlockEntityType.Builder.create(NetPatternEncoderBlockEntity::new, Alpha1gBlocks.NET_PATTERN_ENCODER).build(null);
    public static final BlockEntityType<NetChannelRouterBlockEntity> NET_CHANNEL_ROUTER =
            BlockEntityType.Builder.create(NetChannelRouterBlockEntity::new, Alpha1gBlocks.NET_CHANNEL_ROUTER).build(null);
    public static final BlockEntityType<NetTerminalBlockEntity> NET_TERMINAL =
            BlockEntityType.Builder.create(NetTerminalBlockEntity::new, Alpha1gBlocks.NET_TERMINAL).build(null);
    public static final BlockEntityType<NetEnergyCellBlockEntity> NET_ENERGY_CELL =
            BlockEntityType.Builder.create(NetEnergyCellBlockEntity::new, Alpha1gBlocks.NET_ENERGY_CELL).build(null);

    public static void register() {
        reg("net_storage_core", NET_STORAGE_CORE); reg("storage_drive", STORAGE_DRIVE);
        reg("net_controller", NET_CONTROLLER); reg("net_craft_core", NET_CRAFT_CORE);
        reg("crafting_processor", CRAFTING_PROCESSOR); reg("net_item_interface", NET_ITEM_INTERFACE);
        reg("net_pattern_encoder", NET_PATTERN_ENCODER); reg("net_channel_router", NET_CHANNEL_ROUTER);
        reg("net_terminal", NET_TERMINAL); reg("net_energy_cell", NET_ENERGY_CELL);
    }
    private static void reg(String id, BlockEntityType<?> t) { Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t); }
    private Alpha1gBlockEntities() {}
}
