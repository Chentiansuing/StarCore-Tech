package com.owner.techdemo.alpha3;

import com.owner.techdemo.alpha3.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.HashMap;
import java.util.Map;

/** Alpha 3 方块实体注册（组合机械 + 工具方块 + 轨道） */
public final class Alpha3BlockEntities {

    public static final Map<String, BlockEntityType<ComboMachineBlockEntity>> MACHINE_TYPE_MAP = new HashMap<>();
    public static final Map<String, BlockEntityType<UtilityBlockEntity>> UTILITY_TYPE_MAP = new HashMap<>();

    private static BlockEntityType<ComboMachineBlockEntity> machineRef(String kind) {
        return MACHINE_TYPE_MAP.get(kind);
    }
    private static BlockEntityType<UtilityBlockEntity> utilityRef(String kind) {
        return UTILITY_TYPE_MAP.get(kind);
    }

    public static final BlockEntityType<ComboMachineBlockEntity> AUTO_WORKBENCH = machine("auto_workbench");
    public static final BlockEntityType<ComboMachineBlockEntity> AUTO_FURNACE = machine("combo_furnace");
    public static final BlockEntityType<ComboMachineBlockEntity> PULVERIZER = machine("pulverizer");
    public static final BlockEntityType<ComboMachineBlockEntity> COMPRESSOR = machine("compressor");
    public static final BlockEntityType<ComboMachineBlockEntity> ASSEMBLER = machine("assembler");
    public static final BlockEntityType<ComboMachineBlockEntity> SMELTER = machine("smelter");
    public static final BlockEntityType<ComboMachineBlockEntity> CRAFTER = machine("crafter");
    public static final BlockEntityType<ComboMachineBlockEntity> RECYCLER = machine("recycler");
    public static final BlockEntityType<ComboMachineBlockEntity> PRESSER = machine("presser");
    public static final BlockEntityType<ComboMachineBlockEntity> CUTTER = machine("cutter");
    public static final BlockEntityType<ComboMachineBlockEntity> MIXER = machine("mixer");
    public static final BlockEntityType<ComboMachineBlockEntity> SEPARATOR = machine("separator");

    public static final BlockEntityType<UtilityBlockEntity> TRASH = utility("trash");
    public static final BlockEntityType<UtilityBlockEntity> COLLECTOR = utility("collector");
    public static final BlockEntityType<UtilityBlockEntity> MAGNET = utility("magnet");
    public static final BlockEntityType<UtilityBlockEntity> TIMER = utility("timer");
    public static final BlockEntityType<UtilityBlockEntity> COUNTER = utility("counter");

    public static final BlockEntityType<Alpha3Blocks.RailBE> RAIL =
            BlockEntityType.Builder.create(Alpha3Blocks.RailBE::new,
                    Alpha3Blocks.POWERED_RAIL, Alpha3Blocks.DETECTOR_RAIL,
                    Alpha3Blocks.BOOSTER_RAIL, Alpha3Blocks.CART_LOADER,
                    Alpha3Blocks.CART_UNLOADER).build(null);

    private static BlockEntityType<ComboMachineBlockEntity> machine(String kind) {
        net.minecraft.block.Block block = Alpha3Blocks.MACHINE_BLOCKS.get(kind);
        return BlockEntityType.Builder.create((p,s) -> new ComboMachineBlockEntity(p,s,kind,machineRef(kind)), block).build(null);
    }
    private static BlockEntityType<UtilityBlockEntity> utility(String kind) {
        net.minecraft.block.Block block = Alpha3Blocks.UTILITY_BLOCKS.get(kind);
        return BlockEntityType.Builder.create((p,s) -> new UtilityBlockEntity(p,s,kind,utilityRef(kind)), block).build(null);
    }

    public static void register() {
        MACHINE_TYPE_MAP.put("auto_workbench",AUTO_WORKBENCH); MACHINE_TYPE_MAP.put("combo_furnace",AUTO_FURNACE);
        MACHINE_TYPE_MAP.put("pulverizer",PULVERIZER); MACHINE_TYPE_MAP.put("compressor",COMPRESSOR);
        MACHINE_TYPE_MAP.put("assembler",ASSEMBLER); MACHINE_TYPE_MAP.put("smelter",SMELTER);
        MACHINE_TYPE_MAP.put("crafter",CRAFTER); MACHINE_TYPE_MAP.put("recycler",RECYCLER);
        MACHINE_TYPE_MAP.put("presser",PRESSER); MACHINE_TYPE_MAP.put("cutter",CUTTER);
        MACHINE_TYPE_MAP.put("mixer",MIXER); MACHINE_TYPE_MAP.put("separator",SEPARATOR);
        UTILITY_TYPE_MAP.put("trash",TRASH); UTILITY_TYPE_MAP.put("collector",COLLECTOR);
        UTILITY_TYPE_MAP.put("magnet",MAGNET); UTILITY_TYPE_MAP.put("timer",TIMER); UTILITY_TYPE_MAP.put("counter",COUNTER);
        reg("auto_workbench",AUTO_WORKBENCH); reg("combo_furnace",AUTO_FURNACE);
        reg("pulverizer",PULVERIZER); reg("compressor",COMPRESSOR); reg("assembler",ASSEMBLER);
        reg("smelter",SMELTER); reg("crafter",CRAFTER); reg("recycler",RECYCLER);
        reg("presser",PRESSER); reg("cutter",CUTTER); reg("mixer",MIXER); reg("separator",SEPARATOR);
        reg("trash",TRASH); reg("collector",COLLECTOR); reg("magnet",MAGNET);
        reg("timer",TIMER); reg("counter",COUNTER); reg("rail",RAIL);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Alpha3BlockEntities() {}
}
