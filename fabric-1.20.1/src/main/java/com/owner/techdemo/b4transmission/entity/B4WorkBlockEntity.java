package com.owner.techdemo.b4transmission.entity;

import com.owner.techdemo.b4transmission.B4Blocks;
import com.owner.techdemo.b4transmission.B4Transmission;
import com.owner.techdemo.b4transmission.PowerUnits;
import com.owner.techdemo.b4transmission.TransmissionMechanics;
import com.owner.techdemo.b4transmission.B4BlockEntities;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Beta 4 — 12 类机械传动工位：真实 SI 轴功率、扭矩、传动比、热功平衡与部件加工。 */
public final class B4WorkBlockEntity extends B4MachineBlockEntity {

    public double lastLossKw = 0.0;
    public double lastOutputRpm = 0.0;
    public double lastOutputTorqueNm = 0.0;
    public double lastStoredJ = 0.0;
    public double lastTempC = 25.0;
    public double genKw = 0.0;

    public B4WorkBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(B4BlockEntities.WORK, pos, state, 4);
        this.kind = kind;
    }

    public final int kind;

    @Override
    protected double ratedKw() {
        switch (kind) {
            case B4Transmission.SHAFT: return 2.64;
            case B4Transmission.GEAR: return 2.64;
            case B4Transmission.PLANETARY: return 2.64;
            case B4Transmission.BELT: return 2.64;
            case B4Transmission.CHAIN: return 2.64;
            case B4Transmission.CLUTCH: return 1.8;
            case B4Transmission.COUPLING: return 0.6;
            case B4Transmission.FLYWHEEL: return 0.9;
            case B4Transmission.BEARING: return 0.4;
            case B4Transmission.TURBINE: return 0.35;
            case B4Transmission.DYNO: return 3.2;
            default: return 0.5; // 离心调速器
        }
    }

    public int cycleTicks() { return 40; }

    private static Item item(String id) {
        return Registries.ITEM.get(new Identifier("starcoretech", id));
    }

    /** 极低门槛的机加工：投入对应金属材料，每 2 s 产出一件精密传动件。 */
    private void craftPart(ServerWorld sw) {
        ItemStack in = getStack(0);
        if (in.isEmpty()) return;
        String id = in.getItem().toString().replace("starcoretech:", "");
        String outId = null;
        switch (kind) {
            case B4Transmission.SHAFT:
                if (id.equals("t301a_steel_ingot")) outId = "b4t_steel_shaft";
                break;
            case B4Transmission.GEAR:
                if (id.equals("b4t_steel_shaft")) outId = "b4t_helical_gear";
                break;
            case B4Transmission.BELT:
                if (id.equals("f220b_seal")) outId = "b4t_v_belt";
                break;
            case B4Transmission.CHAIN:
                if (id.equals("b4t_helical_gear")) outId = "b4t_roller_chain";
                break;
            case B4Transmission.CLUTCH:
                if (id.equals("b4t_friction_disc")) outId = "b4t_friction_disc";
                break;
            case B4Transmission.BEARING:
                if (id.equals("t301a_steel_ingot")) outId = "b4t_ball_bearing";
                break;
            case B4Transmission.COUPLING:
                if (id.equals("b4t_steel_shaft")) outId = "b4t_torque_flange";
                break;
            default:
                break;
        }
        if (outId == null) return;
        ItemStack out = new ItemStack(item(outId));
        if (!pushOutput(out)) return;
        in.decrement(1);
        processedCount++;
    }

    @Override
    public String statusLine() {
        String label;
        switch (kind) {
            case B4Transmission.SHAFT: label = "主传动轴"; break;
            case B4Transmission.GEAR: label = "平行轴齿轮箱"; break;
            case B4Transmission.PLANETARY: label = "行星减速机"; break;
            case B4Transmission.BELT: label = "V 带传动"; break;
            case B4Transmission.CHAIN: label = "滚子链传动"; break;
            case B4Transmission.CLUTCH: label = "摩擦离合器"; break;
            case B4Transmission.COUPLING: label = "弹性联轴器"; break;
            case B4Transmission.FLYWHEEL: label = "飞轮储能"; break;
            case B4Transmission.BEARING: label = "重载轴承座"; break;
            case B4Transmission.TURBINE: label = "蒸汽轮机"; break;
            case B4Transmission.DYNO: label = "电力测功机"; break;
            default: label = "离心调速器"; break;
        }
        String extra = kind == B4Transmission.FLYWHEEL
                ? " §7| 储能 §f" + PowerUnits.joule(lastStoredJ)
                : kind == B4Transmission.GEAR || kind == B4Transmission.PLANETARY
                        ? " §7| 输出 §f" + PowerUnits.speedRot(lastOutputRpm)
                        + " × " + PowerUnits.torque(lastOutputTorqueNm)
                        : kind == B4Transmission.TURBINE
                                ? " §7| 并网 §f" + PowerUnits.kilowatt(genKw)
                                : kind == B4Transmission.BEARING
                                        ? " §7| 油温 §f" + PowerUnits.tempC(lastTempC)
                                        : "";
        return "§b[" + label + "] §7" + (enabled ? (tripped ? "§c跳闸" : "§a运行") : "§7停止")
                + " §7| 轴功率 §f" + PowerUnits.kilowatt(lastPowerKw)
                + " §7| 损耗 §f" + PowerUnits.kilowatt(lastLossKw) + extra;
    }

    @Override
    public int signal() {
        if (kind == B4Transmission.GOVERNOR) {
            double force = TransmissionMechanics.governorForce(
                    B4Transmission.GOVERNOR_MASS, B4Transmission.GOVERNOR_R, lastRpm);
            return (int) com.owner.techdemo.a3industry.Units.clamp(Math.round(force / 90.0 * 15), 0, 15);
        }
        return super.signal();
    }

    /** 蒸汽轮机作为市电电源并网：把热网抽出的热量按真实焓降效率转为 220 V 电能。 */
    @Override
    public double mainsSourceEmf(World world, BlockPos pos) {
        return enabled && kind == B4Transmission.TURBINE && genKw > 0.001 ? MainsGrid.NOMINAL_V : 0.0;
    }

    @Override
    public double mainsSourceAmps(World world, BlockPos pos) {
        return enabled && kind == B4Transmission.TURBINE && genKw > 0.001
                ? genKw * 1000.0 / MainsGrid.NOMINAL_V : 0.0;
    }

    public static void tick(World world, BlockPos pos, BlockState state, B4WorkBlockEntity be) {
        if (world.isClient) return;
        if (!be.enabled || !be.gridReady()) {
            be.lastPowerKw = 0.0;
            be.genKw = 0.0;
            return;
        }
        ServerWorld sw = (ServerWorld) world;
        be.progress++;
        if (be.progress < be.cycleTicks()) return;
        be.progress = 0;
        be.doWork(sw);
        be.markDirty();
    }

    private void doWork(ServerWorld sw) {
        double inKw = ratedKw();
        double torque = B4Transmission.BASE_TORQUE;
        double rpm = B4Transmission.BASE_RPM;
        double outRpm = rpm;
        double outTorque = torque;
        double lossKw = 0.0;

        switch (kind) {
            case B4Transmission.SHAFT: {
                double tf = TransmissionMechanics.bearingFrictionTorque(
                        B4Transmission.BEARING_MU, B4Transmission.BEARING_LOAD_N, B4Transmission.BEARING_JOURNAL_R);
                double lossW = TransmissionMechanics.bearingLossW(tf, rpm);
                lossKw = lossW / 1000.0;
                outTorque = Math.max(0, torque - tf);
                dumpHeat(sw, pos, lossW * B4Transmission.SECONDS_PER_TICK / 1000.0);
                break;
            }
            case B4Transmission.GEAR: {
                double i = TransmissionMechanics.gearRatio(B4Transmission.GEAR_Z1, B4Transmission.GEAR_Z2);
                outRpm = TransmissionMechanics.gearOutRpm(rpm, i);
                outTorque = TransmissionMechanics.gearOutTorque(torque, i, B4Transmission.GEAR_EFF);
                double inW = TransmissionMechanics.shaftPowerW(torque, rpm);
                double outW = TransmissionMechanics.shaftPowerW(outTorque, outRpm);
                lossKw = Math.max(0, (inW - outW) / 1000.0);
                dumpHeat(sw, pos, lossKw * B4Transmission.SECONDS_PER_TICK);
                break;
            }
            case B4Transmission.PLANETARY: {
                double i = TransmissionMechanics.planetaryRatio(
                        B4Transmission.PLANET_SUN, B4Transmission.PLANET_RING);
                outRpm = TransmissionMechanics.gearOutRpm(rpm, i);
                outTorque = TransmissionMechanics.gearOutTorque(torque, i, B4Transmission.PLANET_EFF);
                double inW = TransmissionMechanics.shaftPowerW(torque, rpm);
                double outW = TransmissionMechanics.shaftPowerW(outTorque, outRpm);
                lossKw = Math.max(0, (inW - outW) / 1000.0);
                dumpHeat(sw, pos, lossKw * B4Transmission.SECONDS_PER_TICK);
                break;
            }
            case B4Transmission.BELT: {
                double v = TransmissionMechanics.beltSpeed(rpm, B4Transmission.BELT_R1);
                outRpm = TransmissionMechanics.beltOutRpm(rpm, B4Transmission.BELT_R1,
                        B4Transmission.BELT_R2, B4Transmission.BELT_SLIP);
                outTorque = torque * (B4Transmission.BELT_R2 / B4Transmission.BELT_R1)
                        * (1 - B4Transmission.BELT_SLIP);
                lossKw = inKw * (B4Transmission.BELT_SLIP + 0.012);
                dumpHeat(sw, pos, lossKw * B4Transmission.SECONDS_PER_TICK);
                break;
            }
            case B4Transmission.CHAIN: {
                double v = TransmissionMechanics.chainSpeed(rpm, B4Transmission.CHAIN_Z1, B4Transmission.CHAIN_PITCH);
                double i = TransmissionMechanics.gearRatio(B4Transmission.CHAIN_Z1, B4Transmission.CHAIN_Z2);
                outRpm = TransmissionMechanics.gearOutRpm(rpm, i);
                outTorque = TransmissionMechanics.gearOutTorque(torque, i, B4Transmission.CHAIN_EFF);
                lossKw = inKw * (1 - B4Transmission.CHAIN_EFF);
                dumpHeat(sw, pos, lossKw * B4Transmission.SECONDS_PER_TICK);
                break;
            }
            case B4Transmission.CLUTCH: {
                double maxT = TransmissionMechanics.clutchTorque(B4Transmission.CLUTCH_MU,
                        B4Transmission.CLUTCH_FORCE, B4Transmission.CLUTCH_R, B4Transmission.CLUTCH_SURFACES);
                outTorque = Math.min(torque, maxT);
                lossKw = Math.max(0, inKw - TransmissionMechanics.shaftPowerW(outTorque, rpm) / 1000.0);
                dumpHeat(sw, pos, lossKw * B4Transmission.SECONDS_PER_TICK);
                break;
            }
            case B4Transmission.COUPLING: {
                double twist = TransmissionMechanics.couplingTwistRad(torque, B4Transmission.COUPLING_K_NM_RAD);
                lossKw = inKw * 0.004;
                outTorque = torque - twist * 2.0;
                break;
            }
            case B4Transmission.FLYWHEEL: {
                double inertia = TransmissionMechanics.flywheelInertia(
                        B4Transmission.FLYWHEEL_MASS, B4Transmission.FLYWHEEL_R);
                lastStoredJ = TransmissionMechanics.flywheelEnergy(inertia, rpm);
                lossKw = inKw * 0.006;
                break;
            }
            case B4Transmission.BEARING: {
                double tf = TransmissionMechanics.bearingFrictionTorque(
                        B4Transmission.BEARING_MU, B4Transmission.BEARING_LOAD_N, B4Transmission.BEARING_JOURNAL_R);
                double lossW = TransmissionMechanics.bearingLossW(tf, rpm);
                lossKw = lossW / 1000.0;
                int got = consumeFluid(sw, pos, "coolant", 4);
                double flow = got > 0 ? B4Transmission.BEARING_OIL_FLOW * (got / 4.0)
                        : B4Transmission.BEARING_OIL_FLOW * 0.25;
                lastTempC = 25.0 + TransmissionMechanics.oilTempRiseK(lossW, flow, B4Transmission.OIL_CP);
                dumpHeat(sw, pos, lossKw * B4Transmission.SECONDS_PER_TICK);
                break;
            }
            case B4Transmission.TURBINE: {
                // 热网真实抽热 → 蒸汽轮机轴功率 → 220 V 并网发电
                double heatKj = drawHeat(sw, pos, 420.0);
                double inletW = heatKj / B4Transmission.SECONDS_PER_TICK * 1000.0;
                double shaftW = inletW * B4Transmission.TURBINE_INTERNAL_EFF * B4Transmission.TURBINE_MECH_EFF;
                genKw = Math.min(12.0, shaftW / 1000.0);
                lastPowerKw = genKw;
                lossKw = Math.max(0, shaftW / 1000.0 - genKw);
                inKw = inletW / 1000.0;
                outTorque = TransmissionMechanics.torqueNm(shaftW, B4Transmission.BASE_RPM);
                rpm = B4Transmission.BASE_RPM;
                dumpHeat(sw, pos, heatKj * (1 - B4Transmission.TURBINE_INTERNAL_EFF * B4Transmission.TURBINE_MECH_EFF));
                processedCount += genKw * B4Transmission.HOURS_PER_TICK;
                break;
            }
            case B4Transmission.DYNO: {
                // 测功机吸收轴功率并全部转为热网热量（能量守恒）
                double absorbW = TransmissionMechanics.shaftPowerW(torque, rpm);
                lossKw = absorbW / 1000.0;
                dumpHeat(sw, pos, absorbW * B4Transmission.SECONDS_PER_TICK / 1000.0);
                break;
            }
            default: {
                // 离心调速器：飞球离心力与额定转速比较，输出红石控制信号
                double force = TransmissionMechanics.governorForce(
                        B4Transmission.GOVERNOR_MASS, B4Transmission.GOVERNOR_R, rpm);
                lossKw = inKw * 0.01;
                outRpm = rpm * (1.0 - Math.min(0.08, force / 20000.0));
                break;
            }
        }

        if (kind != B4Transmission.TURBINE) {
            lastPowerKw = inKw;
            genKw = 0.0;
        }
        lastTorqueNm = outTorque;
        lastRpm = rpm;
        lastOutputRpm = outRpm;
        lastOutputTorqueNm = outTorque;
        lastLossKw = lossKw;
        processedCount++;
        craftPart(sw);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        lastLossKw = nbt.getDouble("lastLossKw");
        lastOutputRpm = nbt.getDouble("lastOutputRpm");
        lastOutputTorqueNm = nbt.getDouble("lastOutputTorqueNm");
        lastStoredJ = nbt.getDouble("lastStoredJ");
        lastTempC = nbt.getDouble("lastTempC");
        genKw = nbt.getDouble("genKw");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("lastLossKw", lastLossKw);
        nbt.putDouble("lastOutputRpm", lastOutputRpm);
        nbt.putDouble("lastOutputTorqueNm", lastOutputTorqueNm);
        nbt.putDouble("lastStoredJ", lastStoredJ);
        nbt.putDouble("lastTempC", lastTempC);
        nbt.putDouble("genKw", genKw);
    }
}
