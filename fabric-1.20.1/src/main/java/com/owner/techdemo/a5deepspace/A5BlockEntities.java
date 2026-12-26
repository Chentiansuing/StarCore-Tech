package com.owner.techdemo.a5deepspace;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a5deepspace.entity.A5WorkBlockEntity;
import com.owner.techdemo.a5deepspace.entity.DeepSpaceArrayBlockEntity;
import com.owner.techdemo.a5deepspace.entity.ElevatorAnchorBlockEntity;
import com.owner.techdemo.a5deepspace.entity.FusionReactorBlockEntity;
import com.owner.techdemo.a5deepspace.entity.IsotopeSeparatorBlockEntity;
import com.owner.techdemo.a5deepspace.entity.LifeSupportBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 5 — 6 类方块实体类型（覆盖 10 个功能方块）。 */
public final class A5BlockEntities {

    public static final BlockEntityType<FusionReactorBlockEntity> FUSION_REACTOR =
            BlockEntityType.Builder.create(FusionReactorBlockEntity::new, A5Blocks.FUSION_REACTOR).build(null);
    public static final BlockEntityType<IsotopeSeparatorBlockEntity> ISOTOPE_SEPARATOR =
            BlockEntityType.Builder.create(IsotopeSeparatorBlockEntity::new, A5Blocks.ISOTOPE_SEPARATOR).build(null);
    public static final BlockEntityType<LifeSupportBlockEntity> LIFE_SUPPORT =
            BlockEntityType.Builder.create(LifeSupportBlockEntity::new, A5Blocks.LIFE_SUPPORT).build(null);
    public static final BlockEntityType<DeepSpaceArrayBlockEntity> DEEP_SPACE_ARRAY =
            BlockEntityType.Builder.create(DeepSpaceArrayBlockEntity::new, A5Blocks.DEEP_SPACE_ARRAY).build(null);
    public static final BlockEntityType<ElevatorAnchorBlockEntity> ELEVATOR_ANCHOR =
            BlockEntityType.Builder.create(ElevatorAnchorBlockEntity::new, A5Blocks.ELEVATOR_ANCHOR).build(null);
    public static final BlockEntityType<A5WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new A5WorkBlockEntity(p, s, A5Blocks.workKind(s.getBlock())),
                    A5Blocks.ORBITAL_SHIPYARD, A5Blocks.PROBE_ASSEMBLER,
                    A5Blocks.STATION_CORE, A5Blocks.ASTEROID_DOCK, A5Blocks.MISSION_CONSOLE).build(null);

    public static void register() {
        reg("a5d_fusion_reactor", FUSION_REACTOR);
        reg("a5d_isotope_separator", ISOTOPE_SEPARATOR);
        reg("a5d_life_support", LIFE_SUPPORT);
        reg("a5d_deep_space_array", DEEP_SPACE_ARRAY);
        reg("a5d_elevator_anchor", ELEVATOR_ANCHOR);
        reg("a5d_work", WORK);
    }

    private static <T extends BlockEntity> void reg(String id, BlockEntityType<T> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private A5BlockEntities() {}
}
