package com.owner.techdemo.prealpha1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.prealpha1.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Pre-Alpha 1 build 11a */
public final class PreAlpha1BlockEntities {
    public static final BlockEntityType<DriveShaftBlockEntity> DRIVE_SHAFT =
        BlockEntityType.Builder.create(DriveShaftBlockEntity::new, PreAlpha1Blocks.DRIVE_SHAFT).build(null);
    public static final BlockEntityType<StepRecorderBlockEntity> STEP_RECORDER =
        BlockEntityType.Builder.create(StepRecorderBlockEntity::new, PreAlpha1Blocks.STEP_RECORDER).build(null);
    public static final BlockEntityType<CameraBlockEntity> CAMERA =
        BlockEntityType.Builder.create(CameraBlockEntity::new, PreAlpha1Blocks.CAMERA).build(null);
    public static final BlockEntityType<MidCaseBlockEntity> MID_CASE =
        BlockEntityType.Builder.create(MidCaseBlockEntity::new, PreAlpha1Blocks.MID_CASE).build(null);
    public static final BlockEntityType<GameConsoleBlockEntity> GAME_CONSOLE =
        BlockEntityType.Builder.create(GameConsoleBlockEntity::new, PreAlpha1Blocks.GAME_CONSOLE).build(null);
    public static final BlockEntityType<AssemblyMachineToolBlockEntity> ASSEMBLY_MACHINE_TOOL =
        BlockEntityType.Builder.create(AssemblyMachineToolBlockEntity::new, PreAlpha1Blocks.ASSEMBLY_MACHINE_TOOL).build(null);
    public static final BlockEntityType<AssemblerBlockEntity> ASSEMBLER =
        BlockEntityType.Builder.create(AssemblerBlockEntity::new, PreAlpha1Blocks.ASSEMBLER).build(null);
    public static final BlockEntityType<TransistorBlockEntity> TRANSISTOR =
        BlockEntityType.Builder.create(TransistorBlockEntity::new, PreAlpha1Blocks.TRANSISTOR).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pa1x_drive_shaft"), DRIVE_SHAFT);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pa1x_step_recorder"), STEP_RECORDER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pa1x_camera"), CAMERA);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pa1x_mid_case"), MID_CASE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pa1x_game_console"), GAME_CONSOLE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pa1x_assembly_machine_tool"), ASSEMBLY_MACHINE_TOOL);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pa1x_assembler"), ASSEMBLER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pa1x_transistor"), TRANSISTOR);
    }
    private PreAlpha1BlockEntities() {}
}
