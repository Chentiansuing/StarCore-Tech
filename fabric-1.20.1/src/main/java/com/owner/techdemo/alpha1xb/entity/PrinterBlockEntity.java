package com.owner.techdemo.alpha1xb.entity;

import com.owner.techdemo.alpha1xb.Alpha1xbBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build110a: 打印机 - 消耗纸，打印"文件"游戏物品 */
public class PrinterBlockEntity extends BlockEntity {
    private final SimpleInventory inventory = new SimpleInventory(9);
    private int printed = 0;

    public PrinterBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1xbBlockEntities.PRINTER, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public int getPrinted() { return printed; }

    public static void tick(World world, BlockPos pos, BlockState state, PrinterBlockEntity be) {
        if (world.isClient || world.getTime() % 40 != 0) return;
        ItemStack paper = be.inventory.getStack(0);
        if (paper.isEmpty() || !paper.isOf(Items.PAPER)) return;
        paper.decrement(1);
        be.inventory.addStack(new ItemStack(
                net.minecraft.registry.Registries.ITEM.get(
                        new net.minecraft.util.Identifier("starcoretech", "printed_document"))));
        be.printed++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.put("Inventory", inventory.toNbtList()); nbt.putInt("Printed", printed);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.printed = nbt.getInt("Printed");
    }
}
