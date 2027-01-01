package com.owner.techdemo.pr2industry;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr2industry.entity.Pr2WorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prerelease 2 — 36 工位共用一类 BlockEntityType。 */
public final class Pr2BlockEntities {

    public static final BlockEntityType<Pr2WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new Pr2WorkBlockEntity(p, s, Pr2Blocks.kindOf(s.getBlock())),
                    Pr2Blocks.ROCK_DRILL, Pr2Blocks.BUCKET_EXCAVATOR, Pr2Blocks.JAW_CRUSHER,
                    Pr2Blocks.CONE_CRUSHER, Pr2Blocks.VIBRATING_SCREEN, Pr2Blocks.MAGNETIC_SEPARATOR,
                    Pr2Blocks.FLOTATION_CELL, Pr2Blocks.ORE_WASHER, Pr2Blocks.BELT_CONVEYOR,
                    Pr2Blocks.STACK_RECLAIMER, Pr2Blocks.ORE_SILO, Pr2Blocks.DUST_COLLECTOR,
                    Pr2Blocks.BLAST_FURNACE, Pr2Blocks.HOT_BLAST_STOVE,
                    Pr2Blocks.BASIC_OXYGEN_FURNACE, Pr2Blocks.CONTINUOUS_CASTER,
                    Pr2Blocks.SLAB_REHEAT_FURNACE, Pr2Blocks.ROUGHING_MILL,
                    Pr2Blocks.FINISHING_MILL, Pr2Blocks.COIL_REEL, Pr2Blocks.ANNEALING_FURNACE,
                    Pr2Blocks.QUENCH_TANK, Pr2Blocks.TEMPER_FURNACE, Pr2Blocks.HARDNESS_TESTER,
                    Pr2Blocks.CONCRETE_MIXER, Pr2Blocks.PRECAST_MOLD, Pr2Blocks.STEEL_COLUMN,
                    Pr2Blocks.STEEL_TRUSS, Pr2Blocks.OVERHEAD_CRANE, Pr2Blocks.GANTRY_CRANE,
                    Pr2Blocks.FORKLIFT, Pr2Blocks.RAIL_LOADER, Pr2Blocks.WEIGHBRIDGE,
                    Pr2Blocks.PALLET_RACK, Pr2Blocks.CABLE_TRAY, Pr2Blocks.FIRE_SUPPRESSION)
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pr2_work"), WORK);
    }

    private Pr2BlockEntities() {}
}
