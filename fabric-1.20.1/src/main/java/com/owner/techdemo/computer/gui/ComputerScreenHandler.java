package com.owner.techdemo.computer.gui;

import com.owner.techdemo.computer.ComputerIds;
import com.owner.techdemo.computer.entity.ComputerCoreBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;

/** 1.3 build101b — 计算机 GUI ScreenHandler：同步硬件状态/OS 信息 */
public class ComputerScreenHandler extends ScreenHandler {
    private final PropertyDelegate properties;

    public ComputerScreenHandler(int syncId, PlayerInventory playerInv) {
        this(syncId, playerInv, new ArrayPropertyDelegate(10));
    }

    public ComputerScreenHandler(int syncId, PlayerInventory playerInv, PropertyDelegate properties) {
        super(ComputerIds.CORE_SCREEN_HANDLER, syncId);
        this.properties = properties;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new net.minecraft.screen.slot.Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 130 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new net.minecraft.screen.slot.Slot(playerInv, col, 8 + col * 18, 188));
        addProperties(properties);
    }

    public static ComputerScreenHandler create(int syncId, PlayerInventory inv, ComputerCoreBlockEntity be) {
        PropertyDelegate props = new ArrayPropertyDelegate(10) {
            @Override public int get(int i) {
                return switch (i) {
                    case 0 -> be.isOnline() ? 1 : 0;
                    case 1 -> be.isPowered() ? 1 : 0;
                    case 2 -> be.getCpuCount();
                    case 3 -> be.getRamCount();
                    case 4 -> be.getDiskCount();
                    case 5 -> be.getBoardCount();
                    case 6 -> be.getClusterNodes();
                    case 7 -> be.getOs().getFs().usedKb();
                    case 8 -> be.getOs().getFs().getCapacityKb();
                    case 9 -> be.getTasksDispatched();
                    default -> 0;
                };
            }
            @Override public void set(int i, int v) {}
            @Override public int size() { return 10; }
        };
        return new ComputerScreenHandler(syncId, inv, props);
    }

    public int get(int i) { return properties.get(i); }

    @Override public boolean canUse(PlayerEntity player) { return true; }

    @Override public net.minecraft.item.ItemStack quickMove(PlayerEntity player, int slotIndex) {
        net.minecraft.item.ItemStack result = net.minecraft.item.ItemStack.EMPTY;
        if (slotIndex >= 0 && slotIndex < slots.size()) {
            net.minecraft.screen.slot.Slot slot = slots.get(slotIndex);
            if (slot != null && slot.hasStack()) {
                net.minecraft.item.ItemStack original = slot.getStack();
                result = original.copy();
                if (slotIndex < 27) { if (!insertItem(original, 27, slots.size(), false)) return net.minecraft.item.ItemStack.EMPTY; }
                else if (!insertItem(original, 0, 27, false)) return net.minecraft.item.ItemStack.EMPTY;
                if (original.isEmpty()) slot.setStack(net.minecraft.item.ItemStack.EMPTY);
                else slot.markDirty();
            }
        }
        return result;
    }
}
