package com.owner.techdemo.a5deepspace.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a5deepspace.A5BlockEntities;
import com.owner.techdemo.a5deepspace.A5DeepSpace;
import com.owner.techdemo.a5deepspace.A5Items;
import com.owner.techdemo.a5deepspace.DeepSpaceMechanics;
import com.owner.techdemo.econ177a.EconLedger;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 5 — 太空电梯地面锚塔。
 *
 * <p>缆绳比强度需求 σ/ρ ≥ μ(1/R − 1/(R+h))（同步轨道约 47.4 MJ/kg），
 * 碳纳米管超导复合缆额定 60 MJ/kg；提升每 kg 货物消耗的真实电能等于
 * 该重力势积分 E = (σ/ρ)·m，按市电 36 kW 逐 tick 扣除，绝不凭空升空。
 */
public final class ElevatorAnchorBlockEntity extends A5MachineBlockEntity {

    public static final double RATED_KW = 36.0;
    public static final double CABLE_SPEC_J_KG = 60.0e6;
    public static final double LAMBDA_KG_M = 500.0;
    public static final double[] ALT_PRESETS_KM = { 2000.0, 35786.0, 60000.0, 100000.0 };
    public static final double J_PER_TICK = RATED_KW * 1000.0 * 3600.0 * MainsGrid.HOURS_PER_TICK;

    public double altKm = ALT_PRESETS_KM[1];
    public int altPreset = 1;
    public long liftTicks = 0;
    public long neededTicks = 0;
    public String cargoName = "";
    public double cargoKg = 0.0;
    public double energyJ = 0.0;
    public long lifts = 0;
    public long credits = 0L;
    public boolean overloaded = false;

    public ElevatorAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(A5BlockEntities.ELEVATOR_ANCHOR, pos, state, 2);
    }

    @Override protected double ratedKw() { return RATED_KW; }

    public double requiredSpecJkg() { return DeepSpaceMechanics.elevatorSpecificStrength(altKm * 1000.0); }
    public double tensionN() { return DeepSpaceMechanics.elevatorTension(altKm * 1000.0, LAMBDA_KG_M); }

    public void cycleAltitude() {
        altPreset = (altPreset + 1) % ALT_PRESETS_KM.length;
        altKm = ALT_PRESETS_KM[altPreset];
        overloaded = requiredSpecJkg() > CABLE_SPEC_J_KG;
        markDirty();
    }

    public static double cargoKg(Item item) {
        if (item == A5Items.ORE_CAPSULE) return 5.0;
        if (item == A5Items.SUPERCONDUCTOR) return 2.0;
        return 1.0;
    }

    public static void tick(World world, BlockPos pos, BlockState state, ElevatorAnchorBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        be.overloaded = be.requiredSpecJkg() > CABLE_SPEC_J_KG;
        if (!be.enabled || be.overloaded || !be.gridReady()) { be.lastPowerKw = 0.0; return; }
        be.lastPowerKw = RATED_KW;

        if (be.neededTicks <= 0) {
            ItemStack cargo = be.getStack(0);
            ItemStack cable = be.getStack(1);
            if (cargo.isEmpty() || !cable.isOf(A5Items.SUPERCONDUCTOR)) return;
            be.cargoKg = cargoKg(cargo.getItem());
            be.cargoName = cargo.getName().getString();
            be.energyJ = be.requiredSpecJkg() * be.cargoKg;
            be.neededTicks = Math.max(1L, (long) Math.ceil(be.energyJ / J_PER_TICK));
            be.liftTicks = 0;
            cargo.decrement(1);
            cable.decrement(1);
            be.markDirty();
        }

        be.liftTicks++;
        if (be.liftTicks >= be.neededTicks) {
            be.liftTicks = 0;
            be.neededTicks = 0;
            be.lifts++;
            long pay = Math.round(40.0 * be.cargoKg + be.altKm / 1000.0);
            EconLedger ledger = EconLedger.get(sw);
            ledger.deposit(java.util.UUID.nameUUIDFromBytes("SCT-ELEVATOR".getBytes()), pay);
            be.credits += pay;
            ledger.markDirty();
            be.markDirty();
        }
    }

    public int signal() {
        if (overloaded) return 0;
        if (neededTicks <= 0) return 5;
        return (int) Units.clamp(Math.round(15.0 * liftTicks / Math.max(1L, neededTicks)), 0, 15);
    }

    public String statusLine() {
        return "§b[太空电梯锚塔] §7高度 §f" + Units.fmt(altKm, 0) + " km"
                + " §7| 比强度需求 §f" + Units.fmt(requiredSpecJkg() / 1e6, 2)
                + " / " + Units.fmt(CABLE_SPEC_J_KG / 1e6, 0) + " MJ/kg"
                + " §7| 缆绳张力 §f" + Units.fmt(tensionN() / 1e6, 2) + " MN"
                + " §7| 状态 §f" + (overloaded ? "§c超载" : "正常")
                + " §7| 提升 §f" + (neededTicks > 0 ? cargoName + " " + Units.fmt(liftTicks, 0) + "/" + neededTicks : "待装货")
                + " §7| 累计 §f" + lifts + " 次 / " + credits + " 币"
                + " §7| 右键切换高度 · 槽0货物 槽1超导带材";
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        altKm = nbt.getDouble("altKm");
        altPreset = (int) Units.clamp(nbt.getInt("altPreset"), 0, ALT_PRESETS_KM.length - 1);
        liftTicks = nbt.getLong("liftTicks");
        neededTicks = nbt.getLong("neededTicks");
        cargoName = nbt.getString("cargoName");
        cargoKg = nbt.getDouble("cargoKg");
        energyJ = nbt.getDouble("energyJ");
        lifts = nbt.getLong("lifts");
        credits = nbt.getLong("credits");
        overloaded = nbt.getBoolean("overloaded");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("altKm", altKm);
        nbt.putInt("altPreset", altPreset);
        nbt.putLong("liftTicks", liftTicks);
        nbt.putLong("neededTicks", neededTicks);
        nbt.putString("cargoName", cargoName);
        nbt.putDouble("cargoKg", cargoKg);
        nbt.putDouble("energyJ", energyJ);
        nbt.putLong("lifts", lifts);
        nbt.putLong("credits", credits);
        nbt.putBoolean("overloaded", overloaded);
    }
}
