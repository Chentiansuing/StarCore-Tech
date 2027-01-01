/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.entity.BlockEntityType.Builder
 *  net.minecraft.util.Identifier
 *  net.minecraft.registry.Registries
 */
package com.owner.techdemo.prealpha1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.prealpha1.PreAlpha1Blocks;
import com.owner.techdemo.prealpha1.entity.AssemblerBlockEntity;
import com.owner.techdemo.prealpha1.entity.AssemblyMachineToolBlockEntity;
import com.owner.techdemo.prealpha1.entity.CameraBlockEntity;
import com.owner.techdemo.prealpha1.entity.DriveShaftBlockEntity;
import com.owner.techdemo.prealpha1.entity.GameConsoleBlockEntity;
import com.owner.techdemo.prealpha1.entity.MidCaseBlockEntity;
import com.owner.techdemo.prealpha1.entity.StepRecorderBlockEntity;
import com.owner.techdemo.prealpha1.entity.TransistorBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class PreAlpha1BlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<DriveShaftBlockEntity> DRIVE_SHAFT = net.minecraft.block.entity.BlockEntityType.Builder.create(DriveShaftBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{PreAlpha1Blocks.DRIVE_SHAFT}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<StepRecorderBlockEntity> STEP_RECORDER = net.minecraft.block.entity.BlockEntityType.Builder.create(StepRecorderBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{PreAlpha1Blocks.STEP_RECORDER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<CameraBlockEntity> CAMERA = net.minecraft.block.entity.BlockEntityType.Builder.create(CameraBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{PreAlpha1Blocks.CAMERA}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<MidCaseBlockEntity> MID_CASE = net.minecraft.block.entity.BlockEntityType.Builder.create(MidCaseBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{PreAlpha1Blocks.MID_CASE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GameConsoleBlockEntity> GAME_CONSOLE = net.minecraft.block.entity.BlockEntityType.Builder.create(GameConsoleBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{PreAlpha1Blocks.GAME_CONSOLE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<AssemblyMachineToolBlockEntity> ASSEMBLY_MACHINE_TOOL = net.minecraft.block.entity.BlockEntityType.Builder.create(AssemblyMachineToolBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{PreAlpha1Blocks.ASSEMBLY_MACHINE_TOOL}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<AssemblerBlockEntity> ASSEMBLER = net.minecraft.block.entity.BlockEntityType.Builder.create(AssemblerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{PreAlpha1Blocks.ASSEMBLER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<TransistorBlockEntity> TRANSISTOR = net.minecraft.block.entity.BlockEntityType.Builder.create(TransistorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{PreAlpha1Blocks.TRANSISTOR}).build(null);

    public static void register() {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("pa1x_drive_shaft"), DRIVE_SHAFT);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("pa1x_step_recorder"), STEP_RECORDER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("pa1x_camera"), CAMERA);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("pa1x_mid_case"), MID_CASE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("pa1x_game_console"), GAME_CONSOLE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("pa1x_assembly_machine_tool"), ASSEMBLY_MACHINE_TOOL);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("pa1x_assembler"), ASSEMBLER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("pa1x_transistor"), TRANSISTOR);
    }

    private PreAlpha1BlockEntities() {
    }
}

