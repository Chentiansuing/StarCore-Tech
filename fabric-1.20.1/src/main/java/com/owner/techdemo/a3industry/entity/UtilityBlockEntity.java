package com.owner.techdemo.a3industry.entity;

import com.owner.techdemo.a3industry.A3Industry;
import com.owner.techdemo.a3industry.A3Recipes;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a3industry.entity.AbstractVehicleEntity;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.3 Alpha 3 — 六种实用机器（真实耗电、真实物料/能量守恒）：
 * 0 自动采掘机 / 1 自动收割机 / 2 智能分拣机 / 3 高压压缩机 / 4 离心分离机 / 5 载具充电桩。
 */
public final class UtilityBlockEntity extends A3MachineBlockEntity {

    public static final int MINER = 0, HARVESTER = 1, SORTER = 2,
            COMPRESSOR = 3, CENTRIFUGE = 4, CHARGER = 5;

    public final int kind;
    public double rpm = 0.0;
    public int signal = 0;

    public UtilityBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(com.owner.techdemo.a3industry.A3BlockEntities.UTILITY, pos, state, 9);
        this.kind = kind;
    }

    @Override
    protected double ratedKw() {
        return switch (kind) {
            case MINER -> 6.0;
            case HARVESTER -> 3.0;
            case SORTER -> 1.0;
            case COMPRESSOR -> 10.0;
            case CENTRIFUGE -> 8.0;
            case CHARGER -> hasNearbyVehicle() ? 12.0 : 0.5;
            default -> 1.0;
        };
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rpm = nbt.getDouble("rpm");
        signal = nbt.getInt("signal");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("rpm", rpm);
        nbt.putInt("signal", signal);
    }

    public static void tick(World world, BlockPos pos, BlockState state, UtilityBlockEntity be) {
        if (world.isClient) return;
        if (be.kind == CHARGER) { be.tickCharger(); return; }
        if (!be.gridReady()) { be.lastPowerKw = 0; return; }
        be.lastPowerKw = be.ratedKw();
        switch (be.kind) {
            case MINER -> be.tickMiner();
            case HARVESTER -> be.tickHarvester();
            case SORTER -> be.tickSorter();
            case COMPRESSOR -> be.tickCompressor();
            case CENTRIFUGE -> be.tickCentrifuge();
            default -> {}
        }
    }

    /** 0 自动采掘机：向下 6 格寻找矿石，真实破坏并收集产物（60 tick / 块，6 kW）。 */
    private void tickMiner() {
        if (++progress < 60) return;
        progress = 0;
        for (int d = 1; d <= 6; d++) {
            BlockPos p = pos.down(d);
            BlockState st = world.getBlockState(p);
            if (!net.minecraft.registry.Registries.BLOCK.getId(st.getBlock()).getPath().contains("_ore")) continue;
            ItemStack drop = st.getBlock().getPickStack(world, p, st);
            if (drop.isEmpty()) continue;
            if (world.breakBlock(p, false)) {
                deliver(drop);
                workTicks++;
                markDirty();
            }
            return;
        }
    }

    /** 1 自动收割机：扫描 5×5×2 成熟作物，收割并回种（40 tick，3 kW）。 */
    private void tickHarvester() {
        if (++progress < 40) return;
        progress = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 0; dy <= 1; dy++) {
                    BlockPos p = pos.add(dx, dy, dz);
                    BlockState st = world.getBlockState(p);
                    if (!(st.getBlock() instanceof CropBlock crop) || !crop.isMature(st)) continue;
                    ItemStack drop = crop.getPickStack(world, p, st);
                    world.setBlockState(p, st.with(CropBlock.AGE, 0));
                    if (!drop.isEmpty()) deliver(drop);
                    workTicks++;
                    markDirty();
                    return;
                }
            }
        }
    }

    /** 2 智能分拣机：从上方容器抓取物品，按物品 ID 哈希分配到四向容器（20 tick，1 kW）。 */
    private void tickSorter() {
        if (++progress < 20) return;
        progress = 0;
        Inventory src = neighborInventory(pos.up());
        if (src == null) src = neighborInventory(pos.north());
        if (src == null) return;
        int slot = -1;
        for (int i = 0; i < src.size(); i++) {
            if (!src.getStack(i).isEmpty()) { slot = i; break; }
        }
        if (slot < 0) return;
        ItemStack take = src.getStack(slot).copy();
        take.setCount(1);
        int dir = Math.floorMod(A3Industry.idOf(take.getItem()).hashCode(), 4);
        Direction target = switch (dir) {
            case 0 -> Direction.NORTH;
            case 1 -> Direction.EAST;
            case 2 -> Direction.SOUTH;
            default -> Direction.WEST;
        };
        Inventory dst = neighborInventory(pos.offset(target));
        if (dst == null) return;
        int left = A3Industry.copyInsert(dst, take);
        if (left == 0) {
            src.getStack(slot).decrement(1);
            src.markDirty();
            workTicks++;
            markDirty();
        }
    }

    /** 3 高压压缩机：9→1 物品压缩，要求 ≥100°C 热网与 10 kW 电力（100 tick）。 */
    private void tickCompressor() {
        ThermalGrid.Grid heat = ThermalGrid.at(world, pos);
        if (heat == null || heat.peakTemp < 100.0) { progress = 0; return; }
        if (++progress < 100) return;
        progress = 0;
        for (String[] pair : A3Recipes.COMPRESS) {
            ItemStack in = A3Recipes.stack(pair[0], 9);
            int have = countItem(in.getItem());
            if (have < 9) continue;
            consumeItem(in.getItem(), 9);
            deliver(A3Recipes.stack(pair[1], 1));
            workTicks++;
            markDirty();
            return;
        }
    }

    /** 4 离心分离机：转速随供电爬升，≥6000 RPM 才允许分离（20 tick，8 kW）。 */
    private void tickCentrifuge() {
        rpm = Math.min(12000.0, rpm + 250.0);
        signal = (int) Units.clamp(rpm * 15.0 / 12000.0, 0, 15);
        if (rpm < 6000.0 || ++progress < 20) return;
        progress = 0;
        for (String[] pair : A3Recipes.CENTRIFUGE) {
            ItemStack in = A3Recipes.stack(pair[0], 1);
            if (countItem(in.getItem()) < 1) continue;
            consumeItem(in.getItem(), 1);
            deliver(A3Recipes.stack(pair[1], 1));
            workTicks++;
            markDirty();
            return;
        }
    }

    /** 5 载具充电桩：半径 6 格内给载具电芯充能，12 kW 市电真实转 0.012 kWh/tick。 */
    private List<AbstractVehicleEntity> vehicles() {
        return world.getEntitiesByClass(AbstractVehicleEntity.class,
                new Box(pos).expand(6.0), v -> true);
    }

    private boolean hasNearbyVehicle() {
        return world != null && !world.isClient && !vehicles().isEmpty();
    }

    private void tickCharger() {
        List<AbstractVehicleEntity> list = vehicles();
        if (list.isEmpty() || !gridReady()) {
            lastPowerKw = 0;
            signal = 0;
            return;
        }
        lastPowerKw = 12.0;
        double add = Units.kwhPerTick(12.0);
        double best = 0;
        for (AbstractVehicleEntity v : list) {
            v.charge(add);
            best = Math.max(best, v.energyKwh / AbstractVehicleEntity.MAX_ENERGY_KWH);
        }
        signal = (int) Units.clamp(best * 15.0, 0, 15);
        workTicks++;
    }

    private Inventory neighborInventory(BlockPos p) {
        return world.getBlockEntity(p) instanceof Inventory inv ? inv : null;
    }

    private int countItem(net.minecraft.item.Item item) {
        int n = 0;
        for (int i = 0; i < 6; i++) {
            ItemStack s = getStack(i);
            if (!s.isEmpty() && s.getItem() == item) n += s.getCount();
        }
        return n;
    }

    private void consumeItem(net.minecraft.item.Item item, int amount) {
        int left = amount;
        for (int i = 0; i < 6 && left > 0; i++) {
            ItemStack s = getStack(i);
            if (s.isEmpty() || s.getItem() != item) continue;
            int take = Math.min(left, s.getCount());
            s.decrement(take);
            left -= take;
        }
        markDirty();
    }

    private void deliver(ItemStack stack) {
        for (int i = 6; i < 9 && !stack.isEmpty(); i++) {
            ItemStack s = getStack(i);
            if (s.isEmpty()) { setStack(i, stack.copy()); stack.setCount(0); }
            else if (ItemStack.canCombine(s, stack)) {
                int n = Math.min(stack.getCount(), s.getMaxCount() - s.getCount());
                s.increment(n);
                stack.decrement(n);
                setStack(i, s);
            }
        }
        if (!stack.isEmpty()) A3Industry.pushOutput(world, pos, stack);
    }

    public String statusLine() {
        String name = switch (kind) {
            case MINER -> "自动采掘机";
            case HARVESTER -> "自动收割机";
            case SORTER -> "智能分拣机";
            case COMPRESSOR -> "高压压缩机";
            case CENTRIFUGE -> "离心分离机";
            default -> "载具充电桩";
        };
        String extra = kind == CENTRIFUGE ? " §7| 转速 §f" + Units.rpm(rpm)
                : kind == CHARGER ? " §7| 覆盖载具 §f" + (world == null ? 0 : vehicles().size())
                : " §7| 累计 §f" + workTicks;
        return "§b[" + name + "] §f" + (enabled ? "运行" : "关闭")
                + " §7| 功率 §f" + Units.power(lastPowerKw) + extra;
    }
}
