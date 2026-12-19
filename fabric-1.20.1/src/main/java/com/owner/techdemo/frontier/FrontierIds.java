package com.owner.techdemo.frontier;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.screen.ScreenHandlerType;

import com.owner.techdemo.frontier.gui.SmelterScreenHandler;

/** 1.2 Beta 1 — IDs & screen handler registration */
public final class FrontierIds {
    public static final Identifier SMELTER_SCREEN_ID = new Identifier("starcoretech", "smelter_gui");

    public static final ScreenHandlerType<SmelterScreenHandler> SMELTER_SCREEN_HANDLER =
            new ScreenHandlerType<>(SmelterScreenHandler::new,
                    net.minecraft.resource.featuretoggle.FeatureSet.empty());

    public static void register() {
        Registry.register(Registries.SCREEN_HANDLER, SMELTER_SCREEN_ID, SMELTER_SCREEN_HANDLER);
    }

    private FrontierIds() {}
}
