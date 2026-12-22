package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.math.BlockPos;

/** 金库：27 槽实体库存，只存实物代币，NBT 持久化。 */
public class VaultBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(27);

    public VaultBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.VAULT, pos, state);
    }

    public long coins() {
        long n = 0;
        for (int i = 0; i < inventory.size(); i++) {
            net.minecraft.item.ItemStack s = inventory.getStack(i);
            if (!s.isEmpty()) n += s.getCount();
        }
        return n;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", NbtElement.LIST_TYPE)) {
            inventory.readNbtList(nbt.getList("Inventory", NbtElement.COMPOUND_TYPE));
        }
    }
}
