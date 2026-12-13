package com.owner.techdemo.alpha4.gui;

import com.owner.techdemo.alpha4.TechDemoIds;
import com.owner.techdemo.alpha4.entity.FactoryCoreBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

/**
 * 组装工厂专用 GUI ScreenHandler（服务端逻辑）。
 * 9 格机器库存 + 玩家库存，PropertyDelegate 同步进度/成型状态/产量。
 */
public class FactoryScreenHandler extends ScreenHandler {

    private final Inventory inventory;
    private final PropertyDelegate properties;

    /** 客户端构造（ScreenHandlerType.Factory 调用） */
    public FactoryScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new SimpleInventory(9), new ArrayPropertyDelegate(3));
    }

    /** 服务端构造 */
    public FactoryScreenHandler(int syncId, PlayerInventory playerInventory,
                                Inventory inventory, PropertyDelegate properties) {
        super(TechDemoIds.FACTORY_SCREEN_HANDLER, syncId);
        checkSize(inventory, 9);
        this.inventory = inventory;
        this.properties = properties;
        inventory.onOpen(playerInventory.player);

        // 机器 9 格（3x3）
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new Slot(inventory, col + row * 3, 62 + col * 18, 17 + row * 18));
            }
        }
        // 玩家库存 27 格
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // 快捷栏 9 格
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
        addProperties(properties);
    }

    /** 从方块实体创建（服务端），把实时数据绑定到属性代理 */
    public static FactoryScreenHandler create(int syncId, PlayerInventory playerInv, FactoryCoreBlockEntity be) {
        PropertyDelegate props = new ArrayPropertyDelegate(3) {
            @Override public int get(int index) {
                return switch (index) {
                    case 0 -> be.getProgress();
                    case 1 -> be.isFormed() ? 1 : 0;
                    case 2 -> be.getAssembled();
                    default -> 0;
                };
            }
            @Override public void set(int index, int value) {}
            @Override public int size() { return 3; }
        };
        return new FactoryScreenHandler(syncId, playerInv, be.getInventory(), props);
    }

    public int getProgress() { return properties.get(0); }
    public boolean isFormed() { return properties.get(1) == 1; }
    public int getAssembled() { return properties.get(2); }

    @Override public boolean canUse(PlayerEntity player) {
        return inventory.canPlayerUse(player);
    }

    @Override public ItemStack quickMove(PlayerEntity player, int invSlot) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(invSlot);
        if (slot != null && slot.hasStack()) {
            ItemStack original = slot.getStack();
            newStack = original.copy();
            if (invSlot < this.inventory.size()) {
                if (!insertItem(original, this.inventory.size(), this.slots.size(), true)) return ItemStack.EMPTY;
            } else if (!insertItem(original, 0, this.inventory.size(), false)) {
                return ItemStack.EMPTY;
            }
            if (original.isEmpty()) slot.setStack(ItemStack.EMPTY);
            else slot.markDirty();
        }
        return newStack;
    }
}
