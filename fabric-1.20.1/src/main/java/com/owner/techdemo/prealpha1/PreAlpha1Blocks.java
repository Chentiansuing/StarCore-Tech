/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item.Settings
 *  net.minecraft.block.Block
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.BlockState
 *  net.minecraft.util.Identifier
 *  net.minecraft.block.MapColor
 *  net.minecraft.block.AbstractBlock.Settings
 *  net.minecraft.block.entity.BlockEntityTicker
 *  net.minecraft.registry.Registries
 *  org.jetbrains.annotations.Nullable
 */
package com.owner.techdemo.prealpha1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import com.owner.techdemo.prealpha1.entity.AssemblerBlockEntity;
import com.owner.techdemo.prealpha1.entity.AssemblyMachineToolBlockEntity;
import com.owner.techdemo.prealpha1.entity.CameraBlockEntity;
import com.owner.techdemo.prealpha1.entity.DriveShaftBlockEntity;
import com.owner.techdemo.prealpha1.entity.GameConsoleBlockEntity;
import com.owner.techdemo.prealpha1.entity.MidCaseBlockEntity;
import com.owner.techdemo.prealpha1.entity.StepRecorderBlockEntity;
import com.owner.techdemo.prealpha1.entity.TransistorBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.block.MapColor;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

public final class PreAlpha1Blocks {
    public static final net.minecraft.block.Block DRIVE_SHAFT = new DriveShaftBlock();
    public static final net.minecraft.block.Block STEP_RECORDER = new StepRecorderBlock();
    public static final net.minecraft.block.Block CAMERA = new CameraBlock();
    public static final net.minecraft.block.Block MID_CASE = new MidCaseBlock();
    public static final net.minecraft.block.Block GAME_CONSOLE = new GameConsoleBlock();
    public static final net.minecraft.block.Block ASSEMBLY_MACHINE_TOOL = new AssemblyMachineToolBlock();
    public static final net.minecraft.block.Block ASSEMBLER = new AssemblerBlock();
    public static final net.minecraft.block.Block TRANSISTOR = new TransistorBlock();
    public static final net.minecraft.block.Block TRANSISTOR_ARRAY = PreAlpha1Blocks.simple(5.0f, net.minecraft.block.MapColor.GREEN);
    public static final net.minecraft.block.Block OPTICAL_DISC = PreAlpha1Blocks.simple(4.0f, net.minecraft.block.MapColor.LIGHT_BLUE);
    public static final net.minecraft.block.Block SERVO_GEAR = PreAlpha1Blocks.simple(6.0f, net.minecraft.block.MapColor.GRAY);
    public static final net.minecraft.block.Block PRECISION_CIRCUIT = PreAlpha1Blocks.simple(7.0f, net.minecraft.block.MapColor.CYAN);
    public static final net.minecraft.block.Block LENS_PACK = PreAlpha1Blocks.simple(5.0f, net.minecraft.block.MapColor.BLUE);

    private static net.minecraft.block.Block simple(float h, net.minecraft.block.MapColor c) {
        return new net.minecraft.block.Block((net.minecraft.block.AbstractBlock.Settings)FabricBlockSettings.create().hardness(h).resistance(h * 2.0f).mapColor(c));
    }

    public static void register() {
        PreAlpha1Blocks.reg("pa1x_drive_shaft", DRIVE_SHAFT);
        PreAlpha1Blocks.reg("pa1x_step_recorder", STEP_RECORDER);
        PreAlpha1Blocks.reg("pa1x_camera", CAMERA);
        PreAlpha1Blocks.reg("pa1x_mid_case", MID_CASE);
        PreAlpha1Blocks.reg("pa1x_game_console", GAME_CONSOLE);
        PreAlpha1Blocks.reg("pa1x_assembly_machine_tool", ASSEMBLY_MACHINE_TOOL);
        PreAlpha1Blocks.reg("pa1x_assembler", ASSEMBLER);
        PreAlpha1Blocks.reg("pa1x_transistor", TRANSISTOR);
        PreAlpha1Blocks.reg("pa1x_transistor_array", TRANSISTOR_ARRAY);
        PreAlpha1Blocks.reg("pa1x_optical_disc", OPTICAL_DISC);
        PreAlpha1Blocks.reg("pa1x_servo_gear", SERVO_GEAR);
        PreAlpha1Blocks.reg("pa1x_precision_circuit", PRECISION_CIRCUIT);
        PreAlpha1Blocks.reg("pa1x_lens_pack", LENS_PACK);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private PreAlpha1Blocks() {
    }

    public static final class DriveShaftBlock
    extends MachineBlock<DriveShaftBlockEntity> {
        public DriveShaftBlock() {
            super(FabricBlockSettings.create().hardness(5.0f).luminance(3).mapColor(net.minecraft.block.MapColor.IRON_GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DriveShaftBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DriveShaftBlockEntity> getBlockEntityType() {
            return PreAlpha1BlockEntities.DRIVE_SHAFT;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DriveShaftBlockEntity> getServerTicker() {
            return DriveShaftBlockEntity::tick;
        }
    }

    public static final class StepRecorderBlock
    extends MachineBlock<StepRecorderBlockEntity> {
        public StepRecorderBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(5).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new StepRecorderBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<StepRecorderBlockEntity> getBlockEntityType() {
            return PreAlpha1BlockEntities.STEP_RECORDER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<StepRecorderBlockEntity> getServerTicker() {
            return StepRecorderBlockEntity::tick;
        }
    }

    public static final class CameraBlock
    extends MachineBlock<CameraBlockEntity> {
        public CameraBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(6).mapColor(net.minecraft.block.MapColor.GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new CameraBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<CameraBlockEntity> getBlockEntityType() {
            return PreAlpha1BlockEntities.CAMERA;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<CameraBlockEntity> getServerTicker() {
            return CameraBlockEntity::tick;
        }
    }

    public static final class MidCaseBlock
    extends MachineBlock<MidCaseBlockEntity> {
        public MidCaseBlock() {
            super(FabricBlockSettings.create().hardness(6.0f).luminance(4).mapColor(net.minecraft.block.MapColor.BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new MidCaseBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<MidCaseBlockEntity> getBlockEntityType() {
            return PreAlpha1BlockEntities.MID_CASE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<MidCaseBlockEntity> getServerTicker() {
            return MidCaseBlockEntity::tick;
        }
    }

    public static final class GameConsoleBlock
    extends MachineBlock<GameConsoleBlockEntity> {
        public GameConsoleBlock() {
            super(FabricBlockSettings.create().hardness(5.0f).luminance(9).mapColor(net.minecraft.block.MapColor.MAGENTA));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GameConsoleBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GameConsoleBlockEntity> getBlockEntityType() {
            return PreAlpha1BlockEntities.GAME_CONSOLE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GameConsoleBlockEntity> getServerTicker() {
            return GameConsoleBlockEntity::tick;
        }
    }

    public static final class AssemblyMachineToolBlock
    extends MachineBlock<AssemblyMachineToolBlockEntity> {
        public AssemblyMachineToolBlock() {
            super(FabricBlockSettings.create().hardness(7.0f).luminance(7).mapColor(net.minecraft.block.MapColor.ORANGE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new AssemblyMachineToolBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<AssemblyMachineToolBlockEntity> getBlockEntityType() {
            return PreAlpha1BlockEntities.ASSEMBLY_MACHINE_TOOL;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<AssemblyMachineToolBlockEntity> getServerTicker() {
            return AssemblyMachineToolBlockEntity::tick;
        }
    }

    public static final class AssemblerBlock
    extends MachineBlock<AssemblerBlockEntity> {
        public AssemblerBlock() {
            super(FabricBlockSettings.create().hardness(8.0f).luminance(8).mapColor(net.minecraft.block.MapColor.CYAN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new AssemblerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<AssemblerBlockEntity> getBlockEntityType() {
            return PreAlpha1BlockEntities.ASSEMBLER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<AssemblerBlockEntity> getServerTicker() {
            return AssemblerBlockEntity::tick;
        }
    }

    public static final class TransistorBlock
    extends MachineBlock<TransistorBlockEntity> {
        public TransistorBlock() {
            super(FabricBlockSettings.create().hardness(2.0f).luminance(4).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new TransistorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<TransistorBlockEntity> getBlockEntityType() {
            return PreAlpha1BlockEntities.TRANSISTOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<TransistorBlockEntity> getServerTicker() {
            return TransistorBlockEntity::tick;
        }
    }
}

