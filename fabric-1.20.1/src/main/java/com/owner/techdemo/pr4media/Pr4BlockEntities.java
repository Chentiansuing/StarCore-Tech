package com.owner.techdemo.pr4media;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr4media.entity.Pr4WorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prerelease 4 — 64 工位共用一类 BlockEntityType，并带 7 态运行状态。 */
public final class Pr4BlockEntities {

    public static final BlockEntityType<Pr4WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, st) -> new Pr4WorkBlockEntity(p, st, Pr4Blocks.kindOf(st.getBlock())),
                    Pr4Blocks.PHOTO_CAMERA,
                    Pr4Blocks.PHOTO_STUDIO,
                    Pr4Blocks.PHOTO_DEVELOPER,
                    Pr4Blocks.PHOTO_FRAME,
                    Pr4Blocks.PHOTO_ALBUM,
                    Pr4Blocks.PHOTO_WALL,
                    Pr4Blocks.SLIDE_PROJECTOR,
                    Pr4Blocks.PRINTING_PRESS,
                    Pr4Blocks.PHOTO_SCANNER,
                    Pr4Blocks.PHOTO_LABELER,
                    Pr4Blocks.OPTICAL_BENCH,
                    Pr4Blocks.LENS_GRINDER,
                    Pr4Blocks.LIGHT_METER,
                    Pr4Blocks.GALLERY_DISPLAY,
                    Pr4Blocks.DISC_BURNER,
                    Pr4Blocks.DISC_READER,
                    Pr4Blocks.DISC_DUPLICATOR,
                    Pr4Blocks.DISC_ARCHIVE,
                    Pr4Blocks.DISC_LABELER,
                    Pr4Blocks.DISC_RESURFACER,
                    Pr4Blocks.LASER_PICKUP,
                    Pr4Blocks.OPTICAL_DRIVE_RACK,
                    Pr4Blocks.DATA_VERIFIER,
                    Pr4Blocks.ARCHIVE_SERVER,
                    Pr4Blocks.FORMULA_CALCULATOR,
                    Pr4Blocks.FORMULA_KEYPAD,
                    Pr4Blocks.FORMULA_DISPLAY,
                    Pr4Blocks.UNIT_CONVERTER,
                    Pr4Blocks.CONSTANT_TABLE,
                    Pr4Blocks.FORMULA_PRINTER,
                    Pr4Blocks.ORE_BAUXITE,
                    Pr4Blocks.ORE_LITHIUM,
                    Pr4Blocks.ORE_TUNGSTEN,
                    Pr4Blocks.ORE_TITANIUM,
                    Pr4Blocks.ORE_CHROMIUM,
                    Pr4Blocks.ORE_NICKEL,
                    Pr4Blocks.ORE_ZINC,
                    Pr4Blocks.ORE_PHOSPHORITE,
                    Pr4Blocks.ORE_POTASH,
                    Pr4Blocks.ORE_ROCKSALT,
                    Pr4Blocks.ORE_QUARTZ,
                    Pr4Blocks.ORE_MANGANESE,
                    Pr4Blocks.ORE_RARE_EARTH,
                    Pr4Blocks.ORE_GRAPHITE,
                    Pr4Blocks.GS_CAPACITOR,
                    Pr4Blocks.GS_BATTERY,
                    Pr4Blocks.GS_GENERATOR,
                    Pr4Blocks.GS_TURBINE,
                    Pr4Blocks.GS_AMPLIFIER,
                    Pr4Blocks.GS_FILTER,
                    Pr4Blocks.GS_OSCILLATOR,
                    Pr4Blocks.GS_CLOCK,
                    Pr4Blocks.GS_ALU,
                    Pr4Blocks.GS_MEMORY,
                    Pr4Blocks.GS_BUS,
                    Pr4Blocks.GS_CONDUIT,
                    Pr4Blocks.GS_LENS,
                    Pr4Blocks.GS_PRISM,
                    Pr4Blocks.GS_CRYSTAL,
                    Pr4Blocks.GS_INDUCTOR,
                    Pr4Blocks.GS_TRANSFORMER,
                    Pr4Blocks.GS_RELAY_STATION,
                    Pr4Blocks.STATUS_MONITOR,
                    Pr4Blocks.STATE_BEACON)
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pr4_work"), WORK);
    }

    private Pr4BlockEntities() {}
}
