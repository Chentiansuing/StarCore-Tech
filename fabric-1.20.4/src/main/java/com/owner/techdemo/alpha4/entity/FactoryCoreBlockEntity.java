package com.owner.techdemo.alpha4.entity;

import com.owner.techdemo.alpha4.Alpha4BlockEntities;
import com.owner.techdemo.alpha4.Alpha4Blocks;
import com.owner.techdemo.alpha4.MultiblockChecker;
import com.owner.techdemo.alpha4.recipe.MachineRecipe;
import com.owner.techdemo.alpha4.recipe.RecipeLookup;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 组装工厂核心 - 多方块机器（3x3x3 外壳 = Alpha4Blocks.FACTORY_CASING）。
 * 完整结构时按配方系统自动加工，带 GUI 显示进度。
 */
public class FactoryCoreBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private final EnergyStorage energy = new EnergyStorage(2_000_000, 100_000);
    private int progress = 0;
    private int assembled = 0;
    private boolean formed = false;

    public FactoryCoreBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha4BlockEntities.FACTORY_CORE, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public int getProgress() { return progress; }
    public int getAssembled() { return assembled; }
    public boolean isFormed() { return formed; }

    public static void tick(World world, BlockPos pos, BlockState state, FactoryCoreBlockEntity be) {
        if (world.isClient) return;
        // 每20tick 检测结构
        if (world.getTime()%20 == 0) {
            be.formed = MultiblockChecker.checkShell(world, pos, 1, Alpha4Blocks.FACTORY_CASING);
            be.energy.insert(be.formed ? 200 : 20, false);
        }
        if (!be.formed) return;
        // 按配方加工
        ItemStack input = be.inventory.getStack(0);
        if (input.isEmpty()) return;
        MachineRecipe recipe = RecipeLookup.find(world, MachineRecipe.Kind.ASSEMBLING, input);
        int cost = recipe != null ? recipe.getEnergyCost() : 100;
        if (be.energy.extract(10, false) == 10) be.progress += 10;
        if (be.progress >= cost) {
            be.progress = 0;
            ItemStack result = recipe != null ? recipe.craft(be.inventory) : new ItemStack(net.minecraft.item.Items.IRON_BLOCK);
            input.decrement(recipe != null ? recipe.getCount() : 1);
            be.inventory.addStack(result);
            be.assembled++;
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Progress", progress); nbt.putInt("Assembled", assembled);
        nbt.putBoolean("Formed", formed);
        energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("Progress"); this.assembled = nbt.getInt("Assembled");
        this.formed = nbt.getBoolean("Formed");
        energy.readNbt(nbt);
    }
}
