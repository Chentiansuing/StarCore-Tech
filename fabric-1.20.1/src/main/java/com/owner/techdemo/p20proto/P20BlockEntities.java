package com.owner.techdemo.p20proto;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p20proto.entity.P20WorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 2.0 原型 1 — 20 工位共用一类 BlockEntityType。 */
public final class P20BlockEntities {

    public static final BlockEntityType<P20WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new P20WorkBlockEntity(p, s, P20Blocks.kindOf(s.getBlock())),
                    P20Blocks.DIESEL_LOCO,
                    P20Blocks.ELECTRIC_LOCO,
                    P20Blocks.MINING_TRUCK,
                    P20Blocks.FLATCAR,
                    P20Blocks.CONTAINER,
                    P20Blocks.RAIL_TRACK,
                    P20Blocks.RAIL_SWITCH,
                    P20Blocks.RAIL_SIGNAL,
                    P20Blocks.LEVEL_CROSSING,
                    P20Blocks.TURNTABLE,
                    P20Blocks.COAL_TENDER,
                    P20Blocks.FUELING_STATION,
                    P20Blocks.WEIGHBRIDGE,
                    P20Blocks.LOADING_HOPPER,
                    P20Blocks.UNLOADER,
                    P20Blocks.DISPATCH_TOWER,
                    P20Blocks.MILESTONE,
                    P20Blocks.SLEEPER,
                    P20Blocks.MAINTENANCE_BAY,
                    P20Blocks.BRAKE_TEST_BENCH)
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("p20_work"), WORK);
    }

    private P20BlockEntities() {}
}
