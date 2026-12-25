package com.owner.techdemo.a3industry.entity;

import com.owner.techdemo.a3industry.Units;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 3 — 可驾驶载具基类（服务端权威物理 + 统一 SI 单位仪表）。
 *
 * 载具能量以 kWh 计（与市电时间压缩一致：1 tick = 0.001 h），
 * 只能由总装产出的聚变电芯/充电桩补充，不存在无限动力。
 */
public abstract class AbstractVehicleEntity extends Entity {

    public static final double MAX_ENERGY_KWH = 40.0;
    public static final double START_ENERGY_KWH = 12.0;

    public double energyKwh = START_ENERGY_KWH;
    public double odometerKm = 0.0;
    public double speedMs = 0.0;
    public double lastPowerKw = 0.0;
    public double lastTorqueNm = 0.0;
    public double lastLiftN = 0.0;

    /** 客户端输入经网络包同步到服务端，仅骑乘者有效。 */
    public float ctrlForward = 0.0F;
    public float ctrlSideways = 0.0F;
    public boolean ctrlJump = false;
    public boolean ctrlSneak = false;
    public int ctrlAge = 0;

    protected int hudTimer = 0;
    protected String status = "待机";

    protected AbstractVehicleEntity(EntityType<?> type, World world) {
        super(type, world);
        this.ignoreCameraFrustum = true;
    }

    public void setControls(float forward, float sideways, boolean jump, boolean sneak) {
        this.ctrlForward = (float) Units.clamp(forward, -1.0, 1.0);
        this.ctrlSideways = (float) Units.clamp(sideways, -1.0, 1.0);
        this.ctrlJump = jump;
        this.ctrlSneak = sneak;
        this.ctrlAge = 0;
    }

    /** 按真实功率 kW 消耗 1 tick 电能，返回实际供电比例（0..1）。 */
    protected double drawPower(double wantKw) {
        if (wantKw <= 0) return 1.0;
        double need = Units.kwhPerTick(wantKw);
        double got = Math.min(energyKwh, need);
        energyKwh = Math.max(0.0, energyKwh - got);
        return got / need;
    }

    public double charge(double kwh) {
        double add = Math.min(Math.max(0.0, kwh), MAX_ENERGY_KWH - energyKwh);
        energyKwh += add;
        return add;
    }

    public double estimatedRangeKm(double kwPerKmh) {
        // 粗略续航估算：以当前平均能耗外推，仅作 HUD 参考
        if (kwPerKmh <= 0) return 0;
        double kwhPerKm = kwPerKmh * 0.02;
        return kwhPerKm > 0 ? energyKwh / kwhPerKm : 0;
    }

    @Override
    protected void initDataTracker() {}

    @Override
    public boolean canAddPassenger(Entity passenger) {
        return !hasPassengers() && passenger instanceof PlayerEntity;
    }

    @Override
    public PlayerEntity getControllingPassenger() {
        return getFirstPassenger() instanceof PlayerEntity p ? p : null;
    }

    @Override
    public double getMountedHeightOffset() { return 0.95; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean canBeHitByProjectile() { return true; }

    @Override
    public void tick() {
        super.tick();
        ctrlAge++;
        if (ctrlAge > 8) { ctrlForward = 0; ctrlSideways = 0; ctrlJump = false; ctrlSneak = false; }
        if (!getWorld().isClient) {
            tickVehicle();
            if (++hudTimer >= 40) {
                hudTimer = 0;
                PlayerEntity rider = getControllingPassenger();
                if (rider != null) rider.sendMessage(Text.literal(hudLine()), true);
            }
        }
    }

    /** 各载具实现自己的 SI 单位物理。 */
    protected abstract void tickVehicle();

    /** 仪表盘一行读数（统一单位）。 */
    public abstract String hudLine();

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        energyKwh = Units.clamp(nbt.getDouble("energyKwh"), 0, MAX_ENERGY_KWH);
        odometerKm = Math.max(0, nbt.getDouble("odometerKm"));
        speedMs = Math.max(0, nbt.getDouble("speedMs"));
        lastPowerKw = Math.max(0, nbt.getDouble("lastPowerKw"));
        lastTorqueNm = Math.max(0, nbt.getDouble("lastTorqueNm"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putDouble("energyKwh", energyKwh);
        nbt.putDouble("odometerKm", odometerKm);
        nbt.putDouble("speedMs", speedMs);
        nbt.putDouble("lastPowerKw", lastPowerKw);
        nbt.putDouble("lastTorqueNm", lastTorqueNm);
    }

    /** 沿当前朝向合成水平速度并让 Minecraft 处理碰撞。 */
    protected void moveWithCollisions(double vx, double vy, double vz) {
        Vec3d before = getPos();
        setVelocity(vx, vy, vz);
        move(net.minecraft.entity.MovementType.SELF, getVelocity());
        double dx = getPos().x - before.x;
        double dz = getPos().z - before.z;
        odometerKm += Math.hypot(dx, dz) / 1000.0;
    }
}
