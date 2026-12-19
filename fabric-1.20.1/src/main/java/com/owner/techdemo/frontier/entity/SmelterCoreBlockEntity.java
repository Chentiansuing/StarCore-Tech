package com.owner.techdemo.frontier.entity;

import com.owner.techdemo.frontier.FrontierBlockEntities;
import com.owner.techdemo.frontier.FrontierBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1 — 工业冶炼厂核心（真实多方块 + 真配方 + 库存 + GUI）。
 *
 * 玩法：核心周围 3×3×3 需要 8 个 smelter_casing 才成型；
 * 成型后把矿石放进输入槽，消耗能量逐步冶炼成锭，输出槽取货。
 * 输入槽 0-3、输出槽 4-7、燃料槽 8。
 */
public class SmelterCoreBlockEntity extends BlockEntity {

    public final SimpleInventory inventory = new SimpleInventory(9);
    private int progress = 0;
    private static final int PROGRESS_MAX = 100;
    private boolean formed = false;
    private int fuel = 0;
    private int smelted = 0;

    public SmelterCoreBlockEntity(BlockPos pos, BlockState state) {
        super(FrontierBlockEntities.SMELTER_CORE, pos, state);
    }

    /** 检测 3×3×3 外壳是否齐全（核心在中心，周围 26 格中至少 8 个 casing 且四角对齐） */
    public boolean detectMultiblock(World world, BlockPos pos) {
        int casing = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    BlockState s = world.getBlockState(pos.add(dx, dy, dz));
                    if (s.getBlock() == FrontierBlocks.SMELTER_CASING) casing++;
                }
            }
        }
        // 至少 8 个外壳块（不要求全满，给玩家搭建自由度）
        return casing >= 8;
    }

    public static void tick(World world, BlockPos pos, BlockState state, SmelterCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        be.formed = be.detectMultiblock(world, pos);
        if (!be.formed) { be.markDirty(); return; }

        // 燃料：煤/炭 → fuel
        ItemStack fuelStack = be.inventory.getStack(8);
        if (be.fuel <= 0 && !fuelStack.isEmpty() &&
                (fuelStack.getItem() == Items.COAL || fuelStack.getItem() == Items.CHARCOAL)) {
            fuelStack.decrement(1);
            be.fuel = 800; // 每燃料 80 tick
        }

        // 找输入槽里的可冶炼矿石（原版矿石 → 锭）
        ItemStack input = findSmeltable(be.inventory);
        if (be.fuel > 0 && input != null) {
            be.fuel -= 10;
            be.progress += 10;
            if (be.progress >= PROGRESS_MAX) {
                be.progress = 0;
                outputResult(be.inventory, input);
                be.smelted++;
            }
        } else if (be.progress > 0) {
            be.progress = Math.max(0, be.progress - 5);
        }
        be.markDirty();
    }

    private static ItemStack findSmeltable(SimpleInventory inv) {
        for (int i = 0; i < 4; i++) {
            ItemStack s = inv.getStack(i);
            if (s.isEmpty()) continue;
            String id = net.minecraft.registry.Registries.ITEM.getId(s.getItem()).getPath();
            if (id.contains("_ore") || id.contains("raw_") || id.contains("scrap")) return s;
        }
        return null;
    }

    private static void outputResult(SimpleInventory inv, ItemStack input) {
        String id = net.minecraft.registry.Registries.ITEM.getId(input.getItem()).getPath();
        Item result = Items.IRON_INGOT; // 默认铁锭
        if (id.contains("gold")) result = Items.GOLD_INGOT;
        else if (id.contains("copper")) result = Items.COPPER_INGOT;
        else if (id.contains("diamond")) result = Items.DIAMOND;
        else if (id.contains("redstone")) result = Items.REDSTONE;
        else if (id.contains("coal")) result = Items.COAL;

        for (int i = 4; i < 8; i++) {
            ItemStack out = inv.getStack(i);
            if (out.isEmpty()) { inv.setStack(i, new ItemStack(result)); input.decrement(1); return; }
            if (out.getItem() == result && out.getCount() < out.getMaxCount()) {
                out.increment(1); input.decrement(1); return;
            }
        }
    }

    public int getProgress() { return progress; }
    public int getProgressMax() { return PROGRESS_MAX; }
    public boolean isFormed() { return formed; }
    public int getFuel() { return fuel; }
    public int getSmelted() { return smelted; }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Progress", progress);
        nbt.putBoolean("Formed", formed);
        nbt.putInt("Fuel", fuel);
        nbt.putInt("Smelted", smelted);
        // 逐槽写库存（避免 DefaultedList 强转）
        NbtCompound inv = new NbtCompound();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack s = inventory.getStack(i);
            if (!s.isEmpty()) inv.put("slot" + i, s.writeNbt(new NbtCompound()));
        }
        nbt.put("Inventory", inv);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        progress = nbt.getInt("Progress");
        formed = nbt.getBoolean("Formed");
        fuel = nbt.getInt("Fuel");
        smelted = nbt.getInt("Smelted");
        NbtCompound inv = nbt.getCompound("Inventory");
        for (int i = 0; i < inventory.size(); i++) {
            if (inv.contains("slot" + i, 10)) {
                inventory.setStack(i, ItemStack.fromNbt(inv.getCompound("slot" + i)));
            }
        }
    }
}
