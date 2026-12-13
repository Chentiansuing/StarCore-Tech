package com.owner.techdemo.alpha1x.entity;

import com.owner.techdemo.alpha1x.Alpha1xBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.1 智能农场 - 自动种植/浇灌/收割。
 * 相邻农田里的作物加速生长，成熟后自动收割入库，消耗能量与水。
 */
public class SmartFarmBlockEntity extends BlockEntity {
    private final SimpleInventory inventory = new SimpleInventory(9);
    private final EnergyStorage energy = new EnergyStorage(500_000, 50_000);
    private int water = 0;
    private int grown = 0;
    private int harvested = 0;

    public SmartFarmBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1xBlockEntities.SMART_FARM, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public int getWater() { return water; }
    public int getGrown() { return grown; }
    public int getHarvested() { return harvested; }

    public void fillWater(int amount) { this.water = Math.min(1000, water + amount); markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, SmartFarmBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(20, false);
        if (world.getTime() % 40 != 0) return;
        // 扫描 5×5 相邻农田，加速生长
        int crops = 0;
        for (int dx=-2; dx<=2; dx++) for (int dz=-2; dz<=2; dz++) {
            BlockState s = world.getBlockState(pos.add(dx, 0, dz));
            if (s.getBlock() instanceof net.minecraft.block.CropBlock crop && be.water > 0 && be.energy.getEnergy() >= 10) {
                crops++;
                be.energy.extract(10, false);
                be.water--;
                // 尝试年龄+1（MAX_AGE 是常量，用 getMaxAge() 实例方法）
                int age = s.get(net.minecraft.block.CropBlock.AGE);
                int max = crop.getMaxAge();
                if (age < max && world.random.nextFloat() < 0.25f) {
                    world.setBlockState(pos.add(dx,0,dz), s.with(net.minecraft.block.CropBlock.AGE, age+1));
                    be.grown++;
                } else if (age >= max) {
                    // 自动收割：掉落物入库存
                    be.inventory.addStack(new ItemStack(Items.WHEAT));
                    world.setBlockState(pos.add(dx,0,dz), s.with(net.minecraft.block.CropBlock.AGE, 0));
                    be.harvested++;
                }
            }
        }
        if (crops > 0) be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.putInt("Water", water); nbt.putInt("Grown", grown);
        nbt.putInt("Harvested", harvested); nbt.put("Inventory", inventory.toNbtList()); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt); this.water = nbt.getInt("Water"); this.grown = nbt.getInt("Grown");
        this.harvested = nbt.getInt("Harvested");
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        energy.readNbt(nbt);
    }
}
