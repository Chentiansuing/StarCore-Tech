package com.owner.techdemo.alpha4.entity;

import com.owner.techdemo.alpha4.Alpha4BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

/** 载具底盘 - 可组装载具的基础，9格库存存零件 */
public class VehicleChassisBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private boolean assembled = false;

    public VehicleChassisBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha4BlockEntities.VEHICLE_CHASSIS, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public boolean isAssembled() { return assembled; }
    public void setAssembled(boolean v) { this.assembled = v; markDirty(); }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.put("Inventory", inventory.toNbtList()); nbt.putBoolean("Assembled", assembled);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.assembled = nbt.getBoolean("Assembled");
    }
}
