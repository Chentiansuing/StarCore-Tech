package com.owner.techdemo.beta3;

import com.owner.techdemo.beta3.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Beta 3 方块实体注册 */
public final class Beta3BlockEntities {

    public static final BlockEntityType<ReactorCoreBlockEntity> REACTOR_CORE =
            BlockEntityType.Builder.create(ReactorCoreBlockEntity::new, Beta3Blocks.REACTOR_CORE).build(null);
    public static final BlockEntityType<CorpTerminalBlockEntity> CORP_TERMINAL =
            BlockEntityType.Builder.create(CorpTerminalBlockEntity::new, Beta3Blocks.CORP_TERMINAL).build(null);

    public static void register() {
        reg("reactor_core", REACTOR_CORE);
        reg("corp_terminal", CORP_TERMINAL);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Beta3BlockEntities() {}
}
