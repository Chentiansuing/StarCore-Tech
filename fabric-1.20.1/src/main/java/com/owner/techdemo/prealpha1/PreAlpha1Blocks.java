package com.owner.techdemo.prealpha1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.prealpha1.entity.*;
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

/** 1.3 Pre-Alpha 1 build 11a — new tech blocks */
public final class PreAlpha1Blocks {
    public static final Block DRIVE_SHAFT = new DriveShaftBlock();
    public static final Block STEP_RECORDER = new StepRecorderBlock();
    public static final Block CAMERA = new CameraBlock();
    public static final Block MID_CASE = new MidCaseBlock();
    public static final Block GAME_CONSOLE = new GameConsoleBlock();
    public static final Block ASSEMBLY_MACHINE_TOOL = new AssemblyMachineToolBlock();
    public static final Block ASSEMBLER = new AssemblerBlock();
    public static final Block TRANSISTOR = new TransistorBlock();
    public static final Block TRANSISTOR_ARRAY = simple(5.0F, MapColor.GREEN);
    public static final Block OPTICAL_DISC = simple(4.0F, MapColor.LIGHT_BLUE);
    public static final Block SERVO_GEAR = simple(6.0F, MapColor.GRAY);
    public static final Block PRECISION_CIRCUIT = simple(7.0F, MapColor.CYAN);
    public static final Block LENS_PACK = simple(5.0F, MapColor.BLUE);
    private static Block simple(float h, MapColor c) { return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c)); }
    public static void register() {
        reg("pa1x_drive_shaft", DRIVE_SHAFT);
        reg("pa1x_step_recorder", STEP_RECORDER);
        reg("pa1x_camera", CAMERA);
        reg("pa1x_mid_case", MID_CASE);
        reg("pa1x_game_console", GAME_CONSOLE);
        reg("pa1x_assembly_machine_tool", ASSEMBLY_MACHINE_TOOL);
        reg("pa1x_assembler", ASSEMBLER);
        reg("pa1x_transistor", TRANSISTOR);
        reg("pa1x_transistor_array", TRANSISTOR_ARRAY);
        reg("pa1x_optical_disc", OPTICAL_DISC);
        reg("pa1x_servo_gear", SERVO_GEAR);
        reg("pa1x_precision_circuit", PRECISION_CIRCUIT);
        reg("pa1x_lens_pack", LENS_PACK);
    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    public static final class DriveShaftBlock extends MachineBlock<DriveShaftBlockEntity> {
        public DriveShaftBlock() { super(FabricBlockSettings.create().hardness(5.0F).luminance(3).mapColor(MapColor.IRON_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DriveShaftBlockEntity(p,s); }
        @Override protected BlockEntityType<DriveShaftBlockEntity> getBlockEntityType() { return PreAlpha1BlockEntities.DRIVE_SHAFT; }
        @Nullable @Override protected BlockEntityTicker<DriveShaftBlockEntity> getServerTicker() { return DriveShaftBlockEntity::tick; }
    }

    public static final class StepRecorderBlock extends MachineBlock<StepRecorderBlockEntity> {
        public StepRecorderBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(5).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new StepRecorderBlockEntity(p,s); }
        @Override protected BlockEntityType<StepRecorderBlockEntity> getBlockEntityType() { return PreAlpha1BlockEntities.STEP_RECORDER; }
        @Nullable @Override protected BlockEntityTicker<StepRecorderBlockEntity> getServerTicker() { return StepRecorderBlockEntity::tick; }
    }

    public static final class CameraBlock extends MachineBlock<CameraBlockEntity> {
        public CameraBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(6).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CameraBlockEntity(p,s); }
        @Override protected BlockEntityType<CameraBlockEntity> getBlockEntityType() { return PreAlpha1BlockEntities.CAMERA; }
        @Nullable @Override protected BlockEntityTicker<CameraBlockEntity> getServerTicker() { return CameraBlockEntity::tick; }
    }

    public static final class MidCaseBlock extends MachineBlock<MidCaseBlockEntity> {
        public MidCaseBlock() { super(FabricBlockSettings.create().hardness(6.0F).luminance(4).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MidCaseBlockEntity(p,s); }
        @Override protected BlockEntityType<MidCaseBlockEntity> getBlockEntityType() { return PreAlpha1BlockEntities.MID_CASE; }
        @Nullable @Override protected BlockEntityTicker<MidCaseBlockEntity> getServerTicker() { return MidCaseBlockEntity::tick; }
    }

    public static final class GameConsoleBlock extends MachineBlock<GameConsoleBlockEntity> {
        public GameConsoleBlock() { super(FabricBlockSettings.create().hardness(5.0F).luminance(9).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GameConsoleBlockEntity(p,s); }
        @Override protected BlockEntityType<GameConsoleBlockEntity> getBlockEntityType() { return PreAlpha1BlockEntities.GAME_CONSOLE; }
        @Nullable @Override protected BlockEntityTicker<GameConsoleBlockEntity> getServerTicker() { return GameConsoleBlockEntity::tick; }
    }

    public static final class AssemblyMachineToolBlock extends MachineBlock<AssemblyMachineToolBlockEntity> {
        public AssemblyMachineToolBlock() { super(FabricBlockSettings.create().hardness(7.0F).luminance(7).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AssemblyMachineToolBlockEntity(p,s); }
        @Override protected BlockEntityType<AssemblyMachineToolBlockEntity> getBlockEntityType() { return PreAlpha1BlockEntities.ASSEMBLY_MACHINE_TOOL; }
        @Nullable @Override protected BlockEntityTicker<AssemblyMachineToolBlockEntity> getServerTicker() { return AssemblyMachineToolBlockEntity::tick; }
    }

    public static final class AssemblerBlock extends MachineBlock<AssemblerBlockEntity> {
        public AssemblerBlock() { super(FabricBlockSettings.create().hardness(8.0F).luminance(8).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AssemblerBlockEntity(p,s); }
        @Override protected BlockEntityType<AssemblerBlockEntity> getBlockEntityType() { return PreAlpha1BlockEntities.ASSEMBLER; }
        @Nullable @Override protected BlockEntityTicker<AssemblerBlockEntity> getServerTicker() { return AssemblerBlockEntity::tick; }
    }

    public static final class TransistorBlock extends MachineBlock<TransistorBlockEntity> {
        public TransistorBlock() { super(FabricBlockSettings.create().hardness(2.0F).luminance(4).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TransistorBlockEntity(p,s); }
        @Override protected BlockEntityType<TransistorBlockEntity> getBlockEntityType() { return PreAlpha1BlockEntities.TRANSISTOR; }
        @Nullable @Override protected BlockEntityTicker<TransistorBlockEntity> getServerTicker() { return TransistorBlockEntity::tick; }
    }
    private PreAlpha1Blocks() {}
}
