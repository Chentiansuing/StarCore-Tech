#!/usr/bin/env python3
"""Hotfix 2: break static-init circular dependency between *Blocks and *BlockEntities.

Root cause: Alpha1Blocks.<clinit> line 29 passes Alpha1BlockEntities.FACTORY_POWER
into a Machine constructor, which triggers Alpha1BlockEntities.<clinit>, which at
line 32 reads Alpha1Blocks.NPC_WORKER -- still null because Alpha1Blocks is only
half-initialized. BlockEntityType.Builder -> ImmutableSet.copyOf(null) -> NPE.

Fix: Block classes store only a String key; resolve BlockEntityType lazily via
the BE class's lookup map (populated in register(), after both classes init).
"""
import sys
root = sys.argv[1] if len(sys.argv) > 1 else "."

# ---------- Alpha1 ----------
p = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha1/Alpha1Blocks.java"
s = open(p, encoding="utf-8").read()

# 1) 所有 Machine 构造调用: 移除 BlockEntityType 参数，只留 kind
repl = {
    'new Machine("factory_power", Alpha1BlockEntities.FACTORY_POWER, MapColor.CYAN, 12)': 'new Machine("factory_power", MapColor.CYAN, 12)',
    'new Machine("steam_engine", Alpha1BlockEntities.STEAM_ENGINE, MapColor.ORANGE, 8)': 'new Machine("steam_engine", MapColor.ORANGE, 8)',
    'new Machine("water_wheel", Alpha1BlockEntities.WATER_WHEEL, MapColor.BLUE, 5)': 'new Machine("water_wheel", MapColor.BLUE, 5)',
    'new Machine("windmill_fan", Alpha1BlockEntities.WINDMILL, MapColor.WHITE, 5)': 'new Machine("windmill_fan", MapColor.WHITE, 5)',
    'new Machine("cart", Alpha1BlockEntities.CART, MapColor.BROWN, 0)': 'new Machine("cart", MapColor.BROWN, 0)',
    'new Machine("excavator", Alpha1BlockEntities.EXCAVATOR, MapColor.STONE_GRAY, 6)': 'new Machine("excavator", MapColor.STONE_GRAY, 6)',
    'new Machine("oil_drum", Alpha1BlockEntities.OIL_DRUM, MapColor.BLACK, 0)': 'new Machine("oil_drum", MapColor.BLACK, 0)',
}
for k, v in repl.items():
    if k in s: s = s.replace(k, v)
    elif v not in s: raise AssertionError("missing: " + k)

# 2) Machine 类：type 改为延迟查表
old_machine = '''        private final BlockEntityType<MachineBlockEntity> type;
        private final String kind;
        public Machine(String kind, BlockEntityType<MachineBlockEntity> type, MapColor color, int light) {
            super(FabricBlockSettings.create().hardness(4F).luminance(light).mapColor(color));
            this.type = type;
            this.kind = kind;
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MachineBlockEntity(p, s, kind, type); }
        @Override protected BlockEntityType<MachineBlockEntity> getBlockEntityType() { return type; }'''
new_machine = '''        private final String kind;
        public Machine(String kind, MapColor color, int light) {
            super(FabricBlockSettings.create().hardness(4F).luminance(light).mapColor(color));
            this.kind = kind;
        }
        // 延迟查表：避免 Blocks <clinit> -> BE <clinit> -> Blocks <clinit> 循环
        private BlockEntityType<MachineBlockEntity> type() { return Alpha1BlockEntities.machineType(kind); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MachineBlockEntity(p, s, kind, type()); }
        @Override protected BlockEntityType<MachineBlockEntity> getBlockEntityType() { return type(); }'''
if old_machine in s: s = s.replace(old_machine, new_machine)
elif new_machine not in s: raise AssertionError("Machine class block not found")
open(p, "w", encoding="utf-8").write(s)
print("Alpha1Blocks: Machine lazy lookup applied")

# 3) Alpha1BlockEntities: machineType() 必须在 register 之前也能安全返回（map 可能为空，createBlockEntity 只在游戏运行时调用，此时 register 已完成）
#    确认 map key 与构造 kind 一致（已一致：factory_power/steam_engine/water_wheel/windmill_fan/excavator/oil_drum/cart）

# ---------- Alpha2 (clean rewrite) ----------
p2 = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha2/Alpha2Blocks.java"
s2 = open(p2, encoding="utf-8").read()
# 先把 11 个 NodeBlock 构造调用里的 BE 字段引用去掉（整串精确替换）
import re
def repl_node(m):
    return f'new NodeBlock("{m.group(1)}", {m.group(3)}, {m.group(4)})'
s2_new, n = re.subn(r'new NodeBlock\("([^"]+)", (Alpha2BlockEntities\.[A-Z_]+), (NetworkType\.[A-Z_]+), (true|false)\)', repl_node, s2)
print("Alpha2 node calls replaced:", n)
assert n == 10, f"expected 10 node calls, got {n}"
s2 = s2_new
old_node = '''        private final BlockEntityType<NetworkNodeBlockEntity> type;
        public NodeBlock(String key, BlockEntityType<NetworkNodeBlockEntity> type, NetworkType netType, boolean source) {'''
new_node = '''        private final String key;
        public NodeBlock(String key, NetworkType netType, boolean source) {'''
if old_node in s2: s2 = s2.replace(old_node, new_node)
elif new_node not in s2: raise AssertionError("NodeBlock ctor not found")
s2 = s2.replace('            this.type = type;\n        }',
                '            this.key = key;\n        }\n        // 延迟查表，断开 Blocks -> BE 静态循环\n        private BlockEntityType<NetworkNodeBlockEntity> type() { return Alpha2BlockEntities.nodeType(key); }', 1)
old_be = '''        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetworkNodeBlockEntity(p,s,
                type == Alpha2BlockEntities.ENERGY_WIRE || type == Alpha2BlockEntities.ENERGY_DISTRIBUTOR || type == Alpha2BlockEntities.CHARGER_STATION ? NetworkType.ENERGY
                : type == Alpha2BlockEntities.FLUID_PIPE || type == Alpha2BlockEntities.FLUID_PUMP || type == Alpha2BlockEntities.FLUID_VALVE ? NetworkType.FLUID
                : type == Alpha2BlockEntities.MACHINE_CORE ? NetworkType.MECHANICAL : NetworkType.DATA,
                type == Alpha2BlockEntities.NETWORK_CORE || type == Alpha2BlockEntities.ENERGY_DISTRIBUTOR || type == Alpha2BlockEntities.FLUID_PUMP || type == Alpha2BlockEntities.MACHINE_CORE,
                type); }
        @Override protected BlockEntityType<NetworkNodeBlockEntity> getBlockEntityType() { return type; }'''
new_be = '''        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) {
            BlockEntityType<NetworkNodeBlockEntity> t = type();
            return new NetworkNodeBlockEntity(p, s,
                key.contains("energy") ? NetworkType.ENERGY
                : key.contains("fluid") ? NetworkType.FLUID
                : key.contains("machine") ? NetworkType.MECHANICAL : NetworkType.DATA,
                key.equals("network_core") || key.equals("energy_distributor") || key.equals("fluid_pump") || key.equals("machine_core"),
                t); }
        @Override protected BlockEntityType<NetworkNodeBlockEntity> getBlockEntityType() { return type(); }'''
if old_be in s2: s2 = s2.replace(old_be, new_be)
elif new_be not in s2: raise AssertionError("NodeBlock createBlockEntity not found")
open(p2, "w", encoding="utf-8").write(s2)
print("Alpha2Blocks: NodeBlock lazy lookup applied")
