package com.owner.techdemo.beta3.mixin;

import com.owner.techdemo.eula.SctEula;
import com.owner.techdemo.eula.SctEulaScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.3-prerelease1 — 进入主菜单前强制展示 StarCore Comprehensive 自有 EULA。
 * 未同意（或许可证修订号变更）时阻止主菜单初始化并跳到 EULA 屏幕。
 */
@Environment(EnvType.CLIENT)
@Mixin(TitleScreen.class)
public class TitleScreenMixin {

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void sct$gateEula(CallbackInfo ci) {
        if (SctEula.needsAcceptance()) {
            ci.cancel();
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> client.setScreen(new SctEulaScreen()));
        } else if (!SctEula.loadingSeen()) {
            ci.cancel();
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> client.setScreen(new com.owner.techdemo.client.SctLoadingScreen()));
        }
    }
}
