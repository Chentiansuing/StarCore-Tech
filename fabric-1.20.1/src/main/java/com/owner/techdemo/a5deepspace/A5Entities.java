package com.owner.techdemo.a5deepspace;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a5deepspace.entity.DeepSpaceProbeEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 5 — 深空探测器实体类型注册。 */
public final class A5Entities {

    public static final EntityType<DeepSpaceProbeEntity> PROBE_TYPE = EntityType.Builder
            .create(DeepSpaceProbeEntity::new, SpawnGroup.MISC)
            .setDimensions(1.6F, 1.6F)
            .maxTrackingRange(16)
            .trackingTickInterval(2)
            .build("a5d_probe");

    public static void register() {
        Registry.register(Registries.ENTITY_TYPE, TechDemo.id("a5d_probe"), PROBE_TYPE);
    }

    private A5Entities() {}
}
