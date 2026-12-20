package com.owner.techdemo.steampower;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.steampower.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Beta 1 build64a — steam power block entities */
public final class SteamPowerBlockEntities {

    public static final BlockEntityType<SteamBoilerBlockEntity> BOILER =
            BlockEntityType.Builder.create(SteamBoilerBlockEntity::new, SteamPowerBlocks.BOILER).build(null);
    public static final BlockEntityType<SteamPipeBlockEntity> PIPE =
            BlockEntityType.Builder.create(SteamPipeBlockEntity::new, SteamPowerBlocks.PIPE).build(null);
    public static final BlockEntityType<SteamTurbineGenBlockEntity> TURBINE =
            BlockEntityType.Builder.create(SteamTurbineGenBlockEntity::new, SteamPowerBlocks.TURBINE).build(null);
    public static final BlockEntityType<SteamCondenserBlockEntity> CONDENSER =
            BlockEntityType.Builder.create(SteamCondenserBlockEntity::new, SteamPowerBlocks.CONDENSER).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("sp_boiler"), BOILER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("sp_pipe"), PIPE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("sp_turbine_gen"), TURBINE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("sp_condenser"), CONDENSER);
    }

    private SteamPowerBlockEntities() {}
}
