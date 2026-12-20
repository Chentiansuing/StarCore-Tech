package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** build203a: 流量阀 - 每 interval tick 只放行 1 件物品 */
public class FlowValveBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int interval = 20;
    private int cooldown = 0;
    private int passed = 0;
    public FlowValveBlockEntity(BlockPos pos, BlockState state) { super(Alpha1eBlockEntities.FLOW_VALVE, pos, state); }
    public int getInterval() { return interval; }
    public void setInterval(int v) { this.interval = Math.max(1, v); markDirty(); }
    public int getPassed() { return passed; }
    public static void tick(World world, BlockPos pos, BlockState state, FlowValveBlockEntity be) {
        if (world.isClient) return;
        if (be.cooldown > 0) { be.cooldown--; return; }
        if (!be.inventory.getStack(0).isEmpty()) {
            be.inventory.getStack(0).decrement(1);
            be.cooldown = be.interval;
            be.passed++;
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("interval", interval);
        nbt.putInt("cooldown", cooldown);
        nbt.putInt("passed", passed);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.interval = nbt.getInt("interval");
        this.cooldown = nbt.getInt("cooldown");
        this.passed = nbt.getInt("passed");
    }
}
