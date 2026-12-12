package com.owner.techdemo.alpha1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1.entity.*;
import com.owner.techdemo.block.MachineBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.inventory.Inventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Alpha 1 全部方块 - 电力/传动/工具/载具 */
public final class Alpha1Blocks {

    // 电池与供能
    public static final Block BATTERY_TIER1 = new Tier1Battery();
    public static final Block BATTERY_TIER2 = new Tier2Battery();
    public static final Block CHARGER = new ChargerBlock();
    public static final Block FACTORY_POWER = new Machine("factory_power", Alpha1BlockEntities.FACTORY_POWER, MapColor.CYAN, 12);
    public static final Block STEAM_ENGINE = new Machine("steam_engine", Alpha1BlockEntities.STEAM_ENGINE, MapColor.ORANGE, 8);

    // 传动
    public static final Block STEEL_CABLE = simple(3.0F, MapColor.IRON_GRAY);
    public static final Block CONNECTOR = simple(2.0F, MapColor.GOLD);
    public static final Block LARGE_GEAR = new GearBlock();
    public static final Block POWER_AXLE = new GearBlock();
    public static final Block CRUSHER_WHEEL = new GearBlock();
    public static final Block WATER_WHEEL = new Machine("water_wheel", Alpha1BlockEntities.WATER_WHEEL, MapColor.BLUE, 5);
    public static final Block WINDMILL_FAN = new Machine("windmill_fan", Alpha1BlockEntities.WINDMILL, MapColor.WHITE, 5);

    // 工具/载具/特殊
    public static final Block PONDER = new PonderBlock();
    public static final Block CART = new Machine("cart", Alpha1BlockEntities.CART, MapColor.BROWN, 0);
    public static final Block SNOWPLOW = new SnowplowBlock();
    public static final Block EXCAVATOR = new Machine("excavator", Alpha1BlockEntities.EXCAVATOR, MapColor.STONE_GRAY, 6);
    public static final Block VACUUM_HOPPER = new VacuumHopperBlock();
    public static final Block FAST_REDSTONE = new FastRedstoneBlock();
    public static final Block OIL_DRUM = new Machine("oil_drum", Alpha1BlockEntities.OIL_DRUM, MapColor.BLACK, 0);
    public static final Block NPC_WORKER = new NpcBlock();

    private static Block simple(float hardness, MapColor color) {
        return new Block(FabricBlockSettings.create().hardness(hardness).resistance(hardness*2).mapColor(color));
    }

    public static void register() {
        reg("battery_tier1", BATTERY_TIER1); reg("battery_tier2", BATTERY_TIER2);
        reg("charger", CHARGER); reg("factory_power", FACTORY_POWER); reg("steam_engine", STEAM_ENGINE);
        reg("steel_cable", STEEL_CABLE); reg("connector", CONNECTOR);
        reg("large_gear", LARGE_GEAR); reg("power_axle", POWER_AXLE); reg("crusher_wheel", CRUSHER_WHEEL);
        reg("water_wheel", WATER_WHEEL); reg("windmill_fan", WINDMILL_FAN);
        reg("ponder", PONDER); reg("cart", CART); reg("snowplow", SNOWPLOW);
        reg("excavator", EXCAVATOR); reg("vacuum_hopper", VACUUM_HOPPER);
        reg("fast_redstone", FAST_REDSTONE); reg("oil_drum", OIL_DRUM); reg("npc_worker", NPC_WORKER);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    // ===== 机器方块（通用 ticker） =====
    public static final class Tier1Battery extends MachineBlock<TieredBatteryBlockEntity> {
        public Tier1Battery() { super(FabricBlockSettings.create().hardness(4F).luminance(6).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TieredBatteryBlockEntity(p,s,1,Alpha1BlockEntities.BATTERY_T1); }
        @Override protected BlockEntityType<TieredBatteryBlockEntity> getBlockEntityType() { return Alpha1BlockEntities.BATTERY_T1; }
        @Nullable @Override protected BlockEntityTicker<TieredBatteryBlockEntity> getServerTicker() { return TieredBatteryBlockEntity::tick; }
    }
    public static final class Tier2Battery extends MachineBlock<TieredBatteryBlockEntity> {
        public Tier2Battery() { super(FabricBlockSettings.create().hardness(5F).luminance(8).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TieredBatteryBlockEntity(p,s,2,Alpha1BlockEntities.BATTERY_T2); }
        @Override protected BlockEntityType<TieredBatteryBlockEntity> getBlockEntityType() { return Alpha1BlockEntities.BATTERY_T2; }
        @Nullable @Override protected BlockEntityTicker<TieredBatteryBlockEntity> getServerTicker() { return TieredBatteryBlockEntity::tick; }
    }
    public static final class ChargerBlock extends MachineBlock<ChargerBlockEntity> {
        public ChargerBlock() { super(FabricBlockSettings.create().hardness(4F).luminance(10).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ChargerBlockEntity(p,s); }
        @Override protected BlockEntityType<ChargerBlockEntity> getBlockEntityType() { return Alpha1BlockEntities.CHARGER; }
        @Nullable @Override protected BlockEntityTicker<ChargerBlockEntity> getServerTicker() { return ChargerBlockEntity::tick; }
    }
    public static final class Machine extends MachineBlock<MachineBlockEntity> {
        private final BlockEntityType<MachineBlockEntity> type;
        private final String kind;
        public Machine(String kind, BlockEntityType<MachineBlockEntity> type, MapColor color, int light) {
            super(FabricBlockSettings.create().hardness(4F).luminance(light).mapColor(color));
            this.type = type;
            this.kind = kind;
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MachineBlockEntity(p, s, kind, type); }
        @Override protected BlockEntityType<MachineBlockEntity> getBlockEntityType() { return type; }
        @Nullable @Override protected BlockEntityTicker<MachineBlockEntity> getServerTicker() { return MachineBlockEntity::tick; }
    }

    // ===== 功能方块 =====
    /** 齿轮/传动轴/粉碎轮 - 相邻机械连通计数 */
    public static final class GearBlock extends Block {
        public GearBlock() { super(FabricBlockSettings.create().hardness(4F).mapColor(MapColor.IRON_GRAY)); }
    }

    /** 思索 - 右击给经验（在 Alpha1Events 处理） */
    public static final class PonderBlock extends Block {
        public PonderBlock() { super(FabricBlockSettings.create().hardness(2F).luminance(6).mapColor(MapColor.PURPLE)); }
    }

    /** 清雪车 - ticker 清雪 */
    public static final class SnowplowBlock extends Block implements BlockEntityProvider {
        public SnowplowBlock() { super(FabricBlockSettings.create().hardness(3F).mapColor(MapColor.WHITE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SimpleBE(p,s); }
        @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) {
            return w.isClient ? null : (w1,p,s1,be) -> Alpha1Logic.snowplowTick(w1,p);
        }
    }

    /** 吸附漏斗 - 吸取附近掉落物 */
    public static final class VacuumHopperBlock extends Block implements BlockEntityProvider {
        public VacuumHopperBlock() { super(FabricBlockSettings.create().hardness(3F).mapColor(MapColor.IRON_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new VacuumBE(p,s); }
        @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) {
            if (w.isClient || t != Alpha1BlockEntities.VACUUM) return null;
            return (w1,p,s1,be) -> Alpha1Logic.vacuumTick(w1,p,((VacuumBE)be).getInventory());
        }
    }

    /** 高速红石粉 - 恒强信号 */
    public static final class FastRedstoneBlock extends Block {
        public FastRedstoneBlock() { super(FabricBlockSettings.create().hardness(0.5F).mapColor(MapColor.RED)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getStrongRedstonePower(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.util.math.Direction d) { return 15; }
        @Override public int getWeakRedstonePower(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.util.math.Direction d) { return 15; }
    }

    /** NPC 工人 - ticker 产出 */
    public static final class NpcBlock extends MachineBlock<NpcWorkerBlockEntity> {
        public NpcBlock() { super(FabricBlockSettings.create().hardness(2F).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NpcWorkerBlockEntity(p,s); }
        @Override protected BlockEntityType<NpcWorkerBlockEntity> getBlockEntityType() { return Alpha1BlockEntities.NPC_WORKER; }
        @Nullable @Override protected BlockEntityTicker<NpcWorkerBlockEntity> getServerTicker() { return NpcWorkerBlockEntity::tick; }
    }

    // 简单 ticker 载体实体
    public static final class SimpleBE extends BlockEntity {
        public SimpleBE(BlockPos p, BlockState s) { super(Alpha1BlockEntities.SNOWPLOW, p, s); }
    }
    public static final class VacuumBE extends BlockEntity {
        private final net.minecraft.inventory.SimpleInventory inv = new net.minecraft.inventory.SimpleInventory(9);
        public VacuumBE(BlockPos p, BlockState s) { super(Alpha1BlockEntities.VACUUM, p, s); }
        public net.minecraft.inventory.SimpleInventory getInventory() { return inv; }
        @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt); nbt.put("Inv",inv.toNbtList()); }
        @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt); if(nbt.contains("Inv",9)) inv.readNbtList(nbt.getList("Inv",10)); }
    }
}
