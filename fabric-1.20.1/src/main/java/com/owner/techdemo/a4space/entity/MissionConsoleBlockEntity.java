package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.A4BlockEntities;
import com.owner.techdemo.a4space.A4Space;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** 1.3 Alpha 4 — 任务控制台：把已链路遥感卫星的真实数据按市场合同结算为企业币。 */
public final class MissionConsoleBlockEntity extends A4MachineBlockEntity {

    public static final double RATED_KW = 3.0;
    /** 每单位遥感数据的合同价（企业币） */
    public static final long CONTRACT_COINS = 80L;

    public long totalPaid = 0L;
    public int contractsDone = 0;

    public MissionConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(A4BlockEntities.MISSION_CONSOLE, pos, state, 0);
    }

    @Override protected double ratedKw() { return RATED_KW; }

    public static void tick(World world, BlockPos pos, BlockState state, MissionConsoleBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        boolean power = be.gridReady();
        be.lastPowerKw = power ? RATED_KW : 0.0;
        if (!power || be.workTicks % 100 != 0) return;
        EconLedger ledger = EconLedger.get(sw);
        for (SatelliteEntity sat : sw.getEntitiesByClass(SatelliteEntity.class,
                new Box(pos).expand(80.0, 256.0, 80.0), s -> true)) {
            if (!sat.linked || sat.payload != A4Space.PAYLOAD_OBSERVER || sat.dataUnits < 1.0) continue;
            sat.dataUnits -= 1.0;
            if (sat.ownerUuid != null) ledger.deposit(sat.ownerUuid, CONTRACT_COINS);
            else ledger.deposit(java.util.UUID.nameUUIDFromBytes("SCT-ORBIT".getBytes()), CONTRACT_COINS);
            sat.paidCoins += CONTRACT_COINS;
            be.totalPaid += CONTRACT_COINS;
            be.contractsDone++;
            ledger.markDirty();
        }
        if (be.contractsDone > 0) be.markDirty();
    }

    public int signal() {
        return (int) Units.clamp(contractsDone, 0, 15);
    }

    public String statusLine() {
        return "§b[任务控制台] §7电耗 §f" + Units.power(lastPowerKw)
                + " §7| 遥感合同 §f" + CONTRACT_COINS + " 币/单位"
                + " §7| 已结算 §f" + contractsDone + " 单"
                + " §7| 累计收入 §f" + totalPaid + " 币";
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        totalPaid = nbt.getLong("totalPaid");
        contractsDone = nbt.getInt("contractsDone");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putLong("totalPaid", totalPaid);
        nbt.putInt("contractsDone", contractsDone);
    }
}
