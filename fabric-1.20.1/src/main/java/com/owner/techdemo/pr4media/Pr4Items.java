package com.owner.techdemo.pr4media;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prerelease 4 — 36 种影像/光盘/计算/矿石/绿石物品。 */
public final class Pr4Items {

    public static final Item PHOTO_PAPER = new Item(new Item.Settings());
    public static final Item PHOTO_NEGATIVE = new Item(new Item.Settings());
    public static final Item PHOTO_PRINT = new Item(new Item.Settings());
    public static final Item CAMERA_LENS = new Item(new Item.Settings());
    public static final Item PHOTO_INK = new Item(new Item.Settings());
    public static final Item DEVELOPER_FLUID = new Item(new Item.Settings());
    public static final Item MEMORY_CARD = new Item(new Item.Settings());
    public static final Item ALBUM_BINDER = new Item(new Item.Settings());

    public static final Item BLANK_CD = new Item(new Item.Settings());
    public static final Item BLANK_DVD = new Item(new Item.Settings());
    public static final Item BLANK_BD = new Item(new Item.Settings());
    public static final Item BURNED_DISC = new Item(new Item.Settings());
    public static final Item LASER_DIODE = new Item(new Item.Settings());
    public static final Item DISC_SPINDLE = new Item(new Item.Settings());

    public static final Item CALCULATOR_CHIP = new Item(new Item.Settings());
    public static final Item FORMULA_CARD = new Item(new Item.Settings());

    public static final Item RAW_BAUXITE = new Item(new Item.Settings());
    public static final Item RAW_LITHIUM = new Item(new Item.Settings());
    public static final Item RAW_TUNGSTEN = new Item(new Item.Settings());
    public static final Item RAW_TITANIUM = new Item(new Item.Settings());
    public static final Item RAW_CHROMIUM = new Item(new Item.Settings());
    public static final Item RAW_NICKEL = new Item(new Item.Settings());
    public static final Item RAW_ZINC = new Item(new Item.Settings());
    public static final Item RAW_PHOSPHORITE = new Item(new Item.Settings());
    public static final Item RAW_POTASH = new Item(new Item.Settings());
    public static final Item RAW_ROCKSALT = new Item(new Item.Settings());
    public static final Item RAW_QUARTZ = new Item(new Item.Settings());
    public static final Item RAW_MANGANESE = new Item(new Item.Settings());
    public static final Item RAW_RARE_EARTH = new Item(new Item.Settings());
    public static final Item RAW_GRAPHITE = new Item(new Item.Settings());

    public static final Item GS_WAFER = new Item(new Item.Settings());
    public static final Item GS_COIL = new Item(new Item.Settings());
    public static final Item GS_LENS_BLANK = new Item(new Item.Settings());
    public static final Item GS_CORE = new Item(new Item.Settings());
    public static final Item GS_DUST_REFINED = new Item(new Item.Settings());
    public static final Item GS_MODULE = new Item(new Item.Settings());

    public static void register() {
        reg("pr4_photo_paper", PHOTO_PAPER);
        reg("pr4_photo_negative", PHOTO_NEGATIVE);
        reg("pr4_photo_print", PHOTO_PRINT);
        reg("pr4_camera_lens", CAMERA_LENS);
        reg("pr4_photo_ink", PHOTO_INK);
        reg("pr4_developer_fluid", DEVELOPER_FLUID);
        reg("pr4_memory_card", MEMORY_CARD);
        reg("pr4_album_binder", ALBUM_BINDER);
        reg("pr4_blank_cd", BLANK_CD);
        reg("pr4_blank_dvd", BLANK_DVD);
        reg("pr4_blank_bd", BLANK_BD);
        reg("pr4_burned_disc", BURNED_DISC);
        reg("pr4_laser_diode", LASER_DIODE);
        reg("pr4_disc_spindle", DISC_SPINDLE);
        reg("pr4_calculator_chip", CALCULATOR_CHIP);
        reg("pr4_formula_card", FORMULA_CARD);
        reg("pr4_raw_bauxite", RAW_BAUXITE);
        reg("pr4_raw_lithium", RAW_LITHIUM);
        reg("pr4_raw_tungsten", RAW_TUNGSTEN);
        reg("pr4_raw_titanium", RAW_TITANIUM);
        reg("pr4_raw_chromium", RAW_CHROMIUM);
        reg("pr4_raw_nickel", RAW_NICKEL);
        reg("pr4_raw_zinc", RAW_ZINC);
        reg("pr4_raw_phosphorite", RAW_PHOSPHORITE);
        reg("pr4_raw_potash", RAW_POTASH);
        reg("pr4_raw_rocksalt", RAW_ROCKSALT);
        reg("pr4_raw_quartz", RAW_QUARTZ);
        reg("pr4_raw_manganese", RAW_MANGANESE);
        reg("pr4_raw_rare_earth", RAW_RARE_EARTH);
        reg("pr4_raw_graphite", RAW_GRAPHITE);
        reg("pr4_gs_wafer", GS_WAFER);
        reg("pr4_gs_coil", GS_COIL);
        reg("pr4_gs_lens_blank", GS_LENS_BLANK);
        reg("pr4_gs_core", GS_CORE);
        reg("pr4_gs_dust_refined", GS_DUST_REFINED);
        reg("pr4_gs_module", GS_MODULE);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private Pr4Items() {}
}
