package com.owner.techdemo.a6semiconductor;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a6semiconductor.entity.A6WorkBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.CoolingManifoldBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.DieTesterBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.FabProcessBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.HpcRackBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.LithographyBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.PackagerBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 6 — 7 类方块实体类型（覆盖 12 个功能方块）。 */
public final class A6BlockEntities {

    public static final BlockEntityType<LithographyBlockEntity> LITHOGRAPHY =
            BlockEntityType.Builder.create(LithographyBlockEntity::new, A6Blocks.LITHOGRAPHY).build(null);
    public static final BlockEntityType<FabProcessBlockEntity> PROCESS =
            BlockEntityType.Builder.create(
                    (p, s) -> new FabProcessBlockEntity(p, s, A6Blocks.processKind(s.getBlock())),
                    A6Blocks.WAFER_FURNACE, A6Blocks.ETCHER, A6Blocks.DEPOSITION, A6Blocks.CMP).build(null);
    public static final BlockEntityType<DieTesterBlockEntity> TESTER =
            BlockEntityType.Builder.create(DieTesterBlockEntity::new, A6Blocks.DIE_TESTER).build(null);
    public static final BlockEntityType<PackagerBlockEntity> PACKAGER =
            BlockEntityType.Builder.create(PackagerBlockEntity::new, A6Blocks.CHIP_PACKAGER).build(null);
    public static final BlockEntityType<HpcRackBlockEntity> HPC_RACK =
            BlockEntityType.Builder.create(HpcRackBlockEntity::new, A6Blocks.HPC_RACK).build(null);
    public static final BlockEntityType<CoolingManifoldBlockEntity> COOLING =
            BlockEntityType.Builder.create(CoolingManifoldBlockEntity::new, A6Blocks.COOLING_MANIFOLD).build(null);
    public static final BlockEntityType<A6WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new A6WorkBlockEntity(p, s, A6Blocks.workKind(s.getBlock())),
                    A6Blocks.CLEANROOM, A6Blocks.NETWORK_FABRIC, A6Blocks.EDA_TERMINAL).build(null);

    public static void register() {
        reg("a6s_lithography", LITHOGRAPHY);
        reg("a6s_process", PROCESS);
        reg("a6s_tester", TESTER);
        reg("a6s_packager", PACKAGER);
        reg("a6s_hpc_rack", HPC_RACK);
        reg("a6s_cooling", COOLING);
        reg("a6s_work", WORK);
    }

    private static <T extends BlockEntity> void reg(String id, BlockEntityType<T> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private A6BlockEntities() {}
}
