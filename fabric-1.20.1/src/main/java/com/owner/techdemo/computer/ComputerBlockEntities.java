package com.owner.techdemo.computer;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.computer.entity.AdvancedCaseBlockEntity;
import com.owner.techdemo.computer.entity.ComputerCoreBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 build101b — 电脑系统 BE 类型 */
public final class ComputerBlockEntities {
    public static final BlockEntityType<ComputerCoreBlockEntity> COMPUTER_CORE = BlockEntityType.Builder
            .create(ComputerCoreBlockEntity::new, ComputerBlocks.COMPUTER_CORE)
            .build(null);
    public static final BlockEntityType<AdvancedCaseBlockEntity> ADVANCED_CASE = BlockEntityType.Builder
            .create(AdvancedCaseBlockEntity::new, ComputerBlocks.ADVANCED_CASE)
            .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("comp101_core"), COMPUTER_CORE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("comp101_adv_case"), ADVANCED_CASE);
    }

    private ComputerBlockEntities() {}
}
