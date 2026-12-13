package com.owner.techdemo.beta1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.beta1.entity.*;
import com.owner.techdemo.block.MachineBlock;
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

/** Beta 1 方块 - Future-Platform 分支的新平台功能 */
public final class Beta1Blocks {

    // 平台核心功能
    public static final Block PORTAL_CORE = new PortalCore();
    public static final Block PORTAL_FRAME = simple(8F, MapColor.CYAN);
    public static final Block UPGRADE_STATION = new UpgradeStation();
    public static final Block QUANTUM_STORAGE = new QuantumStorage();
    public static final Block AUTO_MINER = new AutoMiner();

    // 大量新功能方块（数据表驱动）
    public static final Block MATTER_CONVERTER = simple(6F, MapColor.PURPLE);
    public static final Block TIME_ACCELERATOR = simple(7F, MapColor.GOLD);
    public static final Block NETWORK_RELAY = simple(3F, MapColor.CYAN);
    public static final Block HOLOGRAM_PROJECTOR = simple(2F, MapColor.LIGHT_BLUE);
    public static final Block REDSTONE_PROGRAMMER = simple(3F, MapColor.RED);
    public static final Block FUSION_REACTOR = simple(10F, MapColor.CYAN);
    public static final Block ENERGY_CORE_MK3 = new Block(FabricBlockSettings.create().hardness(8F).luminance(15).mapColor(MapColor.GOLD));
    public static final Block ITEM_TELEPORTER = simple(5F, MapColor.PURPLE);
    public static final Block INDUSTRIAL_FURNACE = new Block(FabricBlockSettings.create().hardness(6F).luminance(10).mapColor(MapColor.ORANGE));
    public static final Block CRYO_CHAMBER = simple(5F, MapColor.LIGHT_BLUE);
    public static final Block REACTOR_CASING = simple(8F, MapColor.GRAY);
    public static final Block QUANTUM_CIRCUIT = simple(4F, MapColor.PURPLE);
    public static final Block NANITE_ASSEMBLER = simple(6F, MapColor.CYAN);
    public static final Block DATA_BANK = simple(5F, MapColor.BLUE);
    public static final Block POWER_JUNCTION = simple(4F, MapColor.YELLOW);
    public static final Block SIGNAL_BOOSTER = simple(3F, MapColor.RED);
    public static final Block VOID_EXTRACTOR = simple(9F, MapColor.BLACK);
    public static final Block STAR_FORGE = simple(10F, MapColor.GOLD);
    public static final Block GRAVITY_GENERATOR = simple(8F, MapColor.GRAY);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("portal_core", PORTAL_CORE); reg("portal_frame", PORTAL_FRAME);
        reg("upgrade_station", UPGRADE_STATION); reg("quantum_storage", QUANTUM_STORAGE);
        reg("auto_miner", AUTO_MINER); reg("matter_converter", MATTER_CONVERTER);
        reg("time_accelerator", TIME_ACCELERATOR); reg("network_relay", NETWORK_RELAY);
        reg("hologram_projector", HOLOGRAM_PROJECTOR); reg("redstone_programmer", REDSTONE_PROGRAMMER);
        reg("fusion_reactor", FUSION_REACTOR); reg("energy_core_mk3", ENERGY_CORE_MK3);
        reg("item_teleporter", ITEM_TELEPORTER); reg("industrial_furnace", INDUSTRIAL_FURNACE);
        reg("cryo_chamber", CRYO_CHAMBER); reg("reactor_casing", REACTOR_CASING);
        reg("quantum_circuit", QUANTUM_CIRCUIT); reg("nanite_assembler", NANITE_ASSEMBLER);
        reg("data_bank", DATA_BANK); reg("power_junction", POWER_JUNCTION);
        reg("signal_booster", SIGNAL_BOOSTER); reg("void_extractor", VOID_EXTRACTOR);
        reg("star_forge", STAR_FORGE); reg("gravity_generator", GRAVITY_GENERATOR);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class PortalCore extends MachineBlock<PortalCoreBlockEntity> {
        public PortalCore() { super(FabricBlockSettings.create().hardness(8F).luminance(12).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PortalCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<PortalCoreBlockEntity> getBlockEntityType() { return Beta1BlockEntities.PORTAL_CORE; }
        @Nullable @Override protected BlockEntityTicker<PortalCoreBlockEntity> getServerTicker() { return PortalCoreBlockEntity::tick; }
    }
    public static final class UpgradeStation extends MachineBlock<UpgradeBlockEntity> {
        public UpgradeStation() { super(FabricBlockSettings.create().hardness(5F).luminance(6).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new UpgradeBlockEntity(p,s); }
        @Override protected BlockEntityType<UpgradeBlockEntity> getBlockEntityType() { return Beta1BlockEntities.UPGRADE_STATION; }
        @Nullable @Override protected BlockEntityTicker<UpgradeBlockEntity> getServerTicker() { return null; }
    }
    public static final class QuantumStorage extends MachineBlock<QuantumStorageBlockEntity> {
        public QuantumStorage() { super(FabricBlockSettings.create().hardness(8F).luminance(8).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumStorageBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumStorageBlockEntity> getBlockEntityType() { return Beta1BlockEntities.QUANTUM_STORAGE; }
        @Nullable @Override protected BlockEntityTicker<QuantumStorageBlockEntity> getServerTicker() { return null; }
    }
    public static final class AutoMiner extends MachineBlock<AutoMinerBlockEntity> {
        public AutoMiner() { super(FabricBlockSettings.create().hardness(7F).luminance(4).mapColor(MapColor.STONE_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AutoMinerBlockEntity(p,s); }
        @Override protected BlockEntityType<AutoMinerBlockEntity> getBlockEntityType() { return Beta1BlockEntities.AUTO_MINER; }
        @Nullable @Override protected BlockEntityTicker<AutoMinerBlockEntity> getServerTicker() { return AutoMinerBlockEntity::tick; }
    }
}
