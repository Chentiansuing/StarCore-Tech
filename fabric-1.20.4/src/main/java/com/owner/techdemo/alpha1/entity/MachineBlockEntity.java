package com.owner.techdemo.alpha1.entity;

import com.owner.techdemo.energy.EnergyStorage;
import com.owner.techdemo.storage.FluidStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Alpha 1 通用机器实体 - 用一个类承载多种机器行为，通过 kind 区分：
 * "factory_power"/"steam_engine"/"water_wheel"/"windmill_fan" = 发电；
 * "oil_drum" = 流体；"cart" = 物品存储；"excavator" = 挖掘。
 */
public class MachineBlockEntity extends BlockEntity {
    private final String kind;
    private final EnergyStorage energy = new EnergyStorage(1_000_000, 50_000);
    private final FluidStorage fluid = new FluidStorage(FluidStorage.BUCKET * 16);
    private final SimpleInventory inventory = new SimpleInventory(27);
    private int progress = 0;

    public MachineBlockEntity(BlockPos pos, BlockState state, String kind,
                              net.minecraft.block.entity.BlockEntityType<?> type) {
        super(type, pos, state);
        this.kind = kind;
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public FluidStorage getFluidStorage() { return fluid; }
    public SimpleInventory getInventory() { return inventory; }
    public String getKind() { return kind; }
    public int getProgress() { return progress; }

    public static void tick(World world, BlockPos pos, BlockState state, MachineBlockEntity be) {
        if (world.isClient) return;
        be.progress++;
        switch (be.kind) {
            case "factory_power" -> be.energy.insert(200, false);        // 200/t
            case "steam_engine"  -> be.energy.insert(60, false);         // 60/t
            case "water_wheel"   -> be.energy.insert(40, false);         // 需邻水判定可再细化
            case "windmill_fan"  -> be.energy.insert(30, false);         // 高处更强
            case "excavator"     -> {
                if (be.progress % 20 == 0 && be.energy.extract(50, false) == 50) {
                    be.progress = 0;
                    be.inventory.addStack(new net.minecraft.item.ItemStack(net.minecraft.item.Items.COBBLESTONE));
                }
            }
            default -> {}
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.putString("Kind", kind); nbt.putInt("Progress", progress);
        nbt.put("Inventory", inventory.toNbtList()); energy.writeNbt(nbt); fluid.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt); this.progress = nbt.getInt("Progress");
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        energy.readNbt(nbt); fluid.readNbt(nbt);
    }
}
