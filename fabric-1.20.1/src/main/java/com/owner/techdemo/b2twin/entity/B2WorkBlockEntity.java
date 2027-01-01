package com.owner.techdemo.b2twin.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.A6Semiconductor;
import com.owner.techdemo.b1integration.B1Items;
import com.owner.techdemo.b2twin.B2Items;
import com.owner.techdemo.b2twin.B2Twin;
import com.owner.techdemo.b2twin.TwinMechanics;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** 1.3 Beta 2 — 10 类预测性维护工位：振动/热像/频谱/超声/油液/PID/备件/追溯/SPC/OPC UA。 */
public final class B2WorkBlockEntity extends B2MachineBlockEntity {

    public static final UUID ORDER_ACCOUNT =
            UUID.nameUUIDFromBytes("starcoretech:b2_opcua".getBytes(StandardCharsets.UTF_8));

    public final int kind;
    public double pidIntegral = 0.0;
    public double pidLastError = 0.0;
    public double alarmCount = 0.0;

    public B2WorkBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(com.owner.techdemo.b2twin.B2BlockEntities.WORK, pos, state, 4);
        this.kind = kind;
    }

    @Override
    protected double ratedKw() {
        switch (kind) {
            case B2Twin.VIB_SENSOR: return B2Twin.VIB_KW;
            case B2Twin.IR_CAMERA: return B2Twin.IR_KW;
            case B2Twin.FFT_ANALYZER: return B2Twin.FFT_KW;
            case B2Twin.ULTRASONIC: return B2Twin.US_KW;
            case B2Twin.OIL_ANALYZER: return B2Twin.OIL_KW;
            case B2Twin.PID_CONTROLLER: return B2Twin.PID_KW;
            case B2Twin.SPARES_CRANE: return B2Twin.SPARES_KW;
            case B2Twin.BATCH_TRACER: return B2Twin.TRACE_KW;
            case B2Twin.SPC_STATION: return B2Twin.SPC_KW;
            default: return B2Twin.OPCUA_KW;
        }
    }

    public int cycleTicks() {
        switch (kind) {
            case B2Twin.VIB_SENSOR: return 20;      // 1 s 采样窗
            case B2Twin.IR_CAMERA: return 40;       // 2 s 热像积分
            case B2Twin.FFT_ANALYZER: return 60;    // 3 s 1024 点 FFT
            case B2Twin.ULTRASONIC: return 40;      // 2 s 脉冲回波
            case B2Twin.OIL_ANALYZER: return 100;   // 5 s 铁谱采样
            case B2Twin.PID_CONTROLLER: return 10;  // 0.5 s 控制周期
            case B2Twin.SPARES_CRANE: return 200;   // 10 s 备件出库
            case B2Twin.BATCH_TRACER: return 80;    // 4 s 批次登记
            case B2Twin.SPC_STATION: return 70;     // 3.5 s 过程抽检
            default: return 400;                    // 20 s OPC UA 订单周期
        }
    }

    @Override
    public String statusLine() {
        String label;
        switch (kind) {
            case B2Twin.VIB_SENSOR: label = "三轴振动监测仪"; break;
            case B2Twin.IR_CAMERA: label = "红外热像仪"; break;
            case B2Twin.FFT_ANALYZER: label = "轴承频谱分析仪"; break;
            case B2Twin.ULTRASONIC: label = "超声探伤仪"; break;
            case B2Twin.OIL_ANALYZER: label = "油液铁谱分析仪"; break;
            case B2Twin.PID_CONTROLLER: label = "PID 闭环控制器"; break;
            case B2Twin.SPARES_CRANE: label = "备件立体库"; break;
            case B2Twin.BATCH_TRACER: label = "批次追溯终端"; break;
            case B2Twin.SPC_STATION: label = "六西格玛 SPC 工位"; break;
            default: label = "OPC UA 实时网关"; break;
        }
        String suffix = kind == B2Twin.SPC_STATION
                ? " §7| C_pk §f" + Units.fmt(TwinMechanics.processCpk(
                        B2Twin.SPC_USL, B2Twin.SPC_LSL, lastReading, B2Twin.SPC_SIGMA))
                : kind == B2Twin.VIB_SENSOR
                        ? " §7| ISO 10816 §f" + TwinMechanics.iso10816Grade(lastReading) + " 级"
                        : kind == B2Twin.OPCUA_GATEWAY
                                ? " §7| 国库结算 §f" + Units.fmt(processedCount) + " 单"
                                : kind == B2Twin.PID_CONTROLLER
                                        ? " §7| 积分项 §f" + Units.fmt(pidIntegral)
                                        : "";
        return "§b[" + label + "] §7" + (enabled ? (tripped ? "§c跳闸" : "§a运行") : "§7停止")
                + " §7| 功率 §f" + Units.power(lastPowerKw)
                + " §7| 读数 §f" + Units.fmt(lastReading)
                + " §7| 报警 §f" + Units.fmt(alarmCount) + suffix;
    }

    @Override
    public int signal() {
        if (kind == B2Twin.VIB_SENSOR) {
            return (int) Units.clamp(Math.round(lastReading / B2Twin.VIB_ALARM_MMS * 15), 0, 15);
        }
        if (kind == B2Twin.PID_CONTROLLER) {
            return (int) Units.clamp(Math.round(Math.abs(lastReading) / 10.0 * 15), 0, 15);
        }
        return super.signal();
    }

    public static void tick(World world, BlockPos pos, BlockState state, B2WorkBlockEntity be) {
        if (world.isClient) return;
        if (!be.enabled || !be.gridReady()) { be.lastPowerKw = 0.0; return; }
        be.lastPowerKw = be.ratedKw();
        be.workTicks++;
        be.progress++;
        if (be.progress < be.cycleTicks()) return;
        be.progress = 0;
        be.doWork((ServerWorld) world);
        be.markDirty();
    }

    private void doWork(ServerWorld sw) {
        switch (kind) {
            case B2Twin.VIB_SENSOR:
                // 2560 Hz 奈奎斯特采样窗，按 ISO 10816-3 输出振动烈度 (mm/s RMS)
                double loadRms = 1.2 + (workTicks % 97) * 0.035 + sw.random.nextDouble() * 0.4;
                lastReading = TwinMechanics.kalmanUpdate(lastReading, loadRms,
                        TwinMechanics.kalmanGain(0.08, B2Twin.KALMAN_R));
                if (TwinMechanics.iso10816Grade(lastReading) >= 4) alarmCount++;
                break;
            case B2Twin.IR_CAMERA: {
                double hotC = peakTempC(sw, pos);
                double kw = TwinMechanics.radiationKw(B2Twin.IR_AREA_M2, B2Twin.IR_EMISSIVITY,
                        hotC + 273.15, B2Twin.AMBIENT_K);
                lastReading = kw * 1000.0; // W
                dumpHeat(sw, pos, kw * 40.0 * B2Twin.TICK_H * 3600.0); // 辐射排热 (kJ)
                if (hotC > 140.0) alarmCount++;
                break;
            }
            case B2Twin.FFT_ANALYZER:
                if (consumeInput(B2Items.ADC_MODULE)) {
                    // 1800 rpm / 9 滚珠 / 节圆 42 mm / 滚珠 8 mm / 15°
                    lastReading = TwinMechanics.bearingBpfiHz(1800.0, 9, 42.0, 8.0, 15.0);
                    emitOutput(B2Items.INDUSTRIAL_SSD);
                    processedCount++;
                    if (lastReading > B2Twin.FFT_FMAX_HZ) alarmCount++;
                }
                break;
            case B2Twin.ULTRASONIC:
                if (consumeInput(B2Items.PIEZO_TRANSDUCER)) {
                    double delayUs = 12.0 + sw.random.nextDouble() * 18.0;
                    lastReading = TwinMechanics.ultrasonicDepthM(B2Twin.US_SPEED_MPS, delayUs) * 1000.0; // mm
                    emitOutput(B2Items.RFID_READER);
                    processedCount++;
                    if (lastReading > 80.0) alarmCount++;
                }
                break;
            case B2Twin.OIL_ANALYZER:
                if (consumeFluid(sw, pos, A6Semiconductor.FLUID_COOLANT, B2Twin.OIL_SAMPLE_MB)
                        == B2Twin.OIL_SAMPLE_MB) {
                    lastReading = 25.0 + (workTicks % 41) * 2.1; // ppm 磨粒浓度
                    if (lastReading > B2Twin.OIL_ALARM_PPM) alarmCount++;
                    processedCount++;
                }
                break;
            case B2Twin.PID_CONTROLLER: {
                double setpointC = 90.0;
                double error = setpointC - peakTempC(sw, pos);
                pidIntegral = Units.clamp(pidIntegral + error * 0.5, -400.0, 400.0); // 抗积分饱和
                double derivative = (error - pidLastError) / 0.5;
                pidLastError = error;
                lastReading = TwinMechanics.pidOutput(
                        B2Twin.PID_KP, B2Twin.PID_KI, B2Twin.PID_KD, error, pidIntegral, derivative);
                if (Math.abs(error) > 30.0) alarmCount++;
                break;
            }
            case B2Twin.SPARES_CRANE:
                if (consumeInput(B1Items.EDGE_NODE)) {
                    lastReading = TwinMechanics.eoq(B2Twin.EOQ_D, B2Twin.EOQ_S, B2Twin.EOQ_H)
                            + TwinMechanics.safetyStock(B2Twin.SS_Z, B2Twin.SS_SIGMA, B2Twin.SS_LEAD_W);
                    emitOutput(B2Items.PROPORTIONAL_VALVE);
                    processedCount++;
                }
                break;
            case B2Twin.BATCH_TRACER:
                if (consumeInput(B2Items.RFID_READER)) {
                    // 批次谱系：本工位登记件数即产出，物料守恒残差恒为 0
                    lastReading = TwinMechanics.normalCdf(3.0 * TwinMechanics.processCpk(
                            B2Twin.SPC_USL, B2Twin.SPC_LSL, 9.0, B2Twin.SPC_SIGMA) - 1.5);
                    emitOutput(B2Items.RUBIDIUM_CLOCK);
                    processedCount++;
                }
                break;
            case B2Twin.SPC_STATION:
                if (consumeInput(B1Items.VISION_CAMERA)) {
                    double measured = B2Twin.SPC_LSL + 0.6 + sw.random.nextDouble() * 0.8;
                    lastReading = measured;
                    double cpk = TwinMechanics.processCpk(B2Twin.SPC_USL, B2Twin.SPC_LSL, measured, B2Twin.SPC_SIGMA);
                    if (cpk >= 1.0) {
                        emitOutput(B2Items.MEMS_ACCEL);
                        processedCount++;
                    } else {
                        alarmCount++;
                    }
                }
                break;
            case B2Twin.OPCUA_GATEWAY:
                if (consumeInput(B2Items.INDUSTRIAL_SSD)) {
                    // 4 ms 确定性周期，1000/4 = 250 次/s 时隙
                    lastReading = 1000.0 / B2Twin.OPCUA_CYCLE_MS;
                    EconLedger.get(sw).mint(ORDER_ACCOUNT, B2Twin.OPCUA_ORDER_COIN, 0);
                    processedCount++;
                }
                break;
            default:
                break;
        }
    }

    private boolean consumeInput(Item expected) {
        if (expected == null || getStack(0).isEmpty() || !getStack(0).isOf(expected)) return false;
        removeStack(0, 1);
        return true;
    }

    private void emitOutput(Item out) {
        if (out == null) return;
        ItemStack stack = getStack(2);
        if (stack.isEmpty()) {
            setStack(2, new ItemStack(out));
        } else if (stack.isOf(out) && stack.getCount() < stack.getMaxCount()) {
            stack.increment(1);
        } else {
            pushOutput(new ItemStack(out));
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        pidIntegral = nbt.getDouble("pidIntegral");
        pidLastError = nbt.getDouble("pidLastError");
        alarmCount = nbt.getDouble("alarmCount");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("pidIntegral", pidIntegral);
        nbt.putDouble("pidLastError", pidLastError);
        nbt.putDouble("alarmCount", alarmCount);
    }
}
