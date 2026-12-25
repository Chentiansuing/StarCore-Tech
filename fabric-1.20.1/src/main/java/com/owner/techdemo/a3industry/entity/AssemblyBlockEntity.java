package com.owner.techdemo.a3industry.entity;

import com.owner.techdemo.a3industry.A3Industry;
import com.owner.techdemo.a3industry.A3Recipes;
import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.3 Alpha 3 — 装配流水线（车架 / 动力总成 / 航电 / 总装龙门）。
 *
 * 严格按 A3Recipes 消耗真实输入物品与市电功率，并校验独有科技门槛；
 * 进度完成后产物进 6..8 输出槽并自动推送到相邻容器。
 */
public final class AssemblyBlockEntity extends A3MachineBlockEntity {

    public final int kind;
    public String selectedId;

    public AssemblyBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(com.owner.techdemo.a3industry.A3BlockEntities.ASSEMBLY, pos, state, 9);
        this.kind = kind;
        List<A3Recipes.AssemblyRecipe> list = A3Recipes.forKind(kind);
        this.selectedId = list.isEmpty() ? "" : list.get(0).id;
    }

    @Override
    protected double ratedKw() {
        A3Recipes.AssemblyRecipe r = current();
        return r != null ? r.minKw : 6.0;
    }

    public A3Recipes.AssemblyRecipe current() { return A3Recipes.byId(selectedId); }

    public void cycleRecipe() {
        List<A3Recipes.AssemblyRecipe> list = A3Recipes.forKind(kind);
        if (list.isEmpty()) return;
        int idx = 0;
        for (int i = 0; i < list.size(); i++) if (list.get(i).id.equals(selectedId)) idx = i;
        selectedId = list.get((idx + 1) % list.size()).id;
        progress = 0;
        markDirty();
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("recipe")) selectedId = nbt.getString("recipe");
        if (current() == null || current().kind != kind) {
            List<A3Recipes.AssemblyRecipe> list = A3Recipes.forKind(kind);
            selectedId = list.isEmpty() ? "" : list.get(0).id;
        }
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("recipe", selectedId);
    }

    public static void tick(World world, BlockPos pos, BlockState state, AssemblyBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        A3Recipes.AssemblyRecipe r = be.current();
        if (r == null) return;
        if (!be.gridReady()) {
            be.lastPowerKw = 0;
            be.progress = 0;
            return;
        }
        A3Tech tech = A3Tech.get(sw);
        if (!tech.has(r.tech)) {
            be.lastPowerKw = 0;
            be.progress = 0;
            return;
        }
        be.lastPowerKw = r.minKw;
        if (be.progress == 0) {
            if (!be.canFitOutput(r)) return;
            if (!A3Recipes.matches(be.inventory, r, 6)) return;
            A3Recipes.consume(be.inventory, r, 6);
            be.progress = 1;
            be.markDirty();
            return;
        }
        be.progress++;
        if (be.progress >= r.ticks) {
            be.progress = 0;
            be.insertOutput(r);
            be.workTicks++;
            be.markDirty();
        }
    }

    private boolean canFitOutput(A3Recipes.AssemblyRecipe r) {
        ItemStack out = A3Recipes.stack(r.outId, r.outCount);
        int room = 0;
        for (int i = 6; i < 9; i++) {
            ItemStack s = getStack(i);
            if (s.isEmpty()) room += out.getMaxCount();
            else if (ItemStack.canCombine(s, out)) room += s.getMaxCount() - s.getCount();
        }
        return room >= out.getCount();
    }

    private void insertOutput(A3Recipes.AssemblyRecipe r) {
        ItemStack out = A3Recipes.stack(r.outId, r.outCount);
        for (int i = 6; i < 9 && !out.isEmpty(); i++) {
            ItemStack s = getStack(i);
            if (s.isEmpty()) { setStack(i, out.copy()); out.setCount(0); }
            else if (ItemStack.canCombine(s, out)) {
                int n = Math.min(out.getCount(), s.getMaxCount() - s.getCount());
                s.increment(n);
                out.decrement(n);
                setStack(i, s);
            }
        }
        if (!out.isEmpty()) A3Industry.pushOutput(world, pos, out);
    }

    public String statusLine() {
        A3Recipes.AssemblyRecipe r = current();
        if (r == null) return "§7无可用配方";
        A3Tech tech = world instanceof ServerWorld sw ? A3Tech.get(sw) : null;
        boolean unlocked = tech != null && tech.has(r.tech);
        return "§b[装配器] §f" + r.label()
                + " §7| 功率 §f" + Units.power(r.minKw)
                + " §7| 耗时 §f" + Units.fmt(r.ticks / 20.0) + " s"
                + " §7| 科技 §f" + (unlocked ? "§a已解锁" : "§c未解锁(" + r.tech + ")")
                + " §7| 进度 §f" + (progress > 0 ? Units.fmt(progress * 100.0 / r.ticks, 0) + "%" : "待料")
                + " §7| 电网 §f" + Units.power(lastPowerKw);
    }
}
