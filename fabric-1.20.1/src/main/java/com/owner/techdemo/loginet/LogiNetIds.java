package com.owner.techdemo.loginet;

import com.owner.techdemo.loginet.gui.TerminalScreenHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

/** 1.2 Beta 1.1 build83a — screen handler registration */
public final class LogiNetIds {
    public static final Identifier TERMINAL_SCREEN_ID = new Identifier("starcoretech", "logi_terminal_gui");

    public static final ScreenHandlerType<TerminalScreenHandler> TERMINAL_SCREEN_HANDLER =
            new ScreenHandlerType<>(TerminalScreenHandler::new, FeatureSet.empty());

    public static void register() {
        Registry.register(Registries.SCREEN_HANDLER, TERMINAL_SCREEN_ID, TERMINAL_SCREEN_HANDLER);
    }

    private LogiNetIds() {}
}
