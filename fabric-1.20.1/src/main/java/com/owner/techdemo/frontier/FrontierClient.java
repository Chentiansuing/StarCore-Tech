package com.owner.techdemo.frontier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;
import com.owner.techdemo.frontier.gui.SmelterScreen;

/** 1.2 Beta 1 — 客户端 GUI 注册 */
public class FrontierClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ScreenRegistry.register(FrontierIds.SMELTER_SCREEN_HANDLER, SmelterScreen::new);
    }
}
