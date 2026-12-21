package com.owner.techdemo.computer;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.computer.entity.AdvancedCaseBlockEntity;
import com.owner.techdemo.computer.entity.ComputerCoreBlockEntity;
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

/** 1.3 build101b — 全面电脑系统：主机 + 硬件部件 + 高级机箱 */
public final class ComputerBlocks {
    public static final Block COMPUTER_CORE = new ComputerCoreBlock();
    public static final Block ADVANCED_CASE = new AdvancedCaseBlock();
    public static final Block CPU = simple(6.0F, MapColor.LIGHT_BLUE);
    public static final Block RAM = simple(4.0F, MapColor.CYAN);
    public static final Block DISK = simple(5.0F, MapColor.GRAY);
    public static final Block MOTHERBOARD = simple(7.0F, MapColor.GREEN);
    public static final Block POWER_SUPPLY = simple(6.0F, MapColor.YELLOW);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h * 2).mapColor(c));
    }

    public static void register() {
        reg("comp101_core", COMPUTER_CORE);
        reg("comp101_adv_case", ADVANCED_CASE);
        reg("comp101_cpu", CPU);
        reg("comp101_ram", RAM);
        reg("comp101_disk", DISK);
        reg("comp101_motherboard", MOTHERBOARD);
        reg("comp101_power", POWER_SUPPLY);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    /** 计算机主机：右键由 ComputerEvents 处理 */
    public static final class ComputerCoreBlock extends MachineBlock<ComputerCoreBlockEntity> {
        public ComputerCoreBlock() { super(FabricBlockSettings.create().hardness(6.0F).luminance(8).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ComputerCoreBlockEntity(p, s); }
        @Override protected BlockEntityType<ComputerCoreBlockEntity> getBlockEntityType() { return ComputerBlockEntities.COMPUTER_CORE; }
        @Nullable @Override protected BlockEntityTicker<ComputerCoreBlockEntity> getServerTicker() { return ComputerCoreBlockEntity::tick; }
    }

    /** 高级机箱：右键由 ComputerEvents 处理 */
    public static final class AdvancedCaseBlock extends MachineBlock<AdvancedCaseBlockEntity> {
        public AdvancedCaseBlock() { super(FabricBlockSettings.create().hardness(5.0F).luminance(3).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AdvancedCaseBlockEntity(p, s); }
        @Override protected BlockEntityType<AdvancedCaseBlockEntity> getBlockEntityType() { return ComputerBlockEntities.ADVANCED_CASE; }
        @Nullable @Override protected BlockEntityTicker<AdvancedCaseBlockEntity> getServerTicker() { return AdvancedCaseBlockEntity::tick; }
    }

    private ComputerBlocks() {}
}
