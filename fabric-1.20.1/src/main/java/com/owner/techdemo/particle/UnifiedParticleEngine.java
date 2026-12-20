package com.owner.techdemo.particle;

import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.control.entity.AlarmBlockEntity;
import com.owner.techdemo.frontier2.entity.ConveyorBlockEntity;
import com.owner.techdemo.frontier2.entity.EnergyPipeBlockEntity;
import com.owner.techdemo.frontier2.entity.ExtractorBlockEntity;
import com.owner.techdemo.frontier2.entity.RotaryShaftBlockEntity;
import com.owner.techdemo.loginet.entity.StorageCoreBlockEntity;
import com.owner.techdemo.steampower.entity.SteamBoilerBlockEntity;
import com.owner.techdemo.steampower.entity.SteamCondenserBlockEntity;
import com.owner.techdemo.steampower.entity.SteamPipeBlockEntity;
import com.owner.techdemo.steampower.entity.SteamTurbineGenBlockEntity;
import com.owner.techdemo.wep.entity.ReceiverBlockEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * 1.2.1 prerelease 1 — 统一可视化粒子引擎（性能与体验优化，纯客户端）。
 *
 * <p>旧版有 6 个独立粒子类，各自注册一个 END_CLIENT_TICK 回调，每个回调都
 * 盲扫玩家周围 12~24 格的整个立方体（单个约 5000~11000 个坐标），并用
 * {@code center.add(dx,dy,dz)} 为每个坐标 new 一个 BlockPos。六个叠加约等于
 * 每秒 30 万次 getBlockEntity 哈希查找 + 30 万个临时对象分配，是 GC 抖动的
 * 主要来源。</p>
 *
 * <p>本引擎把 6 次扫描合并为 1 次：单次立方体遍历内用 instanceof 链一次性
 * 处理所有模组机器，坐标用单个 {@link BlockPos.Mutable} 复用（零临时分配），
 * 频率统一为每 3 tick。视觉行为与原 6 类保持一致。</p>
 *
 * <p>附带修复：旧 WepParticles 以步长 2 扫描，会漏掉位于奇数坐标的接收器，
 * 导致部分无线链路没有能量束；本引擎步长 1，覆盖全部坐标。</p>
 */
public final class UnifiedParticleEngine {

    private static final int SCAN_RADIUS = 20;   // 水平半径（覆盖原 12/14/24 的实际可视范围）
    private static final int VERTICAL = 6;       // 垂直半高（与原实现一致）
    private static final int INTERVAL = 3;       // 每 3 tick 扫描一次

    private static int counter = 0;
    private static final BlockPos.Mutable MUT = new BlockPos.Mutable();

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(UnifiedParticleEngine::tick);
    }

    private static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return;
        if (++counter % INTERVAL != 0) return;

        ClientWorld world = mc.world;
        BlockPos center = mc.player.getBlockPos();
        long t = world.getTime();

        for (int dx = -SCAN_RADIUS; dx <= SCAN_RADIUS; dx++) {
            for (int dy = -VERTICAL; dy <= VERTICAL; dy++) {
                for (int dz = -SCAN_RADIUS; dz <= SCAN_RADIUS; dz++) {
                    MUT.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    BlockEntity be = world.getBlockEntity(MUT);
                    if (be != null) emit(world, be, MUT, t);
                }
            }
        }
    }

    /** 单次扫描内按类型分发粒子 —— 每个方块实体只走一个分支。 */
    private static void emit(ClientWorld world, BlockEntity be, BlockPos pos, long t) {
        double cx = pos.getX() + 0.5, cy = pos.getY() + 0.5, cz = pos.getZ() + 0.5;

        // —— 蒸汽动力（build64a）——
        if (be instanceof SteamBoilerBlockEntity boiler && boiler.isBurning()) {
            world.addParticle(ParticleTypes.CLOUD, cx, cy + 0.6, cz,
                    (Math.random() - 0.5) * 0.02, 0.05, (Math.random() - 0.5) * 0.02);
            world.addParticle(ParticleTypes.FLAME, cx, cy - 0.3, cz, 0, 0.02, 0);
        } else if (be instanceof SteamPipeBlockEntity pipe && pipe.getFlow() > 0) {
            world.addParticle(ParticleTypes.CLOUD, cx, cy + 0.2, cz, 0, 0.03, 0);
        } else if (be instanceof SteamTurbineGenBlockEntity turbine && turbine.isRunning()) {
            float a = (float) (t * 0.3);
            world.addParticle(ParticleTypes.CRIT,
                    cx + Math.cos(a) * 0.4, cy + Math.sin(a) * 0.4, cz, 0, 0, 0);
        } else if (be instanceof SteamCondenserBlockEntity condenser && condenser.getSteam() > 0) {
            world.addParticle(ParticleTypes.DRIPPING_WATER, cx, cy + 0.3, cz, 0, -0.05, 0);

        // —— 动态机械（build20a）——
        } else if (be instanceof ConveyorBlockEntity conveyor) {
            Direction f = conveyor.getFacing();
            double phase = (t % 8) / 8.0;
            double bx = cx - f.getOffsetX() * 0.5, bz = cz - f.getOffsetZ() * 0.5;
            world.addParticle(ParticleTypes.GLOW,
                    bx + f.getOffsetX() * phase, cy + 0.35, bz + f.getOffsetZ() * phase,
                    0, 0.01, 0);
        } else if (be instanceof EnergyPipeBlockEntity) {
            double sway = Math.sin(t * 0.15 + pos.hashCode()) * 0.15;
            world.addParticle(ParticleTypes.END_ROD,
                    cx + sway, cy, cz + Math.cos(t * 0.15) * 0.15, 0, 0.04, 0);
        } else if (be instanceof RotaryShaftBlockEntity) {
            float a = (float) (t * 0.25 + pos.hashCode() * 0.01);
            double rx = Math.cos(a) * 0.35, rz = Math.sin(a) * 0.35;
            world.addParticle(ParticleTypes.CRIT,
                    cx + rx, cy + Math.sin(a * 2) * 0.3, cz + rz, 0, 0, 0);
        } else if (be instanceof ExtractorBlockEntity) {
            world.addParticle(ParticleTypes.SMOKE, cx, cy + 0.4, cz, 0, 0.02, 0);

        // —— 监控设备（build30a）——
        } else if (be instanceof AlarmBlockEntity alarm) {
            if (alarm.isAlerting()) {
                world.addParticle(ParticleTypes.CRIT, cx, cy + 0.6, cz, 0, 0.03, 0);
            } else {
                world.addParticle(ParticleTypes.END_ROD, cx, cy + 0.5, cz, 0, 0.01, 0);
            }

        // —— 物流网络（build83a）——
        } else if (be instanceof StorageCoreBlockEntity core && core.getTotalStored() > 0) {
            int count = Math.min(4, 1 + core.getTypes() / 4);
            for (int i = 0; i < count; i++) {
                double a = t * 0.1 + i * 1.57;
                world.addParticle(ParticleTypes.END_ROD,
                        cx + Math.cos(a) * 0.35, cy + 0.2, cz + Math.sin(a) * 0.35, 0, 0.02, 0);
            }

        // —— 无线能量链路（build254a）: 步长 1 全坐标，不漏奇数位接收器 ——
        } else if (be instanceof ReceiverBlockEntity r && r.isLinked()) {
            BlockPos from = r.getLinked();
            if (from != null) {
                Vec3d a = Vec3d.ofCenter(from);
                Vec3d b = Vec3d.ofCenter(pos);
                double dist = a.distanceTo(b);
                if (dist > 1 && dist < 30) {
                    int steps = Math.min(12, (int) dist);
                    for (int i = 1; i < steps; i++) {
                        double p = ((i / (double) steps) + (t * 0.03)) % 1.0;
                        world.addParticle(ParticleTypes.END_ROD,
                                a.x + (b.x - a.x) * p, a.y + (b.y - a.y) * p,
                                a.z + (b.z - a.z) * p, 0, 0, 0);
                    }
                }
            }

        // —— 高速马达 / 蒸汽轮机（build109a）: IRotarySource 兜底 ——
        } else if (be instanceof IRotarySource src && src.isOutputting()) {
            float rpm = src.getOutputRpm();
            int sparks = Math.min(6, 1 + (int) rpm);
            for (int i = 0; i < sparks; i++) {
                float a = (float) (t * 0.2 * rpm + i * (Math.PI * 2 / sparks));
                double rx = Math.cos(a) * 0.4, rz = Math.sin(a) * 0.4;
                world.addParticle(ParticleTypes.CRIT,
                        cx + rx, cy + Math.sin(a * 2) * 0.25, cz + rz, 0, 0, 0);
            }
        }
    }

    private UnifiedParticleEngine() {}
}
