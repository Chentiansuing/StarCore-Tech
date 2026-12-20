package com.owner.techdemo.steampower;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.steampower.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 1.2 Beta 1 build64a — 蒸汽动力闭环：锅炉 → 管道 → 轮机 → 冷凝器。
 * 与 20a 能量网络联动：轮机把蒸汽转成电能送进电网。
 */
public final class SteamPowerBlocks {

    public static final Block BOILER = new MachineBlock<SteamBoilerBlockEntity>(
            FabricBlockSettings.create().hardness(10F).luminance(9).mapColor(MapColor.RED)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SteamBoilerBlockEntity(p, s); }
        @Override protected BlockEntityType<SteamBoilerBlockEntity> getBlockEntityType() { return SteamPowerBlockEntities.BOILER; }
        @Nullable @Override protected BlockEntityTicker<SteamBoilerBlockEntity> getServerTicker() { return SteamBoilerBlockEntity::tick; }
    };

    public static final Block PIPE = new MachineBlock<SteamPipeBlockEntity>(
            FabricBlockSettings.create().hardness(3F).luminance(3).mapColor(MapColor.LIGHT_BLUE_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SteamPipeBlockEntity(p, s); }
        @Override protected BlockEntityType<SteamPipeBlockEntity> getBlockEntityType() { return SteamPowerBlockEntities.PIPE; }
        @Nullable @Override protected BlockEntityTicker<SteamPipeBlockEntity> getServerTicker() { return SteamPipeBlockEntity::tick; }
    };

    public static final Block TURBINE = new MachineBlock<SteamTurbineGenBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(7).mapColor(MapColor.IRON_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SteamTurbineGenBlockEntity(p, s); }
        @Override protected BlockEntityType<SteamTurbineGenBlockEntity> getBlockEntityType() { return SteamPowerBlockEntities.TURBINE; }
        @Nullable @Override protected BlockEntityTicker<SteamTurbineGenBlockEntity> getServerTicker() { return SteamTurbineGenBlockEntity::tick; }
    };

    public static final Block CONDENSER = new MachineBlock<SteamCondenserBlockEntity>(
            FabricBlockSettings.create().hardness(6F).luminance(4).mapColor(MapColor.CYAN)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SteamCondenserBlockEntity(p, s); }
        @Override protected BlockEntityType<SteamCondenserBlockEntity> getBlockEntityType() { return SteamPowerBlockEntities.CONDENSER; }
        @Nullable @Override protected BlockEntityTicker<SteamCondenserBlockEntity> getServerTicker() { return SteamCondenserBlockEntity::tick; }
    };

    public static void register() {
        reg("sp_boiler", BOILER);
        reg("sp_pipe", PIPE);
        reg("sp_turbine_gen", TURBINE);
        reg("sp_condenser", CONDENSER);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id),
                new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private SteamPowerBlocks() {}
}
