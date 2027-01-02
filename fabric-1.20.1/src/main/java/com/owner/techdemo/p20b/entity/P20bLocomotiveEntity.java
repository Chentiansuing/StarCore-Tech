package com.owner.techdemo.p20b.entity;

import com.owner.techdemo.a3industry.entity.AbstractVehicleEntity;
import com.owner.techdemo.p20b.P20bMechanics;
import com.owner.techdemo.p20b.P20bRailNetwork;
import com.owner.techdemo.p20proto.P20Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 2.0 原型 2 — 真实实体柴油/电力机车（可骑乘驾驶、沿轨导向、挂接货厢、自动寻路）。
 * 与 2.0 原型 1 的静态方块机车不同：这是世界中独立 tick 的 Entity，带 NBT 与 3D 渲染。
 */
public final class P20bLocomotiveEntity extends AbstractVehicleEntity {

    public static final EntityType<P20bLocomotiveEntity> TYPE = EntityType.Builder
            .create(P20bLocomotiveEntity::new, SpawnGroup.MISC)
            .setDimensions(1.9F, 2.4F)
            .maxTrackingRange(16)
            .trackingTickInterval(1)
            .build("p20b_loco");

    public static final double DIESEL_CAPACITY_KWH = 20_000.0; // 2000 L 柴油 ≈ 19.8 MWh 化学能
    public static final double ELECTRIC_CAPACITY_KWH = 8_000.0; // 车载受电弓超级电容
    public static final double COUPLER_SPACING_M = 3.2;

    public boolean electric = false;
    public double fuelKwh = DIESEL_CAPACITY_KWH;
    public double grade = 0.0;
    public double lastAdhesionKn = 0.0;
    public double lastResistanceKn = 0.0;
    public double lastCouplerKn = 0.0;
    public double nadal = 0.0;
    public int maintenanceTicks = 0;
    public boolean autoDrive = false;
    public boolean sanding = false;
    public boolean derailWarned = false;
    public BlockPos destination = null;
    public final List<UUID> wagonIds = new ArrayList<>();
    public List<BlockPos> route = new ArrayList<>();
    private int routeTick = 0;
    private int hudCooldown = 0;

    public P20bLocomotiveEntity(EntityType<P20bLocomotiveEntity> type, World world) {
        super(type, world);
        this.ignoreCameraFrustum = true;
    }

    public double totalMassKg() {
        double mass = P20bMechanics.LOCO_MASS_KG;
        for (UUID id : wagonIds) {
            Entity e = findEntity(id);
            if (e instanceof P20bWagonEntity w) mass += w.totalMassKg();
        }
        return mass;
    }

    public int wagonCount() {
        int n = 0;
        for (UUID id : wagonIds) if (findEntity(id) instanceof P20bWagonEntity) n++;
        return n;
    }

    private Entity findEntity(UUID id) {
        if (!(getWorld() instanceof ServerWorld sw)) return null;
        return sw.getEntity(id);
    }

    /** 挂接最近未挂接的货厢实体。 */
    public boolean hitchNearest(PlayerEntity p) {
        if (!(getWorld() instanceof ServerWorld sw)) return false;
        double best = 7.0;
        P20bWagonEntity found = null;
        for (P20bWagonEntity w : sw.getEntitiesByClass(P20bWagonEntity.class,
                new net.minecraft.util.math.Box(getBlockPos()).expand(7.0), x -> true)) {
            if (w.leaderUuid != null) continue;
            double d = distanceTo(w);
            if (d < best) { best = d; found = w; }
        }
        if (found == null) {
            if (p != null) p.sendMessage(Text.literal("§7[车钩] 附近 7 格内没有可挂接的空货厢"), false);
            return false;
        }
        wagonIds.add(found.getUuid());
        found.leaderUuid = getUuid();
        found.wagonType = wagonIds.size() % 3;
        if (p != null) p.sendMessage(Text.literal("§a[车钩] 已挂接 #" + found.getId()
                + "（编组 " + wagonCount() + " 节，总重 "
                + String.format(Locale.ROOT, "%.1f t", totalMassKg() / 1000.0) + "）"), false);
        return true;
    }

    /** 解挂最后一节货厢。 */
    public boolean unhitchLast(PlayerEntity p) {
        if (wagonIds.isEmpty()) return false;
        UUID id = wagonIds.remove(wagonIds.size() - 1);
        Entity e = findEntity(id);
        if (e instanceof P20bWagonEntity w) {
            w.leaderUuid = null;
            w.speedMs = 0;
        }
        if (p != null) p.sendMessage(Text.literal("§7[车钩] 已解挂，剩余 " + wagonCount() + " 节"), false);
        return true;
    }

    public void setDestination(ServerWorld sw, BlockPos dest) {
        this.destination = dest;
        this.route = P20bRailNetwork.route(sw, getBlockPos(), dest, 26);
        this.autoDrive = !route.isEmpty();
        if (!autoDrive) {
            if (getControllingPassenger() != null)
                getControllingPassenger().sendMessage(Text.literal("§c[调度] 目标不可达：检查轨道连通与红灯信号"), false);
        } else if (getControllingPassenger() != null) {
            getControllingPassenger().sendMessage(Text.literal("§a[调度] 已规划路径 " + route.size()
                    + " 段，自动驾驶启用"), false);
        }
    }

    @Override
    protected void tickVehicle() {
        if (!(getWorld() instanceof ServerWorld sw)) return;
        double dt = 1.0 / 20.0;
        boolean brake = ctrlJump;
        sanding = ctrlSneak;
        double throttle = ctrlForward;
        boolean onRail = onRailTrack();

        // 自动驾驶：沿轨道图路径行驶，遇红灯停车
        if (autoDrive && !route.isEmpty()) {
            BlockPos cur = getBlockPos();
            Direction dir = null;
            for (int i = 0; i < route.size() - 1; i++) {
                if (route.get(i).equals(cur)) {
                    dir = dirOf(route.get(i + 1).getX() - cur.getX(),
                            route.get(i + 1).getZ() - cur.getZ());
                    break;
                }
            }
            if (cur.equals(route.get(route.size() - 1))) {
                autoDrive = false;
                throttle = 0;
                brake = true;
            } else if (dir != null) {
                setYaw(dir.asRotation());
                throttle = 0.65;
                if (++routeTick > 200) { routeTick = 0; setDestination(sw, destination); }
            } else {
                route = P20bRailNetwork.route(sw, cur, destination, 26);
                if (route.isEmpty()) autoDrive = false;
            }
        }

        double mass = totalMassKg();
        double mu = sanding ? Math.min(0.36, P20bMechanics.MU_DRY + 0.06)
                : (getWorld().isRaining() ? P20bMechanics.MU_WET : P20bMechanics.MU_DRY);
        double ratedKw = electric ? P20bMechanics.ELECTRIC_POWER_KW : P20bMechanics.DIESEL_POWER_KW;
        double cap = electric ? ELECTRIC_CAPACITY_KWH : DIESEL_CAPACITY_KWH;

        // 坡道：读取前方 1 格地面高度差
        BlockPos ahead = getBlockPos().offset(getHorizontalFacing(), 2);
        while (ahead.getY() > 1 && sw.isAir(ahead)) ahead = ahead.down();
        double aheadY = ahead.getY();
        grade = Math.max(-0.03, Math.min(0.03, (aheadY - getBlockPos().getY()) * 0.015));

        double adhesionN = P20bMechanics.adhesionN(mu, mass);
        double resistN = P20bMechanics.totalResistanceN(mass, grade, speedMs);
        double tractionN = 0.0;
        double powerKw = 0.0;

        if (!brake && throttle > 0.02 && fuelKwh > 0) {
            double wantN = Math.min(adhesionN, ratedKw * 1000.0 / Math.max(2.0, speedMs)) * throttle;
            tractionN = wantN;
            powerKw = P20bMechanics.wheelPowerKw(wantN, speedMs) / 0.88;
            fuelKwh = Math.max(0.0, fuelKwh - powerKw * dt / 3600.0);
        } else if (brake && speedMs > 0.02) {
            tractionN = -mass * P20bMechanics.EMERGENCY_BRAKE_MS2;
        } else if (throttle < -0.02 && speedMs < 5.0 && fuelKwh > 0) {
            tractionN = -adhesionN * 0.35 * (-throttle);
            powerKw = P20bMechanics.wheelPowerKw(-tractionN, Math.max(1.0, speedMs)) / 0.88;
        }

        double accel = (tractionN - resistN) / mass;
        speedMs = Math.max(0.0, Math.min(P20bMechanics.MAX_SPEED_MS, speedMs + accel * dt));
        if (speedMs < 0.02) speedMs = 0.0;

        // 轨道导向 / 弯道横向力与脱轨校核
        if (onRail && speedMs > 1.0) {
            Direction heading = getHorizontalFacing();
            BlockPos rail = getBlockPos();
            Direction next = P20bRailNetwork.nextDirection(sw, rail, heading, (int) (age / 40));
            if (next != null) {
                if (next.getOpposite() != heading) {
                    double nadal = P20bMechanics.nadalRatio(speedMs, 60.0, 0.0,
                            P20bMechanics.axleLoadKn(mass, P20bMechanics.AXLES));
                    this.nadal = nadal;
                    if (nadal > P20bMechanics.NADAL_LIMIT && !derailWarned) {
                        derailWarned = true;
                        speedMs *= 0.55;
                        if (getControllingPassenger() != null)
                            getControllingPassenger().sendMessage(Text.literal(
                                    "§c[轮轨安全] Nadal Y/Q=" + String.format(Locale.ROOT, "%.2f", nadal)
                                            + " 超限，已自动降速；请撒砂或减速过弯"), true);
                    }
                    // 平滑转向到道岔分支
                    float target = next.asRotation();
                    setYaw(turnToward(getYaw(), target, 7.0F));
                } else derailWarned = false;
            }
        }

        double rad = Math.toRadians(getYaw());
        moveWithCollisions(-Math.sin(rad) * speedMs, getVelocity().y, Math.cos(rad) * speedMs);
        odometerKm += speedMs * dt / 1000.0;
        if (maintenanceTicks > 0) maintenanceTicks--;

        lastAdhesionKn = adhesionN / 1000.0;
        lastResistanceKn = resistN / 1000.0;
        lastPowerKw = powerKw;
        lastTorqueNm = tractionN * P20bMechanics.WHEEL_RADIUS_M / P20bMechanics.AXLES;
        lastCouplerKn = wagonIds.isEmpty() ? 0 : P20bMechanics.couplerForceN(
                P20bMechanics.WAGON_TARE_KG, accel, grade) / 1000.0;

        if (electric && fuelKwh < cap * 0.95 && onRailTrack()) {
            // 受电弓从载具储能池补电（模拟接触网供电）
            fuelKwh = Math.min(cap, fuelKwh + 0.02);
        }
        // 顺带驱动挂接货厢
        for (UUID id : wagonIds) {
            Entity e = findEntity(id);
            if (e instanceof P20bWagonEntity w) w.follow(this, dt);
        }
        if (++hudCooldown >= 20) hudCooldown = 0;
    }

    private boolean onRailTrack() {
        for (int dy = -1; dy <= 0; dy++) {
            BlockPos p = getBlockPos().add(0, dy, 0);
            if (getWorld().getBlockState(p).getBlock() == P20Blocks.RAIL_TRACK
                    || getWorld().getBlockState(p).getBlock() == P20Blocks.RAIL_SWITCH) return true;
        }
        return false;
    }

    private static Direction dirOf(int dx, int dz) {
        if (dx > 0) return Direction.EAST;
        if (dx < 0) return Direction.WEST;
        if (dz > 0) return Direction.SOUTH;
        if (dz < 0) return Direction.NORTH;
        return null;
    }

    private static float turnToward(float current, float target, float maxStep) {
        float d = ((target - current + 540.0F) % 360.0F) - 180.0F;
        return current + Math.max(-maxStep, Math.min(maxStep, d));
    }

    @Override
    public String hudLine() {
        return String.format(Locale.ROOT,
                "§b[2.0 机车] §f%s §7| §a%.1f km/h §7| 编组 %d 节 §7| 总重 %.0f t §7| 燃料 %.0f kWh §7| 牵引 %.0f kN / 阻力 %.0f kN%s",
                electric ? "电力机车" : "柴油机车", speedMs * 3.6, wagonCount(), totalMassKg() / 1000.0,
                fuelKwh, Math.max(0, lastPowerKw * 1000 / Math.max(2, speedMs)) / 1000.0,
                lastResistanceKn, autoDrive ? " §a[自动寻路]" : "");
    }

    /** 右键交互：普通骑乘；潜行挂接/解挂/查状态。 */
    public void interact(PlayerEntity player, boolean sneaking) {
        if (sneaking) {
            if (!unhitchLast(player)) hitchNearest(player);
            player.sendMessage(Text.literal(hudLine()), false);
        } else if (getControllingPassenger() == null) {
            player.startRiding(this);
            player.sendMessage(Text.literal("§a[驾驶] W 加速 / S 倒车 / Space 紧急制动 / Shift 撒砂增粘着 / 潜行右键挂接货厢"), false);
        }
    }

    @Override
    public boolean canAddPassenger(Entity passenger) {
        return !hasPassengers() && passenger instanceof PlayerEntity;
    }

    @Override
    public PlayerEntity getControllingPassenger() {
        return getFirstPassenger() instanceof PlayerEntity p ? p : null;
    }

    @Override
    public double getMountedHeightOffset() { return 1.55; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        electric = nbt.getBoolean("electric");
        fuelKwh = nbt.getDouble("fuelKwh");
        autoDrive = nbt.getBoolean("autoDrive");
        maintenanceTicks = nbt.getInt("maintenanceTicks");
        if (nbt.contains("destination")) destination = BlockPos.fromLong(nbt.getLong("destination"));
        wagonIds.clear();
        if (nbt.contains("wagons")) {
            for (var e : nbt.getList("wagons", net.minecraft.nbt.NbtElement.STRING_TYPE)) {
                try { wagonIds.add(UUID.fromString(e.asString())); } catch (Exception ignored) {}
            }
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("electric", electric);
        nbt.putDouble("fuelKwh", fuelKwh);
        nbt.putBoolean("autoDrive", autoDrive);
        nbt.putInt("maintenanceTicks", maintenanceTicks);
        if (destination != null) nbt.putLong("destination", destination.asLong());
        var list = new net.minecraft.nbt.NbtList();
        for (UUID id : wagonIds) list.add(net.minecraft.nbt.NbtString.of(id.toString()));
        nbt.put("wagons", list);
    }

    public void syncFromItem(net.minecraft.item.ItemStack stack) {
        electric = stack.getItem() == com.owner.techdemo.p20b.P20bItems.ELECTRIC_LOCO_KEY;
        fuelKwh = electric ? ELECTRIC_CAPACITY_KWH : DIESEL_CAPACITY_KWH;
    }
}
