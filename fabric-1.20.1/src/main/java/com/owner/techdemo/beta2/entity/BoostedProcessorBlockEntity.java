package com.owner.techdemo.beta2.entity;

import com.owner.techdemo.beta2.Beta2BlockEntities;
import com.owner.techdemo.beta2.SystemBus;
import com.owner.techdemo.energy.EnergyStorage;
import com.owner.techdemo.alpha4.recipe.MachineRecipe;
import com.owner.techdemo.alpha4.recipe.RecipeLookup;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 增幅处理器 - 读取相邻升级站的升级卡，真正加速/节能/扩范围 */
public class BoostedProcessorBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private final EnergyStorage energy = new EnergyStorage(2_000_000, 200_000);
    private int progress = 0;
    private int processed = 0;
    private int appliedSpeed = 0;
    private int appliedEnergy = 0;

    public BoostedProcessorBlockEntity(BlockPos pos, BlockState state) {
        super(Beta2BlockEntities.BOOSTED_PROCESSOR, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public int getProgress() { return progress; }
    public int getProcessed() { return processed; }
    public int getAppliedSpeed() { return appliedSpeed; }
    public int getAppliedEnergy() { return appliedEnergy; }

    /** 扫描相邻升级站，读取加成 */
    private void scanUpgrades(World world, BlockPos pos) {
        appliedSpeed = 0; appliedEnergy = 0;
        for (int dx=-2; dx<=2; dx++) for (int dz=-2; dz<=2; dz++) {
            BlockEntity be = world.getBlockEntity(pos.add(dx, 0, dz));
            if (be instanceof com.owner.techdemo.beta1.entity.UpgradeBlockEntity u) {
                appliedSpeed += u.getSpeedBoost();
                appliedEnergy += u.getEnergyBoost();
            }
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, BoostedProcessorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 100 == 0) be.scanUpgrades(world, pos);
        int regen = 100 + be.appliedEnergy * 50;
        be.energy.insert(regen, false);

        ItemStack input = be.inventory.getStack(0);
        if (input.isEmpty()) return;
        MachineRecipe recipe = RecipeLookup.find(world, MachineRecipe.Kind.REFINING, input);
        int cost = recipe != null ? Math.max(10, recipe.getEnergyCost() - be.appliedEnergy * 20) : 100;
        int step = 10 * (1 + be.appliedSpeed); // 升级卡真正加速
        if (be.energy.extract(step, false) == step) be.progress += step;
        if (be.progress >= cost) {
            be.progress = 0;
            ItemStack result = recipe != null ? recipe.getResult() : new ItemStack(net.minecraft.item.Items.IRON_BLOCK);
            input.decrement(recipe != null ? recipe.getCount() : 1);
            be.inventory.addStack(result);
            be.processed++;
            SystemBus.emit(SystemBus.Event.ITEM_CRAFTED, world, pos);
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Progress", progress); nbt.putInt("Processed", processed);
        energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("Progress"); this.processed = nbt.getInt("Processed");
        energy.readNbt(nbt);
    }
}
