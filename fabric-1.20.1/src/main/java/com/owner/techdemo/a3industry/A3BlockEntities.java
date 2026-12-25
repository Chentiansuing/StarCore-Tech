package com.owner.techdemo.a3industry;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a3industry.entity.AssemblyBlockEntity;
import com.owner.techdemo.a3industry.entity.DynoBlockEntity;
import com.owner.techdemo.a3industry.entity.ResearchRigBlockEntity;
import com.owner.techdemo.a3industry.entity.TorqueShaftBlockEntity;
import com.owner.techdemo.a3industry.entity.UnitGaugeBlockEntity;
import com.owner.techdemo.a3industry.entity.UtilityBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 3 — 6 类方块实体类型（覆盖 14 个方块）。 */
public final class A3BlockEntities {

    public static final BlockEntityType<AssemblyBlockEntity> ASSEMBLY =
            BlockEntityType.Builder.create(
                    (p, s) -> new AssemblyBlockEntity(p, s, assemblyKind(s.getBlock())),
                    A3Blocks.FRAME_ASSEMBLER, A3Blocks.POWERTRAIN_ASSEMBLER,
                    A3Blocks.AVIONICS_ASSEMBLER, A3Blocks.FINAL_DOCK).build(null);

    public static final BlockEntityType<ResearchRigBlockEntity> RESEARCH_RIG =
            BlockEntityType.Builder.create(ResearchRigBlockEntity::new, A3Blocks.RESEARCH_RIG).build(null);

    public static final BlockEntityType<UtilityBlockEntity> UTILITY =
            BlockEntityType.Builder.create(
                    (p, s) -> new UtilityBlockEntity(p, s, utilityKind(s.getBlock())),
                    A3Blocks.AUTO_MINER, A3Blocks.AUTO_HARVESTER, A3Blocks.SORTER,
                    A3Blocks.COMPRESSOR, A3Blocks.CENTRIFUGE, A3Blocks.VEHICLE_CHARGER).build(null);

    public static final BlockEntityType<TorqueShaftBlockEntity> TORQUE_SHAFT =
            BlockEntityType.Builder.create(TorqueShaftBlockEntity::new, A3Blocks.TORQUE_SHAFT).build(null);

    public static final BlockEntityType<DynoBlockEntity> DYNO =
            BlockEntityType.Builder.create(DynoBlockEntity::new, A3Blocks.DYNO).build(null);

    public static final BlockEntityType<UnitGaugeBlockEntity> UNIT_GAUGE =
            BlockEntityType.Builder.create(UnitGaugeBlockEntity::new, A3Blocks.UNIT_GAUGE).build(null);

    public static void register() {
        reg("a3i_assembly", ASSEMBLY);
        reg("a3i_research_rig", RESEARCH_RIG);
        reg("a3i_utility", UTILITY);
        reg("a3i_torque_shaft", TORQUE_SHAFT);
        reg("a3i_dyno", DYNO);
        reg("a3i_unit_gauge", UNIT_GAUGE);
    }

    private static int assemblyKind(Block b) {
        if (b == A3Blocks.POWERTRAIN_ASSEMBLER) return 1;
        if (b == A3Blocks.AVIONICS_ASSEMBLER) return 2;
        if (b == A3Blocks.FINAL_DOCK) return 3;
        return 0;
    }

    private static int utilityKind(Block b) {
        if (b == A3Blocks.AUTO_HARVESTER) return UtilityBlockEntity.HARVESTER;
        if (b == A3Blocks.SORTER) return UtilityBlockEntity.SORTER;
        if (b == A3Blocks.COMPRESSOR) return UtilityBlockEntity.COMPRESSOR;
        if (b == A3Blocks.CENTRIFUGE) return UtilityBlockEntity.CENTRIFUGE;
        if (b == A3Blocks.VEHICLE_CHARGER) return UtilityBlockEntity.CHARGER;
        return UtilityBlockEntity.MINER;
    }

    private static <T extends net.minecraft.block.entity.BlockEntity> void reg(String id, BlockEntityType<T> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private A3BlockEntities() {}
}
