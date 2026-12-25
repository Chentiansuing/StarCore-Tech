package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.A3Industry;
import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.A4BlockEntities;
import com.owner.techdemo.a4space.A4Recipes;
import com.owner.techdemo.a4space.A4Space;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.3 Alpha 4 — 五类轨道工业设备（按 kind 区分）：
 * 0 火箭总装架 / 1 轨道中继上行站 / 2 遥感地面站 / 3 微重力解算站 / 4 轨道升降机锚站。
 * 全部按真实市电功率、物料与卫星数据结算，无凭空产出。
 */
public final class A4WorkBlockEntity extends A4MachineBlockEntity {

    public static final int ASSEMBLER = 0;
    public static final int RELAY = 1;
    public static final int OBSERVER = 2;
    public static final int LAB = 3;
    public static final int TETHER = 4;

    public final int kind;
    public int recipeIdx = 0;
    public long credits = 0L;
    public double scienceRp = 0.0;
    public int deliveredKwh1000 = 0;

    public A4WorkBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(A4BlockEntities.WORK, pos, state, 9);
        this.kind = kind;
    }

    @Override
    protected double ratedKw() {
        return switch (kind) {
            case ASSEMBLER -> 14.0;
            case RELAY -> 2.0;
            case OBSERVER -> 3.0;
            case LAB -> 3.0;
            case TETHER -> 24.0;
            default -> 4.0;
        };
    }

    public void cycleRecipe() {
        if (kind != ASSEMBLER) return;
        recipeIdx = (recipeIdx + 1) % A4Recipes.ASSEMBLY.length;
        progress = 0;
        markDirty();
    }

    public A4Recipes.AssemblyRecipe current() {
        return kind == ASSEMBLER
                ? A4Recipes.ASSEMBLY[Math.max(0, Math.min(A4Recipes.ASSEMBLY.length - 1, recipeIdx))] : null;
    }

    public static void tick(World world, BlockPos pos, BlockState state, A4WorkBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        if (be.kind == ASSEMBLER) { be.tickAssembler(sw); return; }
        boolean power = be.gridReady();
        be.lastPowerKw = power ? be.ratedKw() : 0.0;
        if (!power) return;
        be.workTicks++;
        switch (be.kind) {
            case RELAY -> be.chargeLinked(sw, 0.002);
            case TETHER -> {
                be.chargeLinked(sw, 0.006);
                if (be.workTicks % 200 == 0) be.runFreight(sw);
            }
            case OBSERVER -> {
                if (be.workTicks % 100 == 0) be.runObserver(sw);
            }
            case LAB -> {
                if (be.workTicks % 100 == 0) be.runLab(sw);
            }
            default -> {}
        }
    }

    private void tickAssembler(ServerWorld sw) {
        A4Recipes.AssemblyRecipe r = current();
        if (r == null) return;
        A3Tech tech = A3Tech.get(sw);
        if (!tech.has(r.techIdx())) {
            lastPowerKw = 0; progress = 0; return;
        }
        lastPowerKw = ratedKw();
        if (progress == 0) {
            if (!canFitOutput(r)) return;
            if (!matches(r)) return;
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

    private boolean canFitOutput(A4Recipes.AssemblyRecipe r) {
        ItemStack out = new ItemStack(r.out(), 1);
        ItemStack s = getStack(8);
        return s.isEmpty() || (ItemStack.canCombine(s, out) && s.getCount() < s.getMaxCount());
    }

    private boolean matches(A4Recipes.AssemblyRecipe r) {
        for (int i = 0; i < r.in().length; i++) {
            if (!getStack(i).isOf(r.in()[i]) || getStack(i).getCount() < r.counts()[i]) return false;
        }
        return true;
    }

    private void consume(A4Recipes.AssemblyRecipe r) {
        for (int i = 0; i < r.in().length; i++) getStack(i).decrement(r.counts()[i]);
    }

    private void insertOutput(A4Recipes.AssemblyRecipe r) {
        ItemStack out = new ItemStack(r.out(), 1);
        ItemStack s = getStack(8);
        if (s.isEmpty()) setStack(8, out);
        else if (ItemStack.canCombine(s, out)) s.increment(1);
        // 自动推入相邻容器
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

    /** 把市电按 1 tick = 0.001 h 真实转换为在轨卫星电芯 kWh。 */
    private void chargeLinked(ServerWorld sw, double kwhPerSat) {
        List<SatelliteEntity> sats = linkedSatellites(sw);
        if (sats.isEmpty()) return;
        double kwh = kwhPerSat * ratedKw() / 2.0;
        for (SatelliteEntity sat : sats) {
            double got = sat.charge(kwh);
            if (got > 0) deliveredKwh1000 += (int) Math.round(got * 1000.0);
        }
    }

    private List<SatelliteEntity> linkedSatellites(ServerWorld sw) {
        return sw.getEntitiesByClass(SatelliteEntity.class,
                new Box(pos).expand(80.0, 256.0, 80.0), s -> s.linked && s.energyKwh >= 0.0);
    }

    /** 遥感地面站：1 单位遥感数据 → 50 企业币。 */
    private void runObserver(ServerWorld sw) {
        EconLedger ledger = EconLedger.get(sw);
        for (SatelliteEntity sat : linkedSatellites(sw)) {
            if (sat.payload != A4Space.PAYLOAD_OBSERVER || sat.dataUnits < 1.0) continue;
            sat.dataUnits -= 1.0;
            long pay = 50L;
            if (sat.ownerUuid != null) ledger.deposit(sat.ownerUuid, pay);
            sat.paidCoins += pay;
            credits += pay;
            ledger.markDirty();
        }
    }

    /** 微重力解算站：1 单位实验数据 → 0.5 RP（真实依赖卫星在轨耗电）。 */
    private void runLab(ServerWorld sw) {
        A3Tech tech = A3Tech.get(sw);
        for (SatelliteEntity sat : linkedSatellites(sw)) {
            if (sat.payload != A4Space.PAYLOAD_LAB || sat.dataUnits < 1.0) continue;
            sat.dataUnits -= 1.0;
            tech.addRp(0.5, 0.4);
            scienceRp += 0.5;
        }
    }

    /** 轨道升降机货运：消耗 1 件真实货物换 120 币货运收入。 */
    private void runFreight(ServerWorld sw) {
        ItemStack cargo = getStack(0);
        if (cargo.isEmpty() || linkedSatellites(sw).isEmpty()) return;
        cargo.decrement(1);
        EconLedger ledger = EconLedger.get(sw);
        ledger.deposit(java.util.UUID.nameUUIDFromBytes("SCT-ORBIT".getBytes()), 120L);
        credits += 120L;
        ledger.markDirty();
        markDirty();
    }

    public int signal() {
        if (kind == ASSEMBLER) return (int) Units.clamp(Math.round(lastPowerKw / ratedKw() * 15), 0, 15);
        return (int) Units.clamp(Math.round(deliveredKwh1000 / 10.0) + (credits > 0 ? 5 : 0), 0, 15);
    }

    public String statusLine() {
        return switch (kind) {
            case ASSEMBLER -> {
                A4Recipes.AssemblyRecipe r = current();
                A3Tech tech = world instanceof ServerWorld sw ? A3Tech.get(sw) : null;
                yield "§b[火箭总装架] §7配方 §f" + (r == null ? "无" : r.label())
                        + " §7| 功率 §f" + Units.power(lastPowerKw)
                        + " §7| 进度 §f" + progress + "/" + (r == null ? 0 : r.ticks())
                        + " §7| 科技 §f" + (tech == null || r == null || tech.has(r.techIdx()) ? "已解锁" : "未解锁")
                        + " §7| 右键切换配方 · 潜行右键启停";
            }
            case RELAY -> "§b[轨道中继上行站] §7电耗 §f" + Units.power(lastPowerKw)
                    + " §7| 上行电量 §f" + Units.fmt(deliveredKwh1000 / 1000.0, 3) + " kWh";
            case OBSERVER -> "§b[遥感地面站] §7电耗 §f" + Units.power(lastPowerKw)
                    + " §7| 合同收入 §f" + credits + " 币";
            case LAB -> "§b[微重力解算站] §7电耗 §f" + Units.power(lastPowerKw)
                    + " §7| 解算产出 §f" + Units.fmt(scienceRp, 1) + " RP";
            default -> "§b[轨道升降机锚站] §7电耗 §f" + Units.power(lastPowerKw)
                    + " §7| 补能 §f" + Units.fmt(deliveredKwh1000 / 1000.0, 3) + " kWh"
                    + " §7| 货运收入 §f" + credits + " 币";
        };
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        recipeIdx = nbt.getInt("recipeIdx");
        credits = nbt.getLong("credits");
        scienceRp = nbt.getDouble("scienceRp");
        deliveredKwh1000 = nbt.getInt("deliveredKwh1000");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("recipeIdx", recipeIdx);
        nbt.putLong("credits", credits);
        nbt.putDouble("scienceRp", scienceRp);
        nbt.putInt("deliveredKwh1000", deliveredKwh1000);
    }
}
