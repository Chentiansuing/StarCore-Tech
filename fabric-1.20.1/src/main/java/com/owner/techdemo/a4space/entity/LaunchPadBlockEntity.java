package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.A4BlockEntities;
import com.owner.techdemo.a4space.A4Entities;
import com.owner.techdemo.a4space.A4Space;
import com.owner.techdemo.a4space.OrbitalMechanics;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.3 Alpha 4 — 液体火箭发射台：市电 12 kW + 从周围推进剂储罐真实抽取燃料/氧化剂。
 *
 * 点火前严格校验科技门槛、市电与推进剂质量；推进剂按真实 mB → kg 折算扣除，
 * 发射后储存在火箭实体内由齐奥尔科夫斯基方程逐 tick 消耗。
 */
public final class LaunchPadBlockEntity extends A4MachineBlockEntity {

    public static final double RATED_KW = 12.0;

    public String lastStatus = "待命";
    public int launches = 0;

    public LaunchPadBlockEntity(BlockPos pos, BlockState state) {
        super(A4BlockEntities.LAUNCH_PAD, pos, state, 0);
    }

    @Override protected double ratedKw() { return RATED_KW; }

    public static void tick(World world, BlockPos pos, BlockState state, LaunchPadBlockEntity be) {
        if (world.isClient) return;
        be.lastPowerKw = be.gridReady() ? RATED_KW : 0.0;
    }

    /** 扫描 4 格半径内的推进剂储罐。 */
    private List<PropellantTankBlockEntity> tanks(World world) {
        List<PropellantTankBlockEntity> out = new ArrayList<>();
        if (world == null || pos == null) return out;
        for (int dx = -4; dx <= 4; dx++)
            for (int dy = -2; dy <= 4; dy++)
                for (int dz = -4; dz <= 4; dz++) {
                    if (dx * dx + dz * dz > 18) continue;
                    if (world.getBlockEntity(pos.add(dx, dy, dz)) instanceof PropellantTankBlockEntity t
                            && t.amountMb > 0) out.add(t);
                }
        return out;
    }

    /** 当前可汇集的燃料/氧化剂质量 (kg)。 */
    public double[] availableKg(int propType) {
        OrbitalMechanics.Propellant p = propType == 1
                ? OrbitalMechanics.Propellant.LH2_LOX : OrbitalMechanics.Propellant.RP1_LOX;
        double fuel = 0.0, ox = 0.0;
        for (PropellantTankBlockEntity t : tanks(world)) {
            double kg = t.massKg();
            if (p.fuelId.equals(t.fluidId)) fuel += kg;
            else if (p.oxidizerId.equals(t.fluidId)) ox += kg;
        }
        return new double[] { fuel, ox };
    }

    /** 满装 30 t 推进剂所需的燃料/氧化剂质量 (kg)。 */
    public static double[] requiredKg(int propType) {
        // RP-1:LOX ≈ 1:2.56；LH2:LOX ≈ 1:8
        double fuelFrac = propType == 1 ? 1.0 / 9.0 : 1.0 / 3.56;
        return new double[] { RocketEntity.MAX_PROP_KG * fuelFrac,
                RocketEntity.MAX_PROP_KG * (1.0 - fuelFrac) };
    }

    /** 执行一次真实发射；返回给玩家的结果消息。 */
    public String launch(ServerWorld sw, PlayerEntity player, int propType, int payload) {
        A3Tech tech = A3Tech.get(sw);
        if (!tech.has("a4s_propulsion") || !tech.has("a4s_guidance")) {
            return "§c[发射拒绝] 需要先解锁科技「拉瓦尔喷管与液体火箭发动机」与「惯性制导与轨道入轨控制」";
        }
        OrbitalMechanics.Propellant prop = propType == 1
                ? OrbitalMechanics.Propellant.LH2_LOX : OrbitalMechanics.Propellant.RP1_LOX;
        if (propType == 1 && !tech.has("a4s_cryo")) {
            return "§c[发射拒绝] 液氢液氧需先解锁「低温推进与深冷储存」";
        }
        if (!gridReady()) {
            return "§c[发射拒绝] 发射台 12 kW 市电未就绪，无法驱动涡轮泵与制导系统";
        }
        double[] avail = availableKg(propType);
        double[] req = requiredKg(propType);
        if (avail[0] < req[0] * 0.95 || avail[1] < req[1] * 0.95) {
            return "§c[推进剂不足] " + prop.label
                    + " §7燃料 §f" + Units.mass(avail[0]) + "/" + Units.mass(req[0])
                    + " §7氧化剂 §f" + Units.mass(avail[1]) + "/" + Units.mass(req[1])
                    + " §7| 请在 4 格内用流体管道接推进剂储罐";
        }
        // 真实扣除（按 mB → kg）
        double gotFuel = drawMass(prop.fuelId, req[0]);
        double gotOx = drawMass(prop.oxidizerId, req[1]);
        double totalKg = gotFuel + gotOx;
        double actualFuelFrac = totalKg > 0 ? gotFuel / totalKg : 0.0;
        double estDv = OrbitalMechanics.tsiolkovsky(
                RocketEntity.DRY_KG + totalKg, RocketEntity.DRY_KG, prop.ispSea * 1.05);

        RocketEntity rocket = A4Entities.ROCKET_TYPE.create(sw);
        if (rocket == null) return "§c[发射失败] 火箭实体创建失败";
        rocket.propType = propType;
        rocket.propKg = Math.min(RocketEntity.MAX_PROP_KG, totalKg);
        rocket.payload = payload;
        rocket.ownerUuid = player.getUuid();
        rocket.callsign = "SCT-" + (launches + 1);
        rocket.launchX = pos.getX() + 0.5;
        rocket.launchZ = pos.getZ() + 0.5;
        rocket.baseY = pos.getY() + 1.0;
        rocket.setPosition(rocket.launchX, rocket.baseY, rocket.launchZ);
        rocket.setYaw(player.getYaw());
        if (!sw.spawnEntity(rocket)) return "§c[发射失败] 火箭实体生成失败";
        player.startRiding(rocket);
        launches++;
        lastStatus = "已发射 " + rocket.callsign;
        markDirty();
        double needDv = OrbitalMechanics.deltaVBudget(A4Space.TARGET_ORBIT_KM * 1000.0);
        return "§a[点火成功] " + rocket.callsign + " §7| " + prop.label
                + " §7| 装填 §f" + Units.mass(rocket.propKg)
                + " (燃料占比 " + Units.fmt(actualFuelFrac * 100, 1) + "%)"
                + " §7| Δv §f" + Units.fmt(estDv, 0) + "/" + Units.fmt(needDv, 0) + " m/s"
                + (estDv < needDv ? " §c[Δv 不足，无法入轨]" : " §a[入轨预算充足]")
                + " §7| 按住 §fW §7点火 · 目标 " + Units.fmt(A4Space.TARGET_ORBIT_KM, 0) + " km";
    }

    /** 从附近储罐真实抽出指定质量 (kg)，返回实得质量。 */
    private double drawMass(String fluidId, double wantKg) {
        double left = wantKg;
        double got = 0.0;
        for (PropellantTankBlockEntity t : tanks(world)) {
            if (left <= 0.001) break;
            if (!fluidId.equals(t.fluidId)) continue;
            double kgPerMb = PropellantTankBlockEntity.kgPerMb(fluidId);
            int mb = (int) Math.ceil(left / kgPerMb);
            int taken = t.drain(mb);
            got += taken * kgPerMb;
            left -= taken * kgPerMb;
        }
        return got;
    }

    public int signal() {
        double[] avail = availableKg(0);
        double[] req = requiredKg(0);
        double ratio = Math.min(avail[0] / Math.max(1, req[0]), avail[1] / Math.max(1, req[1]));
        return (int) Units.clamp(Math.floor(ratio * 12.0) + (lastPowerKw > 0 ? 3 : 0), 0, 15);
    }

    public String statusLine() {
        double[] a = availableKg(0);
        double[] r = requiredKg(0);
        return "§b[发射台] §7市电 §f" + Units.power(lastPowerKw)
                + " §7| RP-1 §f" + Units.mass(a[0]) + "/" + Units.mass(r[0])
                + " §7| LOX §f" + Units.mass(a[1]) + "/" + Units.mass(r[1])
                + " §7| 已发射 §f" + launches + " §7| " + lastStatus;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        launches = nbt.getInt("launches");
        lastStatus = nbt.getString("lastStatus");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("launches", launches);
        nbt.putString("lastStatus", lastStatus);
    }
}
