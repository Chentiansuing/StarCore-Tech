package com.owner.techdemo.p20b;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p20b.entity.P20bLocomotiveEntity;
import com.owner.techdemo.p20b.entity.P20bWagonEntity;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.ActionResult;

/** 2.0 原型 2 — 真实实体类型注册与实体右键交互。 */
public final class P20bEntities {

    public static void register() {
        Registry.register(Registries.ENTITY_TYPE, TechDemo.id("p20b_loco"), P20bLocomotiveEntity.TYPE);
        Registry.register(Registries.ENTITY_TYPE, TechDemo.id("p20b_wagon"), P20bWagonEntity.TYPE);

        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            if (entity instanceof P20bLocomotiveEntity lo) {
                lo.interact(player, player.isSneaking());
                return ActionResult.SUCCESS;
            }
            if (entity instanceof P20bWagonEntity w) {
                w.interact(player, player.isSneaking());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private P20bEntities() {}
}
