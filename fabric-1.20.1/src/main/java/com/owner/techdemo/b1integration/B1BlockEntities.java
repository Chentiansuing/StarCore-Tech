package com.owner.techdemo.b1integration;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.b1integration.entity.B1WorkBlockEntity;
import com.owner.techdemo.b1integration.entity.ClusterSchedulerBlockEntity;
import com.owner.techdemo.b1integration.entity.MesConsoleBlockEntity;
import com.owner.techdemo.b1integration.entity.ThermalLoopBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Beta 1 — 4 类方块实体类型（覆盖 12 个功能方块）。 */
public final class B1BlockEntities {

    public static final BlockEntityType<B1WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new B1WorkBlockEntity(p, s, B1Blocks.workKind(s.getBlock())),
                    B1Blocks.OHT_HOIST, B1Blocks.AGV_DOCK, B1Blocks.ROBOTIC_ARM, B1Blocks.CNC_MACHINE,
                    B1Blocks.VISION_QC, B1Blocks.ASRS_RACK, B1Blocks.ENERGY_ROUTER, B1Blocks.INDUSTRIAL_GATEWAY)
                    .build(null);
    public static final BlockEntityType<MesConsoleBlockEntity> MES =
            BlockEntityType.Builder.create(MesConsoleBlockEntity::new, B1Blocks.MES_CONSOLE).build(null);
    public static final BlockEntityType<ClusterSchedulerBlockEntity> SCHED =
            BlockEntityType.Builder.create(ClusterSchedulerBlockEntity::new, B1Blocks.CLUSTER_SCHEDULER).build(null);
    public static final BlockEntityType<ThermalLoopBlockEntity> LOOP =
            BlockEntityType.Builder.create(
                    (p, s) -> new ThermalLoopBlockEntity(p, s, B1Blocks.loopKind(s.getBlock())),
                    B1Blocks.CDU_UNIT, B1Blocks.HEAT_RECOVERY).build(null);

    public static void register() {
        reg("b1i_work", WORK);
        reg("b1i_mes", MES);
        reg("b1i_sched", SCHED);
        reg("b1i_loop", LOOP);
    }

    private static <T extends BlockEntity> void reg(String id, BlockEntityType<T> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private B1BlockEntities() {}
}
