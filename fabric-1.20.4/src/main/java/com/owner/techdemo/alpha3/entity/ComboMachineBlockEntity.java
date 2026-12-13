package com.owner.techdemo.alpha3.entity;

import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 组合机械方块实体 —— 一个大类承载多种机器（按 kind 区分行为）。
 * 关键特性：兼容高级漏斗——每 tick 自动从上方容器吸入、向下方容器输出。
 *
 * kind: auto_workbench / auto_furnace / pulverizer / compressor / assembler /
 *       smelter / crafter / recycler / presser / cutter / mixer / separator
 */
public class ComboMachineBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    private final String kind;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private final EnergyStorage energy = new EnergyStorage(200_000, 10_000);
    private int progress = 0;
    private int crafted = 0;
    private boolean autoTransfer = true; // 兼容漏斗自动输入输出开关

    public ComboMachineBlockEntity(BlockPos pos, BlockState state, String kind,
                                   net.minecraft.block.entity.BlockEntityType<?> type) {
        super(type, pos, state);
        this.kind = kind;
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public String getKind() { return kind; }
    public int getProgress() { return progress; }
    public int getCrafted() { return crafted; }
    public boolean isAutoTransfer() { return autoTransfer; }
    public void setAutoTransfer(boolean v) { this.autoTransfer = v; markDirty(); }

    /** 每种机器的产物（简化配方：输入圆石/矿石 → 产出对应物品） */
    private ItemStack outputFor(ItemStack input) {
        if (input.isEmpty()) return ItemStack.EMPTY;
        if (input.isOf(Items.COBBLESTONE)) {
            return switch (kind) {
                case "pulverizer" -> new ItemStack(Items.GRAVEL);
                case "combo_furnace", "smelter" -> new ItemStack(Items.STONE);
                case "compressor", "presser" -> new ItemStack(Items.STONE_BRICKS);
                default -> new ItemStack(Items.SAND);
            };
        }
        if (input.isOf(Items.IRON_ORE)) return new ItemStack(Items.IRON_INGOT, 2);
        if (input.isOf(Items.GOLD_ORE)) return new ItemStack(Items.GOLD_INGOT, 2);
        if (input.isOf(Items.SAND)) return new ItemStack(Items.GLASS);
        if (input.isOf(Items.OAK_LOG)) return new ItemStack(Items.CHARCOAL, 2);
        return new ItemStack(Items.DIRT);
    }

    public static void tick(World world, BlockPos pos, BlockState state, ComboMachineBlockEntity be) {
        if (world.isClient) return;

        // 1) 兼容高级漏斗：从上方吸入、向下方输出
        if (be.autoTransfer && world.getTime() % 4 == 0) {
            transferFromAbove(world, pos, be);
            transferToBelow(world, pos, be);
        }

        // 2) 加工逻辑：消耗能量推进，产生产物
        if (!be.inventory.isEmpty() && be.energy.extract(20, false) == 20) {
            be.progress += 20;
            if (be.progress >= 200) {
                be.progress = 0;
                // 找第一个输入槽，产生产物到最后一个槽
                for (int i = 0; i < SLOTS - 1; i++) {
                    ItemStack in = be.inventory.getStack(i);
                    if (!in.isEmpty()) {
                        // Pre-Beta 1 系统集成：优先走 Alpha4 自定义配方系统
                        com.owner.techdemo.alpha4.recipe.MachineRecipe.Kind rk =
                                be.kind.contains("crush") || be.kind.equals("pulverizer") ? com.owner.techdemo.alpha4.recipe.MachineRecipe.Kind.CRUSHING
                                : be.kind.contains("furnace") || be.kind.equals("smelter") ? com.owner.techdemo.alpha4.recipe.MachineRecipe.Kind.REFINING
                                : com.owner.techdemo.alpha4.recipe.MachineRecipe.Kind.ASSEMBLING;
                        com.owner.techdemo.alpha4.recipe.MachineRecipe recipe =
                                com.owner.techdemo.alpha4.recipe.RecipeLookup.find(world, rk, in);
                        ItemStack out = recipe != null ? recipe.getResult() : be.outputFor(in);
                        in.decrement(1);
                        be.inventory.addStack(out);
                        be.crafted++;
                        be.markDirty();
                        break;
                    }
                }
            }
        }
    }

    /** 从上方容器吸入（用原版漏斗 transfer） */
    private static void transferFromAbove(World world, BlockPos pos, ComboMachineBlockEntity be) {
        net.minecraft.block.entity.BlockEntity above = world.getBlockEntity(pos.up());
        if (above instanceof net.minecraft.inventory.Inventory inv) {
            for (int i = 0; i < inv.size(); i++) {
                ItemStack s = inv.getStack(i);
                if (!s.isEmpty()) {
                    ItemStack rem = net.minecraft.block.entity.HopperBlockEntity.transfer(
                            inv, be.inventory, s.copy(), Direction.DOWN);
                    inv.setStack(i, rem);
                    break;
                }
            }
        }
    }

    /** 向下方容器输出 */
    private static void transferToBelow(World world, BlockPos pos, ComboMachineBlockEntity be) {
        net.minecraft.block.entity.BlockEntity below = world.getBlockEntity(pos.down());
        if (below instanceof net.minecraft.inventory.Inventory inv) {
            for (int i = SLOTS - 1; i >= 0; i--) {
                ItemStack s = be.inventory.getStack(i);
                if (!s.isEmpty()) {
                    ItemStack rem = net.minecraft.block.entity.HopperBlockEntity.transfer(
                            be.inventory, inv, s.copy(), Direction.DOWN);
                    be.inventory.setStack(i, rem);
                    break;
                }
            }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("Kind", kind);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Progress", progress); nbt.putInt("Crafted", crafted);
        nbt.putBoolean("AutoTransfer", autoTransfer);
        energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("Progress"); this.crafted = nbt.getInt("Crafted");
        this.autoTransfer = nbt.getBoolean("AutoTransfer");
        energy.readNbt(nbt);
    }
}
