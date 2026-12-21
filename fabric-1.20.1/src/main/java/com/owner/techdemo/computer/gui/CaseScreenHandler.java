package com.owner.techdemo.computer.gui;

import com.owner.techdemo.computer.ComputerIds;
import com.owner.techdemo.computer.entity.AdvancedCaseBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;

/** 1.3 build101b — 高级机箱：复用原版 9x6 容器 GUI（54 槽） */
public final class CaseScreenHandler {
    public static ScreenHandler create(int syncId, PlayerInventory inv, AdvancedCaseBlockEntity be) {
        return GenericContainerScreenHandler.createGeneric9x6(syncId, inv, be.getInventory());
    }

    public static SimpleNamedScreenHandlerFactory factory(AdvancedCaseBlockEntity be) {
        return new SimpleNamedScreenHandlerFactory(
                (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x6(syncId, inv, be.getInventory()),
                Text.literal("§b高级机箱 (54 槽)"));
    }

    private CaseScreenHandler() {}
}
