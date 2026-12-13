package com.owner.techdemo.alpha4;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

/** Alpha 4 注册表：ScreenHandler 类型 */
public final class TechDemoIds {

    public static final Identifier FACTORY_SCREEN_ID = new Identifier("starcoretech", "factory_gui");

    public static final ScreenHandlerType<com.owner.techdemo.alpha4.gui.FactoryScreenHandler> FACTORY_SCREEN_HANDLER =
            new ScreenHandlerType<>(com.owner.techdemo.alpha4.gui.FactoryScreenHandler::new,
                    net.minecraft.resource.featuretoggle.FeatureSet.empty());

    public static void register() {
        Registry.register(Registries.SCREEN_HANDLER, FACTORY_SCREEN_ID, FACTORY_SCREEN_HANDLER);
    }

    private TechDemoIds() {}
}
