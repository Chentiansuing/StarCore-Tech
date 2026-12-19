package com.owner.techdemo.control.gui;

import com.owner.techdemo.control.ControlIds;
import com.owner.techdemo.control.entity.MasterConsoleBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;

/**
 * 1.2 Beta 1.1 build30a — 中央控制台仪表盘 ScreenHandler。
 * PropertyDelegate 同步能量/蒸汽/转速/节点数/健康度/扫描半径。
 */
public class ConsoleScreenHandler extends ScreenHandler {

    private final PropertyDelegate properties;

    public ConsoleScreenHandler(int syncId, PlayerInventory playerInv) {
        this(syncId, playerInv, new ArrayPropertyDelegate(8));
    }

    public ConsoleScreenHandler(int syncId, PlayerInventory playerInv, PropertyDelegate properties) {
        super(ControlIds.CONSOLE_SCREEN_HANDLER, syncId);
        this.properties = properties;
        // 玩家库存（无机器槽，纯仪表盘）
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new net.minecraft.screen.slot.Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 130 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new net.minecraft.screen.slot.Slot(playerInv, col, 8 + col * 18, 188));
        addProperties(properties);
    }

    public static ConsoleScreenHandler create(int syncId, PlayerInventory playerInv, MasterConsoleBlockEntity be) {
        PropertyDelegate props = new ArrayPropertyDelegate(8) {
            @Override public int get(int i) {
                return switch (i) {
                    case 0 -> be.getEnergyTotal();
                    case 1 -> be.getEnergyCap();
                    case 2 -> be.getSteamTotal();
                    case 3 -> be.getSteamCap();
                    case 4 -> Math.round(be.getPeakRpm() * 100);
                    case 5 -> be.getEnergyNodes() + be.getSteamNodes() + be.getRotaryNodes();
                    case 6 -> be.getHealth();
                    case 7 -> be.getScanRadius();
                    default -> 0;
                };
            }
            @Override public void set(int i, int v) {
                if (i == 7) be.setScanRadius(v);
            }
            @Override public int size() { return 8; }
        };
        return new ConsoleScreenHandler(syncId, playerInv, props);
    }

    public int get(int i) { return properties.get(i); }
    public PropertyDelegate getProperties() { return properties; }

    @Override public boolean canUse(PlayerEntity player) { return true; }

    @Override public net.minecraft.item.ItemStack quickMove(PlayerEntity player, int slotIndex) {
        net.minecraft.item.ItemStack result = net.minecraft.item.ItemStack.EMPTY;
        if (slotIndex >= 0 && slotIndex < slots.size()) {
            net.minecraft.screen.slot.Slot slot = slots.get(slotIndex);
            if (slot != null && slot.hasStack()) {
                net.minecraft.item.ItemStack original = slot.getStack();
                result = original.copy();
                // 全都是玩家库存槽（0-26 主库存，27-35 快捷栏），标准重排
                if (slotIndex < 27) {
                    if (!insertItem(original, 27, slots.size(), false)) return net.minecraft.item.ItemStack.EMPTY;
                } else if (!insertItem(original, 0, 27, false)) {
                    return net.minecraft.item.ItemStack.EMPTY;
                }
                if (original.isEmpty()) slot.setStack(net.minecraft.item.ItemStack.EMPTY);
                else slot.markDirty();
            }
        }
        return result;
    }
}
