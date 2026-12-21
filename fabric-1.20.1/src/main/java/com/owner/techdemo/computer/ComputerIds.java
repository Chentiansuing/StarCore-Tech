package com.owner.techdemo.computer;

import com.owner.techdemo.computer.gui.ComputerScreenHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

/** 1.3 build101b — 电脑系统 ScreenHandler 注册 */
public final class ComputerIds {
    public static final Identifier CORE_SCREEN_ID = new Identifier("starcoretech", "computer_core_gui");

    public static final ScreenHandlerType<ComputerScreenHandler> CORE_SCREEN_HANDLER =
            new ScreenHandlerType<>(ComputerScreenHandler::new, FeatureSet.empty());

    public static void register() {
        Registry.register(Registries.SCREEN_HANDLER, CORE_SCREEN_ID, CORE_SCREEN_HANDLER);
    }

    private ComputerIds() {}
}
