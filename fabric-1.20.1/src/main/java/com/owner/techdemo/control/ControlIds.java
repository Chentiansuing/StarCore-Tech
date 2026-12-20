package com.owner.techdemo.control;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.control.gui.ConsoleScreenHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

/** 1.2 Beta 1.1 build30a — screen handler registration */
public final class ControlIds {
    public static final Identifier CONSOLE_SCREEN_ID = new Identifier("starcoretech", "console_gui");

    public static final ScreenHandlerType<ConsoleScreenHandler> CONSOLE_SCREEN_HANDLER =
            new ScreenHandlerType<>(ConsoleScreenHandler::new, FeatureSet.empty());

    public static void register() {
        Registry.register(Registries.SCREEN_HANDLER, CONSOLE_SCREEN_ID, CONSOLE_SCREEN_HANDLER);
    }

    private ControlIds() {}
}
