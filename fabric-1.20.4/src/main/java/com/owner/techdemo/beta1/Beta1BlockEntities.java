package com.owner.techdemo.beta1;

import com.owner.techdemo.beta1.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Beta 1 方块实体注册 */
public final class Beta1BlockEntities {

    public static final BlockEntityType<PortalCoreBlockEntity> PORTAL_CORE =
            BlockEntityType.Builder.create(PortalCoreBlockEntity::new, Beta1Blocks.PORTAL_CORE).build(null);
    public static final BlockEntityType<UpgradeBlockEntity> UPGRADE_STATION =
            BlockEntityType.Builder.create(UpgradeBlockEntity::new, Beta1Blocks.UPGRADE_STATION).build(null);
    public static final BlockEntityType<QuantumStorageBlockEntity> QUANTUM_STORAGE =
            BlockEntityType.Builder.create(QuantumStorageBlockEntity::new, Beta1Blocks.QUANTUM_STORAGE).build(null);
    public static final BlockEntityType<AutoMinerBlockEntity> AUTO_MINER =
            BlockEntityType.Builder.create(AutoMinerBlockEntity::new, Beta1Blocks.AUTO_MINER).build(null);

    public static void register() {
        reg("portal_core", PORTAL_CORE);
        reg("upgrade_station", UPGRADE_STATION);
        reg("quantum_storage", QUANTUM_STORAGE);
        reg("auto_miner", AUTO_MINER);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Beta1BlockEntities() {}
}
