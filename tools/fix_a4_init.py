#!/usr/bin/env python3
"""Hotfix 3: fix Alpha4 Processor constructor static-init circular dependency."""
import sys
root = sys.argv[1] if len(sys.argv) > 1 else "."

for v in ("fabric-1.20.1",):
    # 1) Alpha4Blocks.Processor: 延迟查表
    p = f"{root}/{v}/src/main/java/com/owner/techdemo/alpha4/Alpha4Blocks.java"
    s = open(p, encoding="utf-8").read()
    old = '''        private final BlockEntityType<ProcessorBlockEntity> type;
        private final String kindStr;
        public Processor(String kind) {
            super(FabricBlockSettings.create().hardness(5F).luminance(6).mapColor(
                    kind.equals("crushing") ? MapColor.STONE_GRAY : kind.equals("refining") ? MapColor.RED : MapColor.CYAN));
            this.kindStr = kind;
            this.type = switch (kind) {
                case "crushing" -> Alpha4BlockEntities.CRUSHER_MK2;
                case "refining" -> Alpha4BlockEntities.REFINERY;
                default -> Alpha4BlockEntities.ASSEMBLER_MK2;
            };
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) {
            return new ProcessorBlockEntity(p, s, kindStr, type);
        }
        @Override protected BlockEntityType<ProcessorBlockEntity> getBlockEntityType() { return type; }'''
    new = '''        private final String kindStr;
        public Processor(String kind) {
            super(FabricBlockSettings.create().hardness(5F).luminance(6).mapColor(
                    kind.equals("crushing") ? MapColor.STONE_GRAY : kind.equals("refining") ? MapColor.RED : MapColor.CYAN));
            this.kindStr = kind;
        }
        // 延迟查表：构造期不读 BE 静态字段，避免 Blocks <clinit> -> BE <clinit> 循环
        private BlockEntityType<ProcessorBlockEntity> type() { return Alpha4BlockEntities.processorType(kindStr); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) {
            return new ProcessorBlockEntity(p, s, kindStr, type());
        }
        @Override protected BlockEntityType<ProcessorBlockEntity> getBlockEntityType() { return type(); }'''
    if old in s:
        s = s.replace(old, new)
    elif new not in s:
        raise AssertionError("Processor block not found in " + p)
    open(p, "w", encoding="utf-8").write(s)

    # 2) Alpha4BlockEntities.processorType -> public
    p2 = f"{root}/{v}/src/main/java/com/owner/techdemo/alpha4/Alpha4BlockEntities.java"
    s2 = open(p2, encoding="utf-8").read()
    old2 = "private static BlockEntityType<ProcessorBlockEntity> processorType(String k)"
    if old2 in s2:
        s2 = s2.replace(old2, "public static BlockEntityType<ProcessorBlockEntity> processorType(String k)")
    open(p2, "w", encoding="utf-8").write(s2)
    print(v, "Alpha4 Processor lazy lookup applied")
