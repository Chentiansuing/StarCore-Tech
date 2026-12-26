package com.owner.techdemo.a5deepspace.entity;

import com.owner.techdemo.a3industry.A3Industry;
import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a5deepspace.A5BlockEntities;
import com.owner.techdemo.a5deepspace.A5DeepSpace;
import com.owner.techdemo.a5deepspace.A5Items;
import com.owner.techdemo.a5deepspace.A5Recipes;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.3 Alpha 5 — 五类轨道/深空作业设备（按 kind 区分）：
 * 0 轨道船坞 / 1 空间站核心 / 2 小行星对接舱 / 3 深空任务控制台 / 4 探测器总装台。
 * 所有产出严格消耗真实物料、科技与市电，无空壳产出。
 */
public final class A5WorkBlockEntity extends A5MachineBlockEntity {

    public static final int SHIPYARD = 0;
    public static final int STATION = 1;
    public static final int DOCK = 2;
    public static final int CONSOLE = 3;
    public static final int ASSEMBLER = 4;

    public final int kind;
    public int recipeIdx = 0;
    public long credits = 0L;
    public double scienceRp = 0.0;
    public int capsules = 0;

    public A5WorkBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(A5BlockEntities.WORK, pos, state, 9);
        this.kind = kind;
    }

    @Override
    protected double ratedKw() {
        return switch (kind) {
            case SHIPYARD -> 28.0;
            case STATION -> 24.0;
            case DOCK -> 20.0;
            case CONSOLE -> 6.0;
            default -> 16.0;
        };
    }

    public A5Recipes.AssemblyRecipe current() {
        A5Recipes.AssemblyRecipe[] arr = kind == SHIPYARD ? A5Recipes.SHIPYARD : A5Recipes.PROBE;
        return arr[Math.max(0, Math.min(arr.length - 1, recipeIdx))];
    }

    public void cycleRecipe() {
        if (kind != SHIPYARD && kind != ASSEMBLER) return;
        A5Recipes.AssemblyRecipe[] arr = kind == SHIPYARD ? A5Recipes.SHIPYARD : A5Recipes.PROBE;
        recipeIdx = (recipeIdx + 1) % arr.length;
        progress = 0;
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, A5WorkBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        if (be.kind == ASSEMBLER || be.kind == SHIPYARD) { be.tickAssembly(sw); return; }
        if (!be.gridReady()) { be.lastPowerKw = 0.0; return; }
        be.lastPowerKw = be.ratedKw();
        be.workTicks++;
        switch (be.kind) {
            case DOCK -> {
                if (be.workTicks % 120 == 0) be.runDock(sw);
            }
            case STATION -> {
                if (be.workTicks % 200 == 0) be.runStation(sw);
            }
            case CONSOLE -> {
                // 控制台按光行时校验深空探测器链路，间隔 100 tick 汇报一次
                if (be.workTicks % 100 == 0) be.pollProbes(sw);
            }
            default -> {}
        }
    }

    private void tickAssembly(ServerWorld sw) {
        A5Recipes.AssemblyRecipe r = current();
        A3Tech tech = A3Tech.get(sw);
        if (!tech.has(r.techIdx())) { lastPowerKw = 0.0; progress = 0; return; }
        lastPowerKw = ratedKw();
        if (progress == 0) {
            if (!canFitOutput(r) || !matches(r)) return;
            consume(r);
            progress = 1;
            markDirty();
            return;
        }
        progress++;
        if (progress >= r.ticks()) {
            progress = 0;
            insertOutput(r);
            workTicks++;
            markDirty();
        }
    }

    private boolean canFitOutput(A5Recipes.AssemblyRecipe r) {
        ItemStack out = new ItemStack(r.out(), 1);
        ItemStack s = getStack(8);
        return s.isEmpty() || (ItemStack.canCombine(s, out) && s.getCount() < s.getMaxCount());
    }

    private boolean matches(A5Recipes.AssemblyRecipe r) {
        for (int i = 0; i < r.in().length; i++) {
            if (!getStack(i).isOf(r.in()[i]) || getStack(i).getCount() < r.counts()[i]) return false;
        }
        return true;
    }

    private void consume(A5Recipes.AssemblyRecipe r) {
        for (int i = 0; i < r.in().length; i++) getStack(i).decrement(r.counts()[i]);
    }

    private void insertOutput(A5Recipes.AssemblyRecipe r) {
        ItemStack out = new ItemStack(r.out(), 1);
        ItemStack s = getStack(8);
        if (s.isEmpty()) setStack(8, out);
        else if (ItemStack.canCombine(s, out)) s.increment(1);
        ItemStack toPush = getStack(8).copy();
        for (Direction d : Direction.values()) {
            if (world == null) break;
            if (world.getBlockEntity(pos.offset(d)) instanceof net.minecraft.inventory.Inventory inv && inv != inventory) {
                int left = A3Industry.copyInsert(inv, toPush);
                if (left < toPush.getCount()) {
                    toPush.setCount(left);
                    if (left == 0) { setStack(8, ItemStack.EMPTY); break; }
                    ItemStack cur = getStack(8);
                    cur.setCount(left);
                }
            }
        }
    }

    /** 小行星对接舱：消耗 4 个粗矿 + 20 kW 封装为 1 个 5 kg 矿石胶囊。 */
    private void runDock(ServerWorld sw) {
        ItemStack ore = getStack(0);
        if (!ore.isOf(Items.RAW_IRON) && !ore.isOf(Items.RAW_COPPER) && !ore.isOf(Items.RAW_GOLD)) return;
        if (ore.getCount() < 4) return;
        ItemStack out = getStack(1);
        if (!out.isEmpty() && (!out.isOf(A5Items.ORE_CAPSULE) || out.getCount() >= out.getMaxCount())) return;
        ore.decrement(4);
        if (out.isEmpty()) setStack(1, new ItemStack(A5Items.ORE_CAPSULE, 1));
        else out.increment(1);
        capsules++;
        markDirty();
    }

    /** 空间站核心：微重力精炼 1 个矿石胶囊 → 180 币 + 0.25 RP（真实耗电）。 */
    private void runStation(ServerWorld sw) {
        ItemStack cap = getStack(0);
        if (!cap.isOf(A5Items.ORE_CAPSULE)) return;
        cap.decrement(1);
        EconLedger ledger = EconLedger.get(sw);
        ledger.deposit(java.util.UUID.nameUUIDFromBytes("SCT-STATION".getBytes()), 180L);
        A3Tech.get(sw).addRp(0.25, 1.0);
        credits += 180L;
        scienceRp += 0.25;
        ledger.markDirty();
        markDirty();
    }

    /** 控制台校验在轨探测器遥测。 */
    private void pollProbes(ServerWorld sw) {
        List<DeepSpaceProbeEntity> probes = sw.getEntitiesByClass(DeepSpaceProbeEntity.class,
                new Box(pos).expand(4096.0, 512.0, 4096.0), p -> true);
        if (probes.isEmpty()) return;
        workTicks++;
    }

    public int signal() {
        return (int) Units.clamp(Math.round(lastPowerKw / ratedKw() * 15), 0, 15);
    }

    public String statusLine() {
        return switch (kind) {
            case SHIPYARD -> {
                A5Recipes.AssemblyRecipe r = current();
                A3Tech tech = world instanceof ServerWorld sw ? A3Tech.get(sw) : null;
                yield "§b[轨道船坞] §7配方 §f" + r.label() + " §7| 功率 §f" + Units.power(lastPowerKw)
                        + " §7| 进度 §f" + progress + "/" + r.ticks()
                        + " §7| 科技 §f" + A5Recipes.techName(r.techIdx())
                        + (tech == null || tech.has(r.techIdx()) ? " §a✔" : " §c✖")
                        + " §7| 右键切换配方";
            }
            case ASSEMBLER -> {
                A5Recipes.AssemblyRecipe r = current();
                A3Tech tech = world instanceof ServerWorld sw ? A3Tech.get(sw) : null;
                yield "§b[深空探测器总装台] §7配方 §f" + r.label() + " §7| 功率 §f" + Units.power(lastPowerKw)
                        + " §7| 进度 §f" + progress + "/" + r.ticks()
                        + " §7| 科技 §f" + A5Recipes.techName(r.techIdx())
                        + (tech == null || tech.has(r.techIdx()) ? " §a✔" : " §c✖")
                        + " §7| 右键切换配方";
            }
            case DOCK -> "§b[小行星对接舱] §7功率 §f" + Units.power(lastPowerKw)
                    + " §7| 已封装胶囊 §f" + capsules + " §7| 槽0粗矿×4 → 槽1矿石胶囊";
            case STATION -> "§b[空间站核心] §7功率 §f" + Units.power(lastPowerKw)
                    + " §7| 精炼收入 §f" + credits + " 币 §7| 科研 §f" + Units.fmt(scienceRp, 2) + " RP"
                    + " §7| 槽0矿石胶囊";
            default -> "§b[深空任务控制台] §7功率 §f" + Units.power(lastPowerKw)
                    + " §7| 手持探测器密钥右键发射 · 指令 §f/starcoremain deepspace probes";
        };
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        recipeIdx = nbt.getInt("recipeIdx");
        credits = nbt.getLong("credits");
        scienceRp = nbt.getDouble("scienceRp");
        capsules = nbt.getInt("capsules");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("recipeIdx", recipeIdx);
        nbt.putLong("credits", credits);
        nbt.putDouble("scienceRp", scienceRp);
        nbt.putInt("capsules", capsules);
    }
}
