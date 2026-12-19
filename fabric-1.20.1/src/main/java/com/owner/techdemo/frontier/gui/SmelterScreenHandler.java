package com.owner.techdemo.frontier.gui;

import com.owner.techdemo.frontier.FrontierIds;
import com.owner.techdemo.frontier.entity.SmelterCoreBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

/**
 * 1.2 Beta 1 — 工业冶炼厂真 GUI。
 * 8 格机器库存（4 输入 / 4 输出）+ 1 燃料槽 + 玩家库存。
 * PropertyDelegate 同步进度/成型/燃料/冶炼数。
 */
public class SmelterScreenHandler extends ScreenHandler {

    private final SimpleInventory inventory;
    private final PropertyDelegate properties;

    public SmelterScreenHandler(int syncId, PlayerInventory playerInv) {
        this(syncId, playerInv, new SimpleInventory(9), new ArrayPropertyDelegate(4));
    }

    public SmelterScreenHandler(int syncId, PlayerInventory playerInv,
                                SimpleInventory inventory, PropertyDelegate properties) {
        super(FrontierIds.SMELTER_SCREEN_HANDLER, syncId);
        this.inventory = inventory;
        this.properties = properties;

        // 输入槽 0-3（一行 4 格）
        for (int i = 0; i < 4; i++) addSlot(new Slot(inventory, i, 44 + i * 18, 26));
        // 输出槽 4-7
        for (int i = 0; i < 4; i++) addSlot(new Slot(inventory, 4 + i, 44 + i * 18, 62));
        // 燃料槽 8
        addSlot(new Slot(inventory, 8, 116, 44));
        // 玩家库存 3x9
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 102 + row * 18));
        // 快捷栏
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInv, col, 8 + col * 18, 160));

        addProperties(properties);
    }

    public static SmelterScreenHandler create(int syncId, PlayerInventory playerInv, SmelterCoreBlockEntity be) {
        PropertyDelegate props = new ArrayPropertyDelegate(4) {
            @Override public int get(int i) {
                return switch (i) {
                    case 0 -> be.getProgress();
                    case 1 -> be.isFormed() ? 1 : 0;
                    case 2 -> be.getFuel();
                    case 3 -> be.getSmelted();
                    default -> 0;
                };
            }
            @Override public void set(int i, int v) {}
            @Override public int size() { return 4; }
        };
        return new SmelterScreenHandler(syncId, playerInv, be.inventory, props);
    }

    public int getProgress() { return properties.get(0); }
    public boolean isFormed() { return properties.get(1) == 1; }
    public int getFuel() { return properties.get(2); }
    public int getSmelted() { return properties.get(3); }

    @Override public boolean canUse(PlayerEntity player) { return inventory.canPlayerUse(player); }

    @Override public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(slotIndex);
        if (slot != null && slot.hasStack()) {
            ItemStack original = slot.getStack();
            result = original.copy();
            if (slotIndex < 9) {
                if (!insertItem(original, 9, slots.size(), true)) return ItemStack.EMPTY;
            } else if (!insertItem(original, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
            if (original.isEmpty()) slot.setStack(ItemStack.EMPTY);
            else slot.markDirty();
        }
        return result;
    }
}
