package com.owner.techdemo.a4space;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a4space.entity.RocketEntity;
import com.owner.techdemo.a4space.entity.SatelliteEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 4 — 火箭与卫星实体类型注册。 */
public final class A4Entities {

    public static final EntityType<RocketEntity> ROCKET_TYPE = EntityType.Builder
            .create(RocketEntity::new, SpawnGroup.MISC)
            .setDimensions(1.6F, 4.2F)
            .maxTrackingRange(16)
            .trackingTickInterval(2)
            .build("a4s_rocket");

    public static final EntityType<SatelliteEntity> SATELLITE_TYPE = EntityType.Builder
            .create(SatelliteEntity::new, SpawnGroup.MISC)
            .setDimensions(1.8F, 1.8F)
            .maxTrackingRange(16)
            .trackingTickInterval(2)
            .build("a4s_satellite");

    public static void register() {
        Registry.register(Registries.ENTITY_TYPE, TechDemo.id("a4s_rocket"), ROCKET_TYPE);
        Registry.register(Registries.ENTITY_TYPE, TechDemo.id("a4s_satellite"), SATELLITE_TYPE);
    }

    private A4Entities() {}
}
