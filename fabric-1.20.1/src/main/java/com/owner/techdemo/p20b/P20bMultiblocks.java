package com.owner.techdemo.p20b;

import com.owner.techdemo.p20b.entity.P20bLocomotiveEntity;
import com.owner.techdemo.p20b.entity.P20bWagonEntity;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 2.0 原型 2 — 多方块结构引擎（模板扫描 / 结构校验 / 激活运行 / 失稳停机）。
 * 与 1.3 的单方块机器不同：结构必须由多块框架 + 核心按真实空间模板组装，
 * 核心每 tick 校验结构完整性，失稳即停机并给出缺失位置。
 */
public final class P20bMultiblocks {

    public static final String[] NAMES = {
            "机车整备库 5×5×5", "轨道衡 5×3×5", "轨枕铺设机 3×3×3", "重载装车塔 5×5×5"
    };

    /** 生成矩形外壳模板（不含核心；核心在 (0,0,0)）。 */
    public static List<BlockPos> shell(int rx, int ry, int rz) {
        List<BlockPos> out = new ArrayList<>();
        for (int x = -rx; x <= rx; x++)
            for (int y = -ry; y <= ry; y++)
                for (int z = -rz; z <= rz; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    boolean edge = Math.abs(x) == rx || Math.abs(y) == ry || Math.abs(z) == rz;
                    if (edge) out.add(new BlockPos(x, y, z));
                }
        return out;
    }

    /** 生成承重底板模板。 */
    public static List<BlockPos> deck(int rx, int rz, int y) {
        List<BlockPos> out = new ArrayList<>();
        for (int x = -rx; x <= rx; x++)
            for (int z = -rz; z <= rz; z++)
                if (!(x == 0 && y == 0 && z == 0)) out.add(new BlockPos(x, y, z));
        return out;
    }

    public static List<BlockPos> template(int kind) {
        return switch (kind) {
            case 0 -> shell(2, 2, 2);
            case 1 -> deck(2, 2, -1);
            case 2 -> shell(1, 1, 1);
            case 3 -> shell(2, 2, 2);
            default -> List.of();
        };
    }

    /** 模板中缺失或非框架方块的位置数。 */
    public static int missing(World world, BlockPos core, int kind, Block frame) {
        int miss = 0;
        for (BlockPos rel : template(kind)) {
            if (world.getBlockState(core.add(rel)).getBlock() != frame) miss++;
        }
        return miss;
    }

    /** 结构钢架强度校核：总载荷 / 框架有效截面积。 */
    public static double frameStressMpa(double loadKg, int frameBlocks) {
        double areaM2 = Math.max(1, frameBlocks) * 0.014; // 每块 140 cm² 钢架截面
        return P20bMechanics.frameStressMpa(loadKg * P20bMechanics.G, areaM2);
    }

    public static String describe(int kind) {
        return switch (kind) {
            case 0 -> "机车整备库：框架 p20b_frame 5×5×5 外壳 + p20b_depot_core 核心；自动为 10 格内实体机车充能与检修";
            case 1 -> "轨道衡：框架 p20b_frame 5×3×5 底板 + p20b_scale_core 核心；实时称量实体列车总质量与轴重并校核安全系数";
            case 2 -> "轨枕铺设机：框架 p20b_frame 3×3×3 外壳 + p20b_layer_core 核心；向核心前方自动铺设重轨与轨枕";
            case 3 -> "重载装车塔：框架 p20b_frame 5×5×5 外壳 + p20b_tower_core 核心；把核心库存装入 8 格内实体货厢";
            default -> "未知结构";
        };
    }

    /** 多方块结构运行态：执行真实功能，返回一行状态读数。 */
    public static String run(ServerWorld world, BlockPos core, int kind, int frameCount, int tick,
                             net.minecraft.inventory.Inventory inventory, Runnable markDirty) {
        double stress = frameStressMpa(P20bMechanics.LOCO_MASS_KG, frameCount);
        double sf = P20bMechanics.safetyFactor(stress);
        return switch (kind) {
            case 0 -> {
                int n = 0;
                double charged = 0;
                for (var e : world.getEntitiesByClass(P20bLocomotiveEntity.class,
                        new net.minecraft.util.math.Box(core).expand(10.0), x -> true)) {
                    charged += e.charge(0.03);
                    e.maintenanceTicks = 200;
                    n++;
                }
                if (n > 0) markDirty.run();
                yield String.format(Locale.ROOT, "整备 %d 台 | 充能 %.3f kWh | 钢架 %.1f MPa (SF %.1f)",
                        n, charged, stress, sf);
            }
            case 1 -> {
                double mass = 0;
                int cars = 0;
                for (var e : world.getEntitiesByClass(P20bLocomotiveEntity.class,
                        new net.minecraft.util.math.Box(core).expand(8.0), x -> true)) {
                    mass += e.totalMassKg();
                    cars++;
                }
                for (var e : world.getEntitiesByClass(P20bWagonEntity.class,
                        new net.minecraft.util.math.Box(core).expand(8.0), x -> true)) {
                    mass += e.totalMassKg();
                    cars++;
                }
                yield String.format(Locale.ROOT, "称量 %d 节 | 总重 %.1f t | 轴重 %.1f kN | SF %.1f",
                        cars, mass / 1000.0, P20bMechanics.axleLoadKn(Math.max(1, mass), 6), sf);
            }
            case 2 -> {
                BlockPos ahead = core.offset(Direction.NORTH, 2);
                boolean placed = false;
                Block sleeper = net.minecraft.registry.Registries.BLOCK.get(TechId.railSleeper());
                Block rail = com.owner.techdemo.p20proto.P20Blocks.RAIL_TRACK;
                if (world.getBlockState(ahead.down()).isAir()) {
                    world.setBlockState(ahead.down(), sleeper.getDefaultState());
                    placed = true;
                }
                if (world.getBlockState(ahead).isAir()) {
                    world.setBlockState(ahead, rail.getDefaultState());
                    placed = true;
                }
                yield placed ? "已铺设 1 段轨枕+重轨 | SF " + String.format(Locale.ROOT, "%.1f", sf)
                        : "前方轨道已铺满 | SF " + String.format(Locale.ROOT, "%.1f", sf);
            }
            case 3 -> {
                int loaded = 0;
                for (var w : world.getEntitiesByClass(P20bWagonEntity.class,
                        new net.minecraft.util.math.Box(core).expand(8.0), x -> true)) {
                    for (int i = 0; i < inventory.size(); i++) {
                        ItemStack st = inventory.getStack(i);
                        if (st.isEmpty()) continue;
                        if (w.insert(st)) { loaded++; markDirty.run(); break; }
                    }
                }
                yield String.format(Locale.ROOT, "装车 %d 节 | 钢架 %.1f MPa (SF %.1f)", loaded, stress, sf);
            }
            default -> "未激活";
        };
    }

    /** 避免与 TechDemo.id 重复的小工具（保持本包独立）。 */
    static final class TechId {
        static net.minecraft.util.Identifier railSleeper() {
            return new net.minecraft.util.Identifier("starcoretech", "p20_sleeper");
        }
    }

    private P20bMultiblocks() {}
}
