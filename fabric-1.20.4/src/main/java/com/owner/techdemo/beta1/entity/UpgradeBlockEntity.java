package com.owner.techdemo.beta1.entity;

import com.owner.techdemo.beta1.Beta1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

/** 升级站 - 插入升级卡，给相邻机器提供速度/能量/范围加成 */
public class UpgradeBlockEntity extends BlockEntity {
    public static final int SLOTS = 4;
    private final SimpleInventory upgrades = new SimpleInventory(SLOTS);
    private int speedBoost = 0;
    private int energyBoost = 0;
    private int rangeBoost = 0;

    public UpgradeBlockEntity(BlockPos pos, BlockState state) {
        super(Beta1BlockEntities.UPGRADE_STATION, pos, state);
    }

    public SimpleInventory getUpgrades() { return upgrades; }
    public int getSpeedBoost() { return speedBoost; }
    public int getEnergyBoost() { return energyBoost; }
    public int getRangeBoost() { return rangeBoost; }

    /** 重算加成（右击/库存变化时调用） */
    public void recalculate() {
        speedBoost = 0; energyBoost = 0; rangeBoost = 0;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = upgrades.getStack(i);
            if (s.isEmpty()) continue;
            String id = net.minecraft.registry.Registries.ITEM.getId(s.getItem()).getPath();
            if (id.contains("speed")) speedBoost += s.getCount();
            else if (id.contains("energy")) energyBoost += s.getCount();
            else if (id.contains("range")) rangeBoost += s.getCount();
        }
        markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Upgrades", upgrades.toNbtList());
        nbt.putInt("Speed", speedBoost); nbt.putInt("Energy", energyBoost); nbt.putInt("Range", rangeBoost);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Upgrades", 9)) upgrades.readNbtList(nbt.getList("Upgrades", 10));
        this.speedBoost = nbt.getInt("Speed"); this.energyBoost = nbt.getInt("Energy"); this.rangeBoost = nbt.getInt("Range");
    }
}
