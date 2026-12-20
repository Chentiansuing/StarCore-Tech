package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build157a: 月球提取器 - 耗电从月壤提取月石锭 */
public class LunarExtractorBlockEntity extends BlockEntity {
    private final SimpleInventory inventory = new SimpleInventory(9);
    private final EnergyStorage energy = new EnergyStorage(1_000_000, 100_000);
    private int progress = 0;
    private int produced = 0;

    public LunarExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.LUNAR_EXTRACTOR, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public int getProgress() { return progress; }
    public int getProduced() { return produced; }

    public static void tick(World world, BlockPos pos, BlockState state, LunarExtractorBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(100, false);
        ItemStack input = be.inventory.getStack(0);
        if (input.isEmpty() || be.energy.getEnergy() < 1000) return;
        String id = Registries.ITEM.getId(input.getItem()).getPath();
        if (!id.contains("lunar")) return;
        be.energy.extract(1000, false);
        be.progress += 100;
        if (be.progress >= 5000) {
            be.progress = 0;
            input.decrement(1);
            Item moonstone = Registries.ITEM.get(new Identifier("starcoretech", "moonstone_ingot"));
            be.inventory.addStack(new ItemStack(moonstone));
            be.produced++;
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Progress", progress); nbt.putInt("Produced", produced); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("Progress"); this.produced = nbt.getInt("Produced"); energy.readNbt(nbt);
    }
}
