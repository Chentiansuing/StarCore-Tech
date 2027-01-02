package com.owner.techdemo.tf4field.entity;

import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.tf4field.Tf4BlockEntities;
import com.owner.techdemo.tf4field.Tf4Blocks;
import com.owner.techdemo.tf4field.Tf4FieldMechanics;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Locale;

/**
 * 2.0 原型 4 — 重力场 / 磁场 / 抗震 / 固定绳 / 螺栓预紧 / 线缆的真实物理执行体。
 */
public final class Tf4WorkBlockEntity extends BlockEntity implements MainsDevice {

    private static final double DT = 0.05; // 1 tick = 0.05 s

    public final int kind;
    public boolean enabled = true;
    public int mode = 0;
    public double lastMetric = 0.0;
    public double lastTesla = 0.0;
    public double lastForceN = 0.0;
    public int signal = 0;
    public String detail = "待机";

    public Tf4WorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(Tf4BlockEntities.WORK, pos, state);
        this.kind = kind;
    }

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        if (!enabled) return 0.0;
        double watts = switch (kind) {
            case 23 -> 2400.0;  // 电磁铁
            case 24 -> 6000.0;  // 超导磁体低温制冷
            case 29 -> 4800.0;  // 场发生器
            case 19, 20 -> 3200.0; // 重力板 / 重力升降机
            case 28 -> 1600.0;  // 励磁线圈
            case 11, 12, 13, 14, 15, 16, 17, 18 -> 120.0;
            default -> 0.0;
        };
        return watts / MainsGrid.NOMINAL_V;
    }

    public void syncSignal() {
        if (world == null || pos == null) return;
        var cur = world.getBlockState(pos);
        if (cur.getBlock() instanceof Tf4Blocks.WorkBlock && cur.get(Tf4Blocks.SIGNAL) != signal) {
            world.setBlockState(pos, cur.with(Tf4Blocks.SIGNAL, signal));
        }
        markDirty();
    }

    public void tick(World world, BlockPos pos) {
        if (world.isClient || !enabled || !(world instanceof ServerWorld sw)) return;

        switch (kind) {
            case 19, 20 -> { // 重力板 / 重力升降机：局部 g 场
                double scale = new double[]{0.2, 0.5, 1.5, 2.0}[mode];
                double targetG = Tf4FieldMechanics.G0 * scale;
                double deltaA = targetG - Tf4FieldMechanics.G0;
                for (Entity e : sw.getEntitiesByClass(LivingEntity.class,
                        new Box(pos).expand(5.0, 5.0, 5.0), x -> x.getY() >= pos.getY() - 0.5 && x.getY() <= pos.getY() + 6)) {
                    double dv = deltaA * DT;
                    double vy = net.minecraft.util.math.MathHelper.clamp(e.getVelocity().y + dv, -0.65, 0.55);
                    e.setVelocity(e.getVelocity().x, vy, e.getVelocity().z);
                    e.velocityModified = true;
                }
                lastMetric = targetG;
                lastForceN = 75.0 * targetG;
                signal = mode + 1 > 3 ? 3 : mode + 1;
                detail = String.format(Locale.ROOT, "局部重力 %.2f g = %.3f m/s² | 75 kg 视重 %.0f N",
                        scale, targetG, lastForceN);
                syncSignal();
            }
            case 22, 23, 24, 25, 28 -> { // 磁体 / 电磁铁 / 超导 / 磁力夹具 / 线圈
                double B = fieldTesla();
                lastTesla = B;
                int moved = applyMagneticPull(sw, pos, B);
                signal = Math.min(3, (int) Math.round(B));
                detail = String.format(Locale.ROOT, "B=%.3f T | 10 cm² 吸力 %.1f kN | 作用 %d 件铁质目标",
                        B, Tf4FieldMechanics.magnetPullN(B, 0.01) / 1000.0, moved);
                lastMetric = B;
                syncSignal();
            }
            case 27 -> { // 霍尔传感器
                double maxB = 0.0;
                for (int x = -5; x <= 5; x++)
                    for (int y = -2; y <= 3; y++)
                        for (int z = -5; z <= 5; z++) {
                            int k = Tf4Blocks.kindOf(sw.getBlockState(pos.add(x, y, z)).getBlock());
                            if (k == 22) maxB = Math.max(maxB, 1.45);
                            else if (k == 23) maxB = Math.max(maxB, 0.85);
                            else if (k == 24) maxB = Math.max(maxB, 9.0);
                            else if (k == 25) maxB = Math.max(maxB, 0.65);
                        }
                double vH = Tf4FieldMechanics.hallVoltageV(1.05e-3, 10.0, maxB, 0.0005);
                lastMetric = vH * 1000.0; // mV
                lastTesla = maxB;
                signal = Math.min(3, (int) Math.round(maxB));
                detail = String.format(Locale.ROOT, "B=%.2f T → V_H=%.2f mV", maxB, vH * 1000.0);
                syncSignal();
            }
            case 10 -> { // 地震动传感器：PGA
                double maxV = 0.0;
                for (Entity e : sw.getEntitiesByClass(Entity.class, new Box(pos).expand(8.0), x -> true)) {
                    var v = e.getVelocity();
                    maxV = Math.max(maxV, Math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z));
                }
                double pgaG = maxV * maxV / (2.0 * 4.0 * Tf4FieldMechanics.G0);
                lastMetric = pgaG;
                signal = Math.min(3, (int) Math.floor(pgaG * 20.0));
                detail = String.format(Locale.ROOT, "PGA=%.4f g | 抗震设防 0.30 g", pgaG);
                syncSignal();
            }
            case 0, 1, 2 -> { // 固定绳 / 张紧器 / 固定拉索
                double angle = new double[]{30, 45, 60, 75}[mode];
                double T = Tf4FieldMechanics.guylineTensionN(5000.0, Math.toRadians(angle), Tf4FieldMechanics.G0);
                double pullout = Tf4FieldMechanics.anchorPulloutN(0.020, 0.18, 1.6e6);
                lastMetric = T / 1000.0;
                lastForceN = pullout;
                detail = String.format(Locale.ROOT, "θ=%.0f° 双索张力 %.1f kN | M20 抗拔 %.1f kN",
                        angle, T / 1000.0, pullout / 1000.0);
                signal = T > pullout ? 3 : 1;
                syncSignal();
            }
            case 3, 4 -> { // 螺栓库 / 扭矩扳手台
                double torque = new double[]{80, 140, 210, 300}[mode];
                double pre = Tf4FieldMechanics.boltPreloadN(torque, 0.20, 0.020);
                double shear = Tf4FieldMechanics.boltShearN(320e6, 0.020);
                lastMetric = pre / 1000.0;
                lastForceN = shear;
                detail = String.format(Locale.ROOT, "M20 扭矩 %.0f N·m → 预紧 %.1f kN | 抗剪 %.1f kN",
                        torque, pre / 1000.0, shear / 1000.0);
                signal = mode + 1;
                syncSignal();
            }
            case 5 -> { // 铅芯橡胶隔震支座
                double T = Tf4FieldMechanics.isolationPeriodS(80_000.0, 2.0e6);
                lastMetric = T;
                detail = String.format(Locale.ROOT, "T=2π√(m/k)=%.2f s | α(T)=%.2f g",
                        T, Tf4FieldMechanics.seismicAlphaG(T, 0.35, 0.30));
            }
            case 6 -> { // 调谐质量阻尼器
                double fd = Tf4FieldMechanics.tmdFreqHz(1.0, 0.05);
                double F = Tf4FieldMechanics.dampingForceN(45_000.0, 0.25, 0.5);
                lastMetric = fd;
                lastForceN = F;
                detail = String.format(Locale.ROOT, "f_d=%.3f Hz | 阻尼力 %.1f kN @0.25 m/s",
                        fd, F / 1000.0);
            }
            case 7, 8, 9 -> { // X 撑 / 剪力键 / 柔性接头
                double drift = Tf4FieldMechanics.driftRatio(0.004 * (mode + 1), 3.0);
                double shear = Tf4FieldMechanics.baseShearN(800_000.0, 0.30);
                lastMetric = drift;
                lastForceN = shear;
                detail = String.format(Locale.ROOT, "层间位移角 1/%.0f（限 1/250）| 基底剪力 %.0f kN",
                        1.0 / Math.max(1e-6, drift), shear / 1000.0);
                signal = drift > 1.0 / 250.0 ? 3 : 1;
                syncSignal();
            }
            case 11, 12 -> { // 插座
                double amps = new double[]{16, 32, 63, 125}[mode];
                double drop = Tf4FieldMechanics.voltageDrop3PhaseV(amps, 20.0, 0.00075, 0.00012, 0.85);
                lastMetric = amps;
                detail = String.format(Locale.ROOT, "%s %.0f A | 20m 压降 %.2f V | 最小铜芯 %.1f mm²",
                        kind == 12 ? "三相 400V" : "单相 230V", amps, drop,
                        Tf4FieldMechanics.cableAreaMm2(amps, 5.0));
                signal = amps >= 63 ? 2 : 1;
                syncSignal();
            }
            case 13, 14, 15, 16, 17, 18 -> { // 配线架/接线盒/桥架/穿线管/电缆/光纤
                double amps = 63.0 * (mode + 1);
                double drop = Tf4FieldMechanics.voltageDrop3PhaseV(amps, 30.0, 0.00075, 0.00012, 0.85);
                double loss = Tf4FieldMechanics.fiberLossDb(0.35, 2.0);
                lastMetric = kind == 18 ? loss : drop;
                detail = kind == 18
                        ? String.format(Locale.ROOT, "单模光纤 0.35 dB/km | 2 km 衰减 %.2f dB", loss)
                        : String.format(Locale.ROOT, "%.0f A | 30m 压降 %.2f V（限 5%% = 20 V）", amps, drop);
                signal = drop > 20 ? 3 : 2;
                syncSignal();
            }
            case 21 -> { // 重力仪
                lastMetric = Tf4FieldMechanics.earthGravity();
                detail = String.format(Locale.ROOT, "g0=%.5f m/s² | 100m 高程差 Δg≈-0.0003 m/s²",
                        Tf4FieldMechanics.earthGravity());
            }
            case 29 -> { // 场发生器
                double g = Tf4FieldMechanics.G0 * new double[]{0.2, 0.5, 1.5, 2.0}[mode];
                double B = Tf4FieldMechanics.solenoidB(1.0, 800, 12.0 * (mode + 1), 0.3);
                lastMetric = g;
                lastTesla = B;
                detail = String.format(Locale.ROOT, "合成场 g=%.2f m/s² | B=%.3f T | 磁能 %.1f kJ",
                        g, B, Tf4FieldMechanics.magneticEnergyJ(B, 0.001) / 1000.0);
                signal = mode + 1;
                syncSignal();
            }
            default -> {}
        }
    }

    private double fieldTesla() {
        return switch (kind) {
            case 22 -> 1.45;                       // N52 钕铁硼
            case 23 -> 0.85 * (mode + 1) / 2.0;    // 电磁铁可调
            case 24 -> 9.0;                        // NbTi 超导
            case 25 -> 0.65;                       // 磁力夹具
            case 28 -> Tf4FieldMechanics.solenoidB(1.0, 800, 12.0 * (mode + 1), 0.3);
            default -> 0.0;
        };
    }

    /** 真实磁偶极子场 + 磁极吸力作用于铁质掉落物 / 矿车 / 实体货厢。 */
    private int applyMagneticPull(ServerWorld sw, BlockPos pos, double B) {
        if (B <= 0.01) return 0;
        int moved = 0;
        Box area = new Box(pos).expand(6.0);
        for (ItemEntity item : sw.getEntitiesByClass(ItemEntity.class, area, x -> true)) {
            String id = net.minecraft.registry.Registries.ITEM.getId(item.getStack().getItem()).getPath();
            if (!isFerromagnetic(id)) continue;
            Vec3d d = Vec3d.ofCenter(pos).subtract(item.getPos());
            double r = Math.max(0.35, d.length());
            double localB = Tf4FieldMechanics.dipoleAxisB(B * 0.02, r);
            double F = Math.min(400.0, Tf4FieldMechanics.magnetPullN(localB, 0.002));
            double massKg = Math.max(0.2, item.getStack().getCount() * 0.6);
            Vec3d dv = d.normalize().multiply(F / massKg * DT);
            item.setVelocity(item.getVelocity().add(dv));
            item.velocityModified = true;
            moved++;
        }
        for (MinecartEntity cart : sw.getEntitiesByClass(MinecartEntity.class, area, x -> true)) {
            Vec3d d = Vec3d.ofCenter(pos).subtract(cart.getPos());
            double r = Math.max(0.8, d.length());
            double localB = Tf4FieldMechanics.dipoleAxisB(B * 0.02, r);
            double F = Math.min(8000.0, Tf4FieldMechanics.magnetPullN(localB, 0.04));
            cart.setVelocity(cart.getVelocity().add(d.normalize().multiply(F / 500.0 * DT)));
            moved++;
        }
        return moved;
    }

    private static boolean isFerromagnetic(String id) {
        return id.contains("iron") || id.contains("steel") || id.contains("magnet")
                || id.contains("gear") || id.contains("bolt") || id.contains("ingot");
    }

    public void interact(PlayerEntity player, boolean sneaking) {
        if (sneaking) {
            mode = (mode + 1) % 4;
            player.sendMessage(Text.literal("§e[TF4 档位] §f" + mode + " — " + detail), false);
            syncSignal();
            markDirty();
            return;
        }
        player.sendMessage(Text.literal("§b[" + Tf4Blocks.IDS[kind] + "] §f" + detail), false);
        player.sendMessage(Text.literal("§7右键读 SI 读数，潜行右键切换档位/预紧扭矩/重力倍率/磁场强度"), false);
    }

    public String statusLine() {
        return "§b[TF4 " + Tf4Blocks.IDS[kind] + "] §f" + detail;
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putInt("mode", mode);
        nbt.putDouble("lastMetric", lastMetric);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = nbt.getBoolean("enabled");
        mode = nbt.getInt("mode");
        lastMetric = nbt.getDouble("lastMetric");
    }
}
