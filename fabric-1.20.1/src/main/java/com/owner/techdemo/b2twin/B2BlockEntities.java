package com.owner.techdemo.b2twin;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.b2twin.entity.B2TwinBlockEntity;
import com.owner.techdemo.b2twin.entity.B2WorkBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Beta 2 — 2 类方块实体类型（覆盖 12 个功能方块）。 */
public final class B2BlockEntities {

    public static final BlockEntityType<B2WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new B2WorkBlockEntity(p, s, B2Blocks.workKind(s.getBlock())),
                    B2Blocks.VIBRATION_SENSOR, B2Blocks.THERMAL_CAMERA, B2Blocks.FFT_ANALYZER,
                    B2Blocks.ULTRASONIC_PROBE, B2Blocks.OIL_ANALYZER, B2Blocks.PID_CONTROLLER,
                    B2Blocks.SPARES_CRANE, B2Blocks.BATCH_TRACER, B2Blocks.SPC_STATION,
                    B2Blocks.OPCUA_GATEWAY).build(null);
    public static final BlockEntityType<B2TwinBlockEntity> TWIN =
            BlockEntityType.Builder.create(
                    (p, s) -> new B2TwinBlockEntity(p, s, B2Blocks.twinKind(s.getBlock())),
                    B2Blocks.TWIN_SERVER, B2Blocks.PREDICTIVE_SCHEDULER).build(null);

    public static void register() {
        reg("b2t_work", WORK);
        reg("b2t_twin", TWIN);
    }

    private static <T extends BlockEntity> void reg(String id, BlockEntityType<T> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private B2BlockEntities() {}
}
