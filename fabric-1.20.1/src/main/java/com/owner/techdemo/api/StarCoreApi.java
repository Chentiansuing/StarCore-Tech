package com.owner.techdemo.api;

import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * StarCore Comprehensive — public developer API (Dev 1.0, build 221a).
 *
 * This is the stable entry point for OTHER mods that want to integrate with
 * StarCore Comprehensive. Everything here is intentionally small, dependency-free and
 * uses only vanilla Minecraft types, so addons never need to touch internals.
 *
 * Usage from another mod:
 *   StarCoreApi.energy().insert(world, pos, 1000, false);
 *   StarCoreApi.machines().isMachine(world, pos);
 *   StarCoreApi.registry().block("my_addon_block");
 *
 * @since 1.2.0-dev1 (build 221a)
 */
public final class StarCoreApi {

    /** API version. Bumped on any breaking change. */
    public static final int API_VERSION = 1;
    public static final String MOD_ID = "starcoretech";

    private static final EnergyBridge ENERGY = new EnergyBridge();
    private static final MachineBridge MACHINES = new MachineBridge();
    private static final RegistryBridge REGISTRY = new RegistryBridge();

    /** Energy insert/extract/query on any StarCore machine's EnergyStorage. */
    public static EnergyBridge energy() { return ENERGY; }

    /** Machine discovery & status queries (non-invasive, read-only). */
    public static MachineBridge machines() { return MACHINES; }

    /** Helpers for addon registration (ids namespaced to the caller). */
    public static RegistryBridge registry() { return REGISTRY; }

    /** Build a StarCore namespaced id. */
    public static Identifier id(String path) { return new Identifier(MOD_ID, path); }

    /** True if the stack/world object belongs to StarCore Comprehensive by id namespace. */
    public static boolean isStarCore(Identifier id) {
        return id != null && MOD_ID.equals(id.getNamespace());
    }

    private StarCoreApi() {}
}
