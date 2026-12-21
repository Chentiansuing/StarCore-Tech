package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 蓄电池（1 kWh = 1000 Wh）：有主电源时以 5A 充电；电网无主电源时以 8A 放电顶替。
 * 充放电按求解器给出的每节点电流实时结算（1 tick = 0.001 h 时间压缩），NBT 持久化。
 */
public class BatteryBlockEntity extends BlockEntity {
    public static final double CAPACITY_WH = 1000.0;
    private double chargeWh = 0.0;
    private double lastFlow = 0.0;

    public BatteryBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.BATTERY, pos, state);
    }

    public double getChargeWh() { return chargeWh; }
    public double getLastFlow() { return lastFlow; }

    public static void tick(World world, BlockPos pos, BlockState state, BatteryBlockEntity be) {
        if (world.isClient) return;
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double flow = g.flowAt(pos);
        if (Math.abs(flow - be.lastFlow) > 0.001) {
            be.lastFlow = flow;
            be.markDirty();
        }
        if (Math.abs(flow) > 1e-6) {
            // flow > 0 放电（电量减少）；flow < 0 充电（电量增加）
            double next = be.chargeWh - flow * MainsGrid.NOMINAL_V * MainsGrid.HOURS_PER_TICK;
            be.chargeWh = Math.max(0.0, Math.min(CAPACITY_WH, next));
            be.markDirty();
        }
    }

    /** 当前工作模式（用于右键显示） */
    public String modeText() {
        if (lastFlow > 0.05) return "§a放电 " + String.format("%.1f", lastFlow) + "A";
        if (lastFlow < -0.05) return "§e充电 " + String.format("%.1f", -lastFlow) + "A";
        return "§7待机";
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("chargeWh", chargeWh);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        chargeWh = Math.max(0.0, Math.min(CAPACITY_WH, nbt.getDouble("chargeWh")));
    }
}
