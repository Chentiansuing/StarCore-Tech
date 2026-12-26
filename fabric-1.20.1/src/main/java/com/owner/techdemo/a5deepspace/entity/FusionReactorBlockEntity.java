package com.owner.techdemo.a5deepspace.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a5deepspace.A5BlockEntities;
import com.owner.techdemo.a5deepspace.A5DeepSpace;
import com.owner.techdemo.a5deepspace.A5Items;
import com.owner.techdemo.a5deepspace.DeepSpaceMechanics;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.thermal301a.Thermal301a;
import com.owner.techdemo.thermal301a.ThermalGrid;
import com.owner.techdemo.thermal301a.ThermalNode;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 5 — D-T 磁约束聚变托卡马克。
 *
 * <p>能量完全守恒：点火需外部市电 12 kW 持续 40 tick；随后每循环真实消耗 8 支氘棒 +
 * 8 支氚棒（0.12 mol 反应对），按 ²H + ³H → ⁴He + n + 17.6 MeV 释放
 * {@link DeepSpaceMechanics#dtJoulePerMol()} 的能量，42% 经热电转换并网（220 V），
 * 58% 作为排热注入邻接热网；若邻接热网已满，则如实计入「真空辐射排热损失」而非凭空消失或凭空发电。
 */
public final class FusionReactorBlockEntity extends A5MachineBlockEntity implements ThermalNode {

    /** 点火阶段时长 (tick) */
    public static final int IGNITION_TICKS = 40;
    /** 每循环消耗氘棒 / 氚棒数量 */
    public static final int FUEL_PER_CYCLE = 8;
    /** 运行时的辐射温度 (°C) */
    public static final double BURN_TEMP_C = 850.0;

    public boolean burning = false;
    public double lastHeatKj = 0.0;
    public double lastRadiatedKj = 0.0;
    public double totalElectricKwh = 0.0;
    public double totalHeatKj = 0.0;
    public int cycles = 0;

    public FusionReactorBlockEntity(BlockPos pos, BlockState state) {
        super(A5BlockEntities.FUSION_REACTOR, pos, state, 2);
    }

    /** 每循环热电转换发电量 (kWh)。 */
    public static double electricKwhPerCycle() {
        return DeepSpaceMechanics.dtKwhPerMol() * A5DeepSpace.MOL_PER_CELL * FUEL_PER_CYCLE
                * A5DeepSpace.FUSION_EFFICIENCY;
    }

    /** 每循环排热 (kJ)。 */
    public static double wasteKjPerCycle() {
        return DeepSpaceMechanics.dtJoulePerMol() * A5DeepSpace.MOL_PER_CELL * FUEL_PER_CYCLE
                * (1.0 - A5DeepSpace.FUSION_EFFICIENCY) / 1000.0;
    }

    /** 燃烧期间并网功率 (kW)。 */
    public static double burnPowerKw() {
        return electricKwhPerCycle() / (A5DeepSpace.FUSION_CYCLE_TICKS * MainsGrid.HOURS_PER_TICK);
    }

    @Override
    protected double ratedKw() {
        // 未燃烧时作为点火负载；燃烧时不再从市电取电
        return enabled && !burning ? A5DeepSpace.FUSION_IGNITION_KW : 0.0;
    }

    @Override
    public double mainsSourceEmf(World world, BlockPos pos) {
        return enabled && burning ? A5DeepSpace.FUSION_VOLTAGE : 0.0;
    }

    @Override
    public double mainsSourceAmps(World world, BlockPos pos) {
        return enabled && burning ? burnPowerKw() * 1000.0 / A5DeepSpace.FUSION_VOLTAGE : 0.0;
    }

    @Override public boolean thermalConducts(World world, BlockPos pos, Direction toward) { return true; }
    @Override public double sideTemperature(World world, BlockPos pos, Direction toward) { return thermalTemp(); }
    @Override public double thermalTemp() { return enabled && burning ? BURN_TEMP_C : Thermal301a.AMBIENT; }
    @Override public double thermalCapacity() { return 0.0; }

    public static void tick(World world, BlockPos pos, BlockState state, FusionReactorBlockEntity be) {
        if (world.isClient || !(world instanceof net.minecraft.server.world.ServerWorld sw)) return;
        if (!be.enabled) {
            be.burning = false;
            be.progress = 0;
            be.lastPowerKw = 0.0;
            be.lastHeatKj = 0.0;
            be.lastRadiatedKj = 0.0;
            return;
        }
        if (!be.burning) {
            // 点火阶段：真实消耗外部市电
            if (!be.gridReady()) {
                be.progress = 0;
                be.lastPowerKw = 0.0;
                return;
            }
            be.lastPowerKw = A5DeepSpace.FUSION_IGNITION_KW;
            be.progress++;
            if (be.progress >= IGNITION_TICKS) {
                if (be.getStack(0).isOf(A5Items.DEUTERIUM_CELL)
                        && be.getStack(1).isOf(A5Items.TRITIUM_CELL)
                        && be.getStack(0).getCount() >= FUEL_PER_CYCLE
                        && be.getStack(1).getCount() >= FUEL_PER_CYCLE) {
                    be.getStack(0).decrement(FUEL_PER_CYCLE);
                    be.getStack(1).decrement(FUEL_PER_CYCLE);
                    be.burning = true;
                    be.progress = 0;
                    be.cycles++;
                    be.markDirty();
                } else {
                    be.progress = 0;
                    be.lastPowerKw = 0.0;
                }
            }
            return;
        }

        // 燃烧阶段：按真实 D-T 能量释放发电并排热
        double kwhPerTick = electricKwhPerCycle() / A5DeepSpace.FUSION_CYCLE_TICKS;
        double heatPerTick = wasteKjPerCycle() / A5DeepSpace.FUSION_CYCLE_TICKS;
        be.lastPowerKw = burnPowerKw();
        be.totalElectricKwh += kwhPerTick;
        double injected = be.dumpHeat(sw, heatPerTick);
        be.lastHeatKj = injected;
        be.lastRadiatedKj = heatPerTick - injected;
        be.totalHeatKj += injected;
        be.workTicks++;
        be.progress++;
        if (be.progress >= A5DeepSpace.FUSION_CYCLE_TICKS) {
            be.burning = false;
            be.progress = 0;
            be.lastPowerKw = 0.0;
        }
        if (be.workTicks % 40 == 0) be.markDirty();
    }

    /** 向邻接热网注入排热；返回真实注入量 (kJ)，差额计入真空辐射。 */
    private double dumpHeat(net.minecraft.server.world.ServerWorld sw, double kj) {
        double left = kj;
        for (Direction d : Direction.values()) {
            BlockPos np = pos.offset(d);
            if (com.owner.techdemo.thermal301a.Thermal301aBlocks.isThermal(sw.getBlockState(np).getBlock())) {
                double put = ThermalGrid.at(sw, np).inject(sw, left);
                left -= put;
                if (left <= 1e-6) break;
            }
        }
        return kj - left;
    }

    /** 红石信号：燃烧时 15，点火阶段按比例输出。 */
    public int signal() {
        if (burning) return 15;
        return (int) Units.clamp(Math.round(15.0 * progress / IGNITION_TICKS), 0, 15);
    }

    public String statusLine() {
        return "§b[D-T 聚变托卡马克] §7状态 §f" + (burning ? "燃烧并网" : (progress > 0 ? "点火中" : "待机"))
                + " §7| 点火 §f" + Units.fmt(progress, 0) + "/" + IGNITION_TICKS
                + " §7| 周期 §f" + progress + "/" + A5DeepSpace.FUSION_CYCLE_TICKS
                + " §7| 输出 §f" + Units.power(lastPowerKw) + " @ " + Units.fmt(A5DeepSpace.FUSION_VOLTAGE, 0) + " V"
                + " §7| 排热 §f" + Units.energy(lastHeatKj)
                + " §7| 累计发电 §f" + Units.fmt(totalElectricKwh, 2) + " kWh"
                + " §7| 循环 §f" + cycles;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        burning = nbt.getBoolean("burning");
        lastHeatKj = nbt.getDouble("lastHeatKj");
        lastRadiatedKj = nbt.getDouble("lastRadiatedKj");
        totalElectricKwh = nbt.getDouble("totalElectricKwh");
        totalHeatKj = nbt.getDouble("totalHeatKj");
        cycles = nbt.getInt("cycles");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("burning", burning);
        nbt.putDouble("lastHeatKj", lastHeatKj);
        nbt.putDouble("lastRadiatedKj", lastRadiatedKj);
        nbt.putDouble("totalElectricKwh", totalElectricKwh);
        nbt.putDouble("totalHeatKj", totalHeatKj);
        nbt.putInt("cycles", cycles);
    }
}
