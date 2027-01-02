package com.owner.techdemo.api;

import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Read-only machine discovery / classification for addons.
 * Lets other mods detect StarCore machines without hardcoding block classes.
 *
 * @since 1.2.0-dev1 (build 221a)
 */
public final class MachineBridge {

    /** True if the block at pos belongs to StarCore Comprehensive (by registry namespace). */
    public boolean isStarCoreBlock(World world, BlockPos pos) {
        if (world == null || pos == null) return false;
        Block b = world.getBlockState(pos).getBlock();
        return StarCoreApi.isStarCore(Registries.BLOCK.getId(b));
    }

    /** True if the block entity at pos is a StarCore machine. */
    public boolean isMachine(World world, BlockPos pos) {
        if (world == null || pos == null) return false;
        BlockEntity be = world.getBlockEntity(pos);
        return be != null && StarCoreApi.isStarCore(Registries.BLOCK_ENTITY_TYPE.getId(be.getType()));
    }

    /** Returns the StarCore block id at pos, or null if not a StarCore block. */
    public Identifier blockId(World world, BlockPos pos) {
        if (!isStarCoreBlock(world, pos)) return null;
        return Registries.BLOCK.getId(world.getBlockState(pos).getBlock());
    }

    /** Human-readable short status of a machine (pos, type id) — handy for debug HUDs. */
    public String describe(World world, BlockPos pos) {
        if (!isMachine(world, pos)) return "not a StarCore machine";
        BlockEntity be = world.getBlockEntity(pos);
        return Registries.BLOCK_ENTITY_TYPE.getId(be.getType()).getPath()
                + " @ " + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    MachineBridge() {}
}
