package com.owner.techdemo.b1integration.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.entity.A6MachineBlockEntity;
import com.owner.techdemo.b1integration.B1Integration;
import com.owner.techdemo.b1integration.IntegrationMechanics;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Beta 1 — MES 制造执行主控台：汇总设备 OEE、瓶颈与四网运行态势。 */
public final class MesConsoleBlockEntity extends B1MachineBlockEntity {

    public static final int SCAN_TICKS = 40;
    public double lastOee = 0.0;
    public int deviceCount = 0;
    public double totalKw = 0.0;

    public MesConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(com.owner.techdemo.b1integration.B1BlockEntities.MES, pos, state, 4);
    }

    @Override
    protected double ratedKw() { return B1Integration.MES_KW; }

    @Override
    public int signal() {
        return (int) Units.clamp(Math.round(lastOee * 15.0), 0, 15);
    }

    @Override
    public String statusLine() {
        return "§b[MES 主控台] §fOEE §a" + IntegrationMechanics.pct(lastOee)
                + " §7| 设备 §f" + deviceCount
                + " §7| 汇总负载 §f" + Units.power(totalKw)
                + " §7| " + (enabled ? "在线" : "关闭");
    }

    public static void tick(World world, BlockPos pos, BlockState state, MesConsoleBlockEntity be) {
        if (world.isClient) return;
        if (!be.gridReady()) { be.lastPowerKw = 0.0; return; }
        be.lastPowerKw = B1Integration.MES_KW;
        be.workTicks++;
        if (be.workTicks % SCAN_TICKS != 0) return;

        ServerWorld sw = (ServerWorld) world;
        int count = 0;
        double kw = 0.0;
        for (int dx = -10; dx <= 10; dx++)
            for (int dy = -4; dy <= 6; dy++)
                for (int dz = -10; dz <= 10; dz++) {
                    if (sw.getBlockEntity(pos.add(dx, dy, dz)) instanceof B1MachineBlockEntity m
                            && m.enabled && !m.tripped) {
                        count++;
                        kw += m.lastPowerKw;
                    } else if (sw.getBlockEntity(pos.add(dx, dy, dz)) instanceof A6MachineBlockEntity m
                            && m.isEnabled()) {
                        count++;
                        kw += m.lastPowerKw;
                    }
                }
        int iso = A6MachineBlockEntity.cleanroomIso(world, pos);
        double quality = Units.clamp(B1Integration.QC_BASE_YIELD - (iso - 3) * 0.02, 0.55, 0.98);
        double mtbf = 200.0 + Math.min(200.0, count * 8.0);
        double mttr = 2.0 + Math.max(0.0, (kw - 20.0) * 0.05);
        double actualCycle = B1Integration.CNC_CYCLE_S / Math.max(0.35, quality);
        be.lastOee = IntegrationMechanics.oee(mtbf, mttr, B1Integration.CNC_CYCLE_S, actualCycle, quality);
        be.deviceCount = count;
        be.totalKw = kw;
        be.markDirty();
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        lastOee = nbt.getDouble("lastOee");
        deviceCount = nbt.getInt("deviceCount");
        totalKw = nbt.getDouble("totalKw");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("lastOee", lastOee);
        nbt.putInt("deviceCount", deviceCount);
        nbt.putDouble("totalKw", totalKw);
    }

}
