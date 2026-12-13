package com.owner.techdemo.alpha4.entity;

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

/** 配方驱动处理器 - 粉碎MK2/精炼塔/组装MK2 共用，使用自定义配方系统 */
public class ProcessorBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    private final String kindStr;
    private final MachineRecipe.Kind kind;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private final EnergyStorage energy = new EnergyStorage(500_000, 20_000);
    private int progress = 0;
    private int processed = 0;

    public ProcessorBlockEntity(BlockPos pos, BlockState state, String kindStr,
                                net.minecraft.block.entity.BlockEntityType<?> type) {
        super(type, pos, state);
        this.kindStr = kindStr;
        this.kind = switch (kindStr) {
            case "crushing" -> MachineRecipe.Kind.CRUSHING;
            case "refining" -> MachineRecipe.Kind.REFINING;
            default -> MachineRecipe.Kind.ASSEMBLING;
        };
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public String getKindStr() { return kindStr; }
    public int getProgress() { return progress; }
    public int getProcessed() { return processed; }

    public static void tick(World world, BlockPos pos, BlockState state, ProcessorBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(30, false); // 自发充能
        ItemStack input = be.inventory.getStack(0);
        if (input.isEmpty()) return;
        MachineRecipe recipe = RecipeLookup.find(world, be.kind, input);
        int cost = recipe != null ? recipe.getEnergyCost() : 100;
        if (be.energy.extract(10, false) == 10) be.progress += 10;
        if (be.progress >= cost) {
            be.progress = 0;
            ItemStack result = recipe != null ? recipe.craft(be.inventory) : new ItemStack(net.minecraft.item.Items.STONE);
            input.decrement(recipe != null ? recipe.getCount() : 1);
            be.inventory.addStack(result);
            be.processed++;
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.putString("Kind", kindStr); nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Progress", progress); nbt.putInt("Processed", processed); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("Progress"); this.processed = nbt.getInt("Processed");
        energy.readNbt(nbt);
    }
}
