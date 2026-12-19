#!/usr/bin/env python3
"""Alpha2 build152a: finish registration layer, version, translations and docs.

The 10 BlockEntity classes and 33 resource sets already exist; this script
generates the missing Blocks / BlockEntities / Events java files and patches
all version-bearing files. Safe to re-run.
"""
import json, os, sys

root = sys.argv[1] if len(sys.argv) > 1 else "."
java_base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha2d"
res = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech/lang"
os.makedirs(java_base, exist_ok=True)

MACHINES = [
    ("tokamak_reactor", "TokamakReactor", "TOKAMAK_REACTOR", 12.0, 15, "CYAN"),
    ("particle_accelerator", "ParticleAccelerator", "PARTICLE_ACCELERATOR", 10.0, 12, "BLUE"),
    ("particle_collider", "ParticleCollider", "PARTICLE_COLLIDER", 11.0, 12, "MAGENTA"),
    ("fusion_generator", "FusionGenerator", "FUSION_GENERATOR", 10.0, 14, "ORANGE"),
    ("plasma_containment", "PlasmaContainment", "PLASMA_CONTAINMENT", 11.0, 13, "PURPLE"),
    ("synchrotron", "Synchrotron", "SYNCHROTRON", 10.0, 12, "LIGHT_BLUE"),
    ("neutron_beam", "NeutronBeam", "NEUTRON_BEAM", 9.0, 11, "GRAY"),
    ("antimatter_containment", "AntimatterContainment", "ANTIMATTER_CONTAINMENT", 14.0, 15, "BLACK"),
    ("magnetic_coil", "MagneticCoil", "MAGNETIC_COIL", 8.0, 9, "GOLD"),
    ("particle_detector", "ParticleDetector", "PARTICLE_DETECTOR", 9.0, 10, "LIGHT_BLUE"),
]

PARTS = [
    ("fusion_fuel_tank", "FUSION_FUEL_TANK", 7.0, "ORANGE"),
    ("deuterium_tank", "DEUTERIUM_TANK", 7.0, "CYAN"),
    ("tritium_tank", "TRITIUM_TANK", 7.0, "LIGHT_BLUE"),
    ("vacuum_chamber", "VACUUM_CHAMBER", 9.0, "GRAY"),
    ("superconducting_magnet", "SUPERCONDUCTING_MAGNET", 10.0, "BLUE"),
    ("energy_extractor", "ENERGY_EXTRACTOR", 8.0, "GOLD"),
    ("plasma_coolant_loop", "PLASMA_COOLANT_LOOP", 6.0, "LIGHT_BLUE"),
    ("fusion_radiation_shield", "FUSION_RADIATION_SHIELD", 13.0, "GRAY"),
    ("particle_source", "PARTICLE_SOURCE", 8.0, "MAGENTA"),
    ("focusing_lens", "FOCUSING_LENS", 5.0, "CYAN"),
    ("deflector_magnet", "DEFLECTOR_MAGNET", 8.0, "BLUE"),
    ("beam_pipe", "BEAM_PIPE", 6.0, "GRAY"),
    ("detector_array", "DETECTOR_ARRAY", 7.0, "LIGHT_BLUE"),
    ("forcefield_generator", "FORCEFIELD_GENERATOR", 11.0, "PURPLE"),
    ("resonant_cavity", "RESONANT_CAVITY", 8.0, "ORANGE"),
    ("rf_cavity", "RF_CAVITY", 8.0, "GOLD"),
    ("cryo_pump", "CRYO_PUMP", 7.0, "CYAN"),
    ("fusion_heat_exchanger", "FUSION_HEAT_EXCHANGER", 9.0, "ORANGE"),
    ("fusion_turbine", "FUSION_TURBINE", 9.0, "STONE_GRAY"),
    ("voltage_regulator", "VOLTAGE_REGULATOR", 6.0, "GOLD"),
    ("particle_filter", "PARTICLE_FILTER", 6.0, "PURPLE"),
    ("decay_pool", "DECAY_POOL", 8.0, "LIME"),
    ("annihilation_chamber", "ANNIHILATION_CHAMBER", 14.0, "BLACK"),
]

def w(path, content):
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(content)
    print("  wrote", os.path.basename(path))

# ---------- Alpha2dBlocks ----------
b = ["""package com.owner.techdemo.alpha2d;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2d.entity.*;
import com.owner.techdemo.block.MachineBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/** Alpha2 build152a 聚变能源与粒子物理 - 10 功能块 + 23 部件。纯科技。 */
public final class Alpha2dBlocks {
"""]
for ident, cls, be, hard, lum, color in MACHINES:
    b.append(f"    public static final Block {be} = new {cls}Block();\n")
b.append("\n    // 聚变与粒子部件\n")
for ident, const, hard, color in PARTS:
    b.append(f"    public static final Block {const} = simple({hard}F, MapColor.{color});\n")
b.append("""
    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h * 2).mapColor(c));
    }

    public static void register() {
""")
for ident, cls, be, hard, lum, color in MACHINES:
    b.append(f'        reg("{ident}", {be});\n')
b.append("\n")
for ident, const, hard, color in PARTS:
    b.append(f'        reg("{ident}", {const});\n')
b.append("""    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }
""")
for ident, cls, be, hard, lum, color in MACHINES:
    b.append(f"""
    public static final class {cls}Block extends MachineBlock<{cls}BlockEntity> {{
        public {cls}Block() {{ super(FabricBlockSettings.create().hardness({hard}F).luminance({lum}).mapColor(MapColor.{color})); }}
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {{ return new {cls}BlockEntity(pos, state); }}
        @Override protected BlockEntityType<{cls}BlockEntity> getBlockEntityType() {{ return Alpha2dBlockEntities.{be}; }}
        @Nullable @Override protected BlockEntityTicker<{cls}BlockEntity> getServerTicker() {{ return {cls}BlockEntity::tick; }}
    }}
""")
b.append("    private Alpha2dBlocks() {}\n}\n")
w(f"{java_base}/Alpha2dBlocks.java", "".join(b))

# ---------- Alpha2dBlockEntities ----------
e = ["""package com.owner.techdemo.alpha2d;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2d.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Alpha2 build152a 聚变与粒子方块实体注册 */
public final class Alpha2dBlockEntities {
"""]
for ident, cls, be, hard, lum, color in MACHINES:
    e.append(f"    public static final BlockEntityType<{cls}BlockEntity> {be} =\n"
             f"            BlockEntityType.Builder.create({cls}BlockEntity::new, Alpha2dBlocks.{be}).build(null);\n")
e.append("\n    public static void register() {\n")
for ident, cls, be, hard, lum, color in MACHINES:
    e.append(f'        reg("{ident}", {be});\n')
e.append("""    }
    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }
    private Alpha2dBlockEntities() {}
}
""")
w(f"{java_base}/Alpha2dBlockEntities.java", "".join(e))

# ---------- Alpha2dEvents ----------
ev = """package com.owner.techdemo.alpha2d;

import com.owner.techdemo.alpha2d.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Alpha2 build152a /fusion 命令与设备交互 */
public final class Alpha2dEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            d.register(literal("fusion")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Alpha2 build152a: 聚变能源与粒子物理 ==="), false);
                    p.sendMessage(Text.literal("§7/fusion status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/fusion current <n> §f- 磁线圈电流"), false);
                    p.sendMessage(Text.literal("§7/fusion efficiency <n> §f- 聚变发电机效率"), false);
                    p.sendMessage(Text.literal("§7/fusion luminosity <n> §f- 对撞机亮度"), false);
                    p.sendMessage(Text.literal("§7/fusion intensity <n> §f- 中子束强度"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在聚变/粒子设备上方执行 /fusion status";
                    if (be instanceof TokamakReactorBlockEntity x) m = "§b[托卡马克] §f" + (x.isStable() ? "§a稳定" : "§c不稳") + " | 温度 " + x.getTemperature() + " | 等离子体 " + x.getPlasma() + " | 约束 " + x.getConfinement() + "%";
                    else if (be instanceof ParticleAcceleratorBlockEntity x) m = "§b[粒子加速器] §f" + (x.isActive() ? "§a运行" : "§c停机") + " | 能量 " + x.getEnergy() + " | 速度 " + x.getVelocity() + " | 粒子 " + x.getParticles();
                    else if (be instanceof ParticleColliderBlockEntity x) m = "§b[粒子对撞机] §f" + (x.isRunning() ? "§a运行" : "§c停机") + " | 亮度 " + x.getLuminosity() + " | 碰撞 " + x.getCollisions() + " | 事件 " + x.getEvents();
                    else if (be instanceof FusionGeneratorBlockEntity x) m = "§b[聚变发电机] §f" + (x.isOnline() ? "§a在线" : "§c离线") + " | 输出 " + x.getOutput() + " | 效率 " + x.getEfficiency() + "% | 燃料 " + x.getFuel();
                    else if (be instanceof PlasmaContainmentBlockEntity x) m = "§b[等离子体约束] §f" + (x.isContained() ? "§a约束" : "§c失控") + " | 温度 " + x.getTemperature() + " | 密度 " + x.getDensity() + " | 稳定 " + x.getStability() + "%";
                    else if (be instanceof SynchrotronBlockEntity x) m = "§b[同步辐射源] §f" + (x.isActive() ? "§a运行" : "§c停机") + " | 能量 " + x.getEnergy() + " | 束流 " + x.getBeam() + " | 辐射 " + x.getRadiation();
                    else if (be instanceof NeutronBeamBlockEntity x) m = "§b[中子束] §f" + (x.isFiring() ? "§a发射" : "§c待机") + " | 强度 " + x.getIntensity() + " | 通量 " + x.getFlux() + " | 靶 " + x.getTarget();
                    else if (be instanceof AntimatterContainmentBlockEntity x) m = "§b[反物质约束] §f" + (x.isStable() ? "§a稳定" : "§c危险") + " | 质量 " + x.getMass() + " | 约束 " + x.getConfinement() + "% | 湮灭 " + x.getAnnihilations();
                    else if (be instanceof MagneticCoilBlockEntity x) m = "§b[磁约束线圈] §f" + (x.isSuperconducting() ? "§a超导" : "§c常导") + " | 强度 " + x.getStrength() + " | 电流 " + x.getCurrent() + " | 周期 " + x.getCycles();
                    else if (be instanceof ParticleDetectorBlockEntity x) m = "§b[粒子探测器] §f" + (x.isOnline() ? "§a在线" : "§c离线") + " | 计数 " + x.getCounts() + " | 效率 " + x.getEfficiency() + "% | 信号 " + x.getSignals();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("current").then(argument("n", IntegerArgumentType.integer(0, 1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof MagneticCoilBlockEntity x) { x.setCurrent(IntegerArgumentType.getInteger(c, "n")); p.sendMessage(Text.literal("§a线圈电流 " + x.getCurrent()), false); }
                    return 1;
                })))
                .then(literal("efficiency").then(argument("n", IntegerArgumentType.integer(1, 100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof FusionGeneratorBlockEntity x) { x.setEfficiency(IntegerArgumentType.getInteger(c, "n")); p.sendMessage(Text.literal("§a聚变效率 " + x.getEfficiency() + "%"), false); }
                    return 1;
                })))
                .then(literal("luminosity").then(argument("n", IntegerArgumentType.integer(1, 1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof ParticleColliderBlockEntity x) { x.setLuminosity(IntegerArgumentType.getInteger(c, "n")); p.sendMessage(Text.literal("§a对撞亮度 " + x.getLuminosity()), false); }
                    return 1;
                })))
                .then(literal("intensity").then(argument("n", IntegerArgumentType.integer(1, 1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof NeutronBeamBlockEntity x) { x.setIntensity(IntegerArgumentType.getInteger(c, "n")); p.sendMessage(Text.literal("§a中子束强度 " + x.getIntensity()), false); }
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof TokamakReactorBlockEntity x) {
                player.sendMessage(Text.literal("§b[托卡马克] §f" + (x.isStable() ? "§a稳定" : "§c不稳") + " | 等离子体 " + x.getPlasma() + " | 约束 " + x.getConfinement() + "%"), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof AntimatterContainmentBlockEntity x) {
                player.sendMessage(Text.literal("§b[反物质约束] §f" + (x.isStable() ? "§a稳定" : "§c危险") + " | 质量 " + x.getMass() + " | 湮灭 " + x.getAnnihilations()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Alpha2dEvents() {}
}
"""
w(f"{java_base}/Alpha2dEvents.java", ev)

# ---------- patches ----------
def patch(path, old, new, count=1):
    p = f"{root}/{path}"
    s = open(p, encoding="utf-8").read()
    if old not in s:
        print("  skip patch (already applied?):", path, repr(old[:60]))
        return
    s = s.replace(old, new, count)
    open(p, "w", encoding="utf-8", newline="\n").write(s)
    print("  patched", path)

patch("fabric-1.20.1/src/main/java/com/owner/techdemo/TechDemo.java",
      """        com.owner.techdemo.alpha2c.Alpha2cEvents.register();
""",
      """        com.owner.techdemo.alpha2c.Alpha2cEvents.register();

        // Alpha2 build152a: 聚变能源与粒子物理
        com.owner.techdemo.alpha2d.Alpha2dBlocks.register();
        com.owner.techdemo.alpha2d.Alpha2dBlockEntities.register();
        com.owner.techdemo.alpha2d.Alpha2dEvents.register();
""")
patch("fabric-1.20.1/src/main/java/com/owner/techdemo/TechDemo.java",
      "v1.2.0-alpha2 build103a / Future-Platform",
      "v1.2.0-alpha2 build152a / Future-Platform")
patch("fabric-1.20.1/gradle.properties",
      "mod_version=1.2.0-alpha2-build103a",
      "mod_version=1.2.0-alpha2-build152a")
patch("README.md", "当前版本：`1.2.0-alpha2-build103a`", "当前版本：`1.2.0-alpha2-build152a`")
patch("wiki/Home.md", "**1.2.0-alpha2-build103a**", "**1.2.0-alpha2-build152a**")

# lang: zh_cn + en_us were left unfilled by the interrupted run
CN = {
 "tokamak_reactor":"托卡马克反应堆","particle_accelerator":"粒子加速器","particle_collider":"粒子对撞机",
 "fusion_generator":"聚变发电机","plasma_containment":"等离子体约束器","synchrotron":"同步辐射源",
 "neutron_beam":"中子束发生器","antimatter_containment":"反物质约束器","magnetic_coil":"磁约束线圈",
 "particle_detector":"粒子探测器","fusion_fuel_tank":"聚变燃料仓","deuterium_tank":"氘储罐",
 "tritium_tank":"氚储罐","vacuum_chamber":"真空室","superconducting_magnet":"超导磁体",
 "energy_extractor":"能量提取器","plasma_coolant_loop":"等离子冷却回路","fusion_radiation_shield":"聚变辐射屏蔽",
 "particle_source":"粒子源","focusing_lens":"聚焦透镜","deflector_magnet":"偏转磁铁","beam_pipe":"束流管道",
 "detector_array":"探测器阵列","forcefield_generator":"力场发生器","resonant_cavity":"谐振腔",
 "rf_cavity":"射频腔","cryo_pump":"低温泵","fusion_heat_exchanger":"聚变热交换器","fusion_turbine":"聚变涡轮机",
 "voltage_regulator":"稳压器","particle_filter":"粒子过滤器","decay_pool":"衰变池","annihilation_chamber":"湮灭室",
}
for lang, translate in (("zh_cn", lambda k: CN[k]), ("en_us", lambda k: k.replace("_", " ").title())):
    p = f"{res}/{lang}.json"
    d = json.load(open(p, encoding="utf-8"))
    for k, cn in CN.items():
        d.setdefault(f"block.starcoretech.{k}", translate(k))
        d.setdefault(f"item.starcoretech.{k}", translate(k))
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write("\n")
    print("  filled lang", lang, len(d), "keys")

print("alpha2d registration bootstrap done.")
