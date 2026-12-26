package com.owner.techdemo.a5deepspace.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a5deepspace.A5BlockEntities;
import com.owner.techdemo.a5deepspace.A5DeepSpace;
import com.owner.techdemo.a5deepspace.DeepSpaceMechanics;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.3 Alpha 5 — 深空通信阵列（X 波段 8.4 GHz 自由空间链路 + 光行时握手）。
 *
 * <p>自由空间路径损耗：Pr = Pt·Gt·Gr·(λ/4πd)²，λ = c/8.4 GHz ≈ 0.0357 m，
 * 24 kW 发射、双向 40 dBi 高增益天线；单向延迟 t = d/c 严格按光速计算，
 * 探测器回传必须等待完整往返握手时间后才入账，绝不瞬间到账。
 */
public final class DeepSpaceArrayBlockEntity extends A5MachineBlockEntity {

    public static final double RATED_KW = 24.0;
    public static final double FREQ_HZ = 8.4e9;
    public static final double TX_W = RATED_KW * 1000.0;
    public static final double ANTENNA_GAIN = 1.0e4; // 40 dBi
    public static final double MIN_RECEIVE_W = 1.0e-13;
    public static final double[] PRESETS_AU = { 0.00257, 0.52, 2.77, 5.20 };
    public static final String[] PRESET_NAMES = { "地月", "地火", "谷神星", "木星" };

    public double targetAu = PRESETS_AU[0];
    public int presetIdx = 0;
    public double lastReceivedW = 0.0;
    public double dataUnits = 0.0;
    public long packets = 0;
    public long credits = 0L;
    public int handshakeTicks = 0;

    public DeepSpaceArrayBlockEntity(BlockPos pos, BlockState state) {
        super(A5BlockEntities.DEEP_SPACE_ARRAY, pos, state, 0);
    }

    @Override protected double ratedKw() { return RATED_KW; }

    private static double wavelengthM() { return DeepSpaceMechanics.C / FREQ_HZ; }

    public static double receivedWatts(double au) {
        double d = Math.max(1.0, au * DeepSpaceMechanics.AU);
        double lambda = wavelengthM();
        return TX_W * ANTENNA_GAIN * ANTENNA_GAIN * Math.pow(lambda / (4.0 * Math.PI * d), 2);
    }

    public double delaySec() { return DeepSpaceMechanics.lightDelay(targetAu * DeepSpaceMechanics.AU); }

    public void cyclePreset() {
        presetIdx = (presetIdx + 1) % PRESETS_AU.length;
        targetAu = PRESETS_AU[presetIdx];
        handshakeTicks = 0;
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, DeepSpaceArrayBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        if (!be.gridReady()) { be.lastPowerKw = 0.0; return; }
        be.lastPowerKw = RATED_KW;
        be.lastReceivedW = receivedWatts(be.targetAu);
        if (be.lastReceivedW < MIN_RECEIVE_W) return;

        // 严格按光行时排队握手：往返延迟 / 0.05 s/tick
        long roundTripTicks = Math.max(1L, (long) Math.ceil(be.delaySec() * 2.0 / 0.05));
        List<DeepSpaceProbeEntity> probes = sw.getEntitiesByClass(DeepSpaceProbeEntity.class,
                new Box(pos).expand(4096.0, 512.0, 4096.0), p -> p.dataUnits >= 1.0);
        if (probes.isEmpty()) return;
        be.handshakeTicks++;
        if (be.handshakeTicks < roundTripTicks) return;
        be.handshakeTicks = 0;

        DeepSpaceProbeEntity probe = probes.get((int) (be.workTicks % probes.size()));
        probe.dataUnits -= 1.0;
        be.dataUnits += 1.0;
        be.packets++;
        long pay = probe.payload == A5DeepSpace.PROBE_SCIENCE ? 120L : 60L;
        EconLedger ledger = EconLedger.get(sw);
        if (probe.ownerUuid != null) ledger.deposit(probe.ownerUuid, pay);
        be.credits += pay;
        ledger.markDirty();
        be.markDirty();
        be.workTicks++;
    }

    public int signal() {
        return lastReceivedW >= MIN_RECEIVE_W ? 15 : 0;
    }

    public String statusLine() {
        double dbm = 10.0 * Math.log10(Math.max(1e-30, lastReceivedW / 0.001));
        return "§b[深空通信阵列] §7目标 §f" + PRESET_NAMES[presetIdx] + " (" + Units.fmt(targetAu, 3) + " AU)"
                + " §7| 光行时 §f" + Units.fmt(delaySec(), 2) + " s"
                + " §7| 接收功率 §f" + Units.fmt(dbm, 1) + " dBm"
                + " §7| 链路 §f" + (lastReceivedW >= MIN_RECEIVE_W ? "建立" : "§c中断")
                + " §7| 回传数据 §f" + Units.fmt(dataUnits, 0) + " U §7| 合同 §f" + credits + " 币"
                + " §7| 右键切换目标";
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        targetAu = nbt.getDouble("targetAu");
        presetIdx = (int) Units.clamp(nbt.getInt("presetIdx"), 0, PRESETS_AU.length - 1);
        lastReceivedW = nbt.getDouble("lastReceivedW");
        dataUnits = nbt.getDouble("dataUnits");
        packets = nbt.getLong("packets");
        credits = nbt.getLong("credits");
        handshakeTicks = nbt.getInt("handshakeTicks");
        if (targetAu <= 0) { targetAu = PRESETS_AU[presetIdx]; }
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("targetAu", targetAu);
        nbt.putInt("presetIdx", presetIdx);
        nbt.putDouble("lastReceivedW", lastReceivedW);
        nbt.putDouble("dataUnits", dataUnits);
        nbt.putLong("packets", packets);
        nbt.putLong("credits", credits);
        nbt.putInt("handshakeTicks", handshakeTicks);
    }
}
