package com.owner.techdemo.b1integration.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.A6Items;
import com.owner.techdemo.a6semiconductor.A6Semiconductor;
import com.owner.techdemo.a6semiconductor.entity.A6MachineBlockEntity;
import com.owner.techdemo.b1integration.B1Integration;
import com.owner.techdemo.b1integration.B1Items;
import com.owner.techdemo.econ177a.EconLedger;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.thermal301a.Thermal301aItems;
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

/** 1.3 Beta 1 — 8 类自动化工位：OHT / AGV / 机械臂 / CNC / 视觉质检 / AS/RS / 能源路由器 / 工业网关。 */
public final class B1WorkBlockEntity extends B1MachineBlockEntity {

    public static final UUID ORDER_ACCOUNT =
            UUID.nameUUIDFromBytes("starcoretech:b1_gateway".getBytes(StandardCharsets.UTF_8));

    public final int kind;
    public double chargeKwh = 0.0;
    public double scrapCount = 0.0;

    public B1WorkBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(com.owner.techdemo.b1integration.B1BlockEntities.WORK, pos, state, 4);
        this.kind = kind;
    }

    @Override
    protected double ratedKw() {
        switch (kind) {
            case B1Integration.OHT: return B1Integration.OHT_KW;
            case B1Integration.AGV: return B1Integration.AGV_CHARGE_KW;
            case B1Integration.ARM: return B1Integration.ARM_KW;
            case B1Integration.CNC: return B1Integration.CNC_KW;
            case B1Integration.QC: return B1Integration.QC_KW;
            case B1Integration.ASRS: return B1Integration.ASRS_KW;
            case B1Integration.ROUTER: return B1Integration.ROUTER_KW;
            default: return B1Integration.GATEWAY_KW;
        }
    }

    @Override
    public double mainsProtectionRating() {
        return kind == B1Integration.ROUTER ? B1Integration.ROUTER_LIMIT_A : 0.0;
    }

    @Override
    public boolean mainsConducts(World world, BlockPos pos) {
        return !(kind == B1Integration.ROUTER && tripped);
    }

    @Override
    public boolean mainsTrip(World world, BlockPos pos) {
        if (kind == B1Integration.ROUTER) {
            tripped = true;
            markDirty();
            return true;
        }
        return false;
    }

    /** 工位理想节拍 (tick)。 */
    public int cycleTicks() {
        switch (kind) {
            case B1Integration.OHT: return 200;     // 10 s
            case B1Integration.AGV: return 200;     // 10 s / 充电周期
            case B1Integration.ARM: return 90;      // 4.5 s
            case B1Integration.CNC: return 240;     // 12 s
            case B1Integration.QC: return 60;       // 3 s
            case B1Integration.ASRS: return 100;    // 5 s
            case B1Integration.ROUTER: return 40;   // 2 s 巡检
            default: return 400;                    // 20 s 订单节拍
        }
    }

    @Override
    public String statusLine() {
        String label;
        switch (kind) {
            case B1Integration.OHT: label = "OHT 天车"; break;
            case B1Integration.AGV: label = "AGV 充电桩"; break;
            case B1Integration.ARM: label = "六轴机械臂"; break;
            case B1Integration.CNC: label = "CNC 数控机床"; break;
            case B1Integration.QC: label = "视觉质检"; break;
            case B1Integration.ASRS: label = "AS/RS 立体库"; break;
            case B1Integration.ROUTER: label = "能源路由器"; break;
            default: label = "工业网关"; break;
        }
        String extra = kind == B1Integration.AGV
                ? " §7| 电芯 §f" + Units.kwh(chargeKwh) + "/" + Units.kwh(B1Integration.AGV_BATTERY_KWH)
                : kind == B1Integration.GATEWAY
                        ? " §7| 国库结算 §f" + Units.fmt(processedCount) + " 单"
                        : kind == B1Integration.QC
                                ? " §7| 报废 §f" + Units.fmt(scrapCount)
                                : "";
        return "§b[" + label + "] §7" + (enabled ? (tripped ? "§c过载跳闸" : "§a运行") : "§7停止")
                + " §7| 功率 §f" + Units.power(lastPowerKw)
                + " §7| 进度 §f" + progress + "/" + cycleTicks() + extra;
    }

    public static void tick(World world, BlockPos pos, BlockState state, B1WorkBlockEntity be) {
        if (world.isClient) return;
        if (!be.enabled || be.tripped) { be.lastPowerKw = 0.0; return; }
        if (!be.gridReady()) { be.lastPowerKw = 0.0; return; }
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
            case B1Integration.OHT:
                if (consumeInput(A6Items.SILICON_WAFER)) {
                    emitOutput(A6Items.PROCESSED_WAFER);
                    processedCount++;
                }
                break;
            case B1Integration.AGV:
                if (!getStack(0).isEmpty() && getStack(0).isOf(B1Items.AGV_BATTERY)) {
                    chargeKwh += B1Integration.AGV_CHARGE_KW * cycleTicks() * B1Integration.TICK_H;
                    if (chargeKwh >= B1Integration.AGV_BATTERY_KWH) {
                        chargeKwh -= B1Integration.AGV_BATTERY_KWH;
                        removeStack(0, 1);
                        emitOutput(B1Items.EDGE_NODE);
                        processedCount++;
                    }
                }
                break;
            case B1Integration.ARM:
                if (consumeInput(B1Items.SERVO_DRIVE)) {
                    emitOutput(B1Items.HARMONIC_REDUCER);
                    processedCount++;
                }
                break;
            case B1Integration.CNC:
                if (consumeInput(Thermal301aItems.ALLOY_PLATE)
                        && consumeFluid(sw, pos, A6Semiconductor.FLUID_COOLANT, B1Integration.CNC_COOLANT_MB)
                                == B1Integration.CNC_COOLANT_MB) {
                    emitOutput(B1Items.LINEAR_RAIL);
                    dumpHeat(sw, pos, B1Integration.CNC_HEAT_KJ);
                    processedCount++;
                }
                break;
            case B1Integration.QC:
                if (consumeInput(A6Items.DIE_GOOD)) {
                    int iso = A6MachineBlockEntity.cleanroomIso(world, pos);
                    double yieldRate = Units.clamp(B1Integration.QC_BASE_YIELD - (iso - 3) * 0.02, 0.55, 0.98);
                    if (sw.random.nextDouble() < yieldRate) {
                        emitOutput(A6Items.LOGIC_CHIP);
                        processedCount++;
                    } else {
                        scrapCount++;
                    }
                }
                break;
            case B1Integration.ASRS:
                if (consumeInput(B1Items.FIBER_PATCH)) {
                    emitOutput(B1Items.OHT_TROLLEY);
                    processedCount++;
                }
                break;
            case B1Integration.ROUTER:
                MainsGrid.Grid grid = MainsGrid.at(world, pos);
                if (grid != null && grid.current > B1Integration.ROUTER_LIMIT_A) {
                    tripped = true;
                }
                break;
            case B1Integration.GATEWAY:
                if (consumeInput(A6Items.LOGIC_CHIP)) {
                    EconLedger.get(sw).mint(ORDER_ACCOUNT, B1Integration.GATEWAY_ORDER_COIN, 0);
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
        chargeKwh = nbt.getDouble("chargeKwh");
        scrapCount = nbt.getDouble("scrapCount");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("chargeKwh", chargeKwh);
        nbt.putDouble("scrapCount", scrapCount);
    }
}
