package com.owner.techdemo.alpha1.entity;

import com.owner.techdemo.alpha1.Alpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** NPC 干活 - 每 100 tick 产出一件物品到内部库存（模拟自动化工人） */
public class NpcWorkerBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private int ticks = 0;
    private int jobsDone = 0;

    public NpcWorkerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1BlockEntities.NPC_WORKER, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public int getJobsDone() { return jobsDone; }

    public static void tick(World world, BlockPos pos, BlockState state, NpcWorkerBlockEntity be) {
        if (world.isClient) return;
        if (++be.ticks < 100) return;
        be.ticks = 0;
        // 按顺序产出基础资源，模拟 NPC 采集
        ItemStack[] outputs = { new ItemStack(Items.IRON_INGOT), new ItemStack(Items.COPPER_INGOT),
                new ItemStack(Items.WHEAT), new ItemStack(Items.OAK_LOG) };
        ItemStack product = outputs[be.jobsDone % outputs.length];
        be.inventory.addStack(product);
        be.jobsDone++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Ticks", ticks); nbt.putInt("JobsDone", jobsDone);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.ticks = nbt.getInt("Ticks"); this.jobsDone = nbt.getInt("JobsDone");
    }
}
