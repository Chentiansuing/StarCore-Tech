package com.owner.techdemo.loginet.gui;

import com.owner.techdemo.loginet.LogiNetIds;
import com.owner.techdemo.loginet.entity.StorageCoreBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

/**
 * 1.2 Beta 1.1 build83a — 请求终端 GUI：显示网络库存统计 + 快捷取物。
 * 取物通过 onButtonClick（客户端按钮 → 服务端执行）。
 */
public class TerminalScreenHandler extends ScreenHandler {

    private final PropertyDelegate properties;
    private StorageCoreBlockEntity core; // 仅服务端非 null

    /** 客户端构造器（ScreenHandlerType 用） */
    public TerminalScreenHandler(int syncId, PlayerInventory playerInv) {
        this(syncId, playerInv, new ArrayPropertyDelegate(4));
    }

    /** 服务端构造器 */
    public TerminalScreenHandler(int syncId, PlayerInventory playerInv, PropertyDelegate properties) {
        super(LogiNetIds.TERMINAL_SCREEN_HANDLER, syncId);
        this.properties = properties;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInv, col, 8 + col * 18, 198));
        addProperties(properties);
    }

    /** 工厂：绑定核心 + 用自定义 delegate 实时反映库存 */
    public static TerminalScreenHandler create(int syncId, PlayerInventory playerInv, StorageCoreBlockEntity core) {
        PropertyDelegate props = new PropertyDelegate() {
            @Override public int get(int i) {
                return switch (i) {
                    case 0 -> core.getTypes();
                    case 1 -> core.getTotalStored();
                    case 2 -> core.getCapacity();
                    case 3 -> core.getCellCount();
                    default -> 0;
                };
            }
            @Override public void set(int i, int v) {}
            @Override public int size() { return 4; }
        };
        TerminalScreenHandler h = new TerminalScreenHandler(syncId, playerInv, props);
        h.core = core;
        return h;
    }

    public int getTypes() { return properties.get(0); }
    public int getTotal() { return properties.get(1); }
    public int getCapacity() { return properties.get(2); }
    public int getCells() { return properties.get(3); }

    @Override public boolean canUse(PlayerEntity player) { return true; }

    /** 按钮 0=取1个 1=取64个（服务端执行） */
    @Override public boolean onButtonClick(PlayerEntity player, int id) {
        if (core == null || player.getWorld().isClient) return false;
        ItemStack got = (id == 0) ? core.extractFirst(1) : (id == 1) ? core.extractFirst(64) : ItemStack.EMPTY;
        if (!got.isEmpty()) {
            if (!player.getInventory().insertStack(got)) player.dropItem(got, false);
            return true;
        }
        return false;
    }

    @Override public net.minecraft.item.ItemStack quickMove(PlayerEntity player, int slotIndex) {
        net.minecraft.item.ItemStack result = net.minecraft.item.ItemStack.EMPTY;
        if (slotIndex >= 0 && slotIndex < slots.size()) {
            net.minecraft.screen.slot.Slot slot = slots.get(slotIndex);
            if (slot != null && slot.hasStack()) {
                net.minecraft.item.ItemStack original = slot.getStack();
                result = original.copy();
                // Shift+点击背包槽：自动存入网络账本
                if (core != null && core.insert(original, original.getCount()) > 0) {
                    if (original.isEmpty()) slot.setStack(net.minecraft.item.ItemStack.EMPTY);
                    else slot.markDirty();
                    return result;
                }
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
