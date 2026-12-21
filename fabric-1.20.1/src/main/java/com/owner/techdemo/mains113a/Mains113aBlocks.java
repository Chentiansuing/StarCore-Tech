package com.owner.techdemo.mains113a;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.mains113a.entity.AlarmBlockEntity;
import com.owner.techdemo.mains113a.entity.ContactorBlockEntity;
import com.owner.techdemo.mains113a.entity.CrusherBlockEntity;
import com.owner.techdemo.mains113a.entity.ElectricFurnaceBlockEntity;
import com.owner.techdemo.mains113a.entity.FanBlockEntity;
import com.owner.techdemo.mains113a.entity.FridgeBlockEntity;
import com.owner.techdemo.mains113a.entity.FuseBoxBlockEntity;
import com.owner.techdemo.mains113a.entity.PumpBlockEntity;
import com.owner.techdemo.mains113a.entity.VariacBlockEntity;
import com.owner.techdemo.mains113a.entity.WelderBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Nullable;

/**
 * 1.3 build 113a — 市电系统二期方块（12 种）。
 */
public final class Mains113aBlocks {
    public static final Block HV_CABLE = new Block(FabricBlockSettings.create().hardness(1.2F).resistance(3.0F).mapColor(MapColor.RED));
    public static final Block BUSBAR = new Block(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.ORANGE));
    public static final Block CONTACTOR = new ContactorBlock();
    public static final Block FUSE_BOX = new FuseBoxBlock();
    public static final Block VARIAC = new VariacBlock();
    public static final Block ELECTRIC_FURNACE = new ElectricFurnaceBlock();
    public static final Block FAN = new FanBlock();
    public static final Block FRIDGE = new FridgeBlock();
    public static final Block PUMP = new PumpBlock();
    public static final Block WELDER = new WelderBlock();
    public static final Block CRUSHER = new CrusherBlock();
    public static final Block ALARM = new AlarmBlock();

    public static void register() {
        reg("m113a_hv_cable", HV_CABLE);
        reg("m113a_busbar", BUSBAR);
        reg("m113a_contactor", CONTACTOR);
        reg("m113a_fuse_box", FUSE_BOX);
        reg("m113a_variac", VARIAC);
        reg("m113a_electric_furnace", ELECTRIC_FURNACE);
        reg("m113a_fan", FAN);
        reg("m113a_fridge", FRIDGE);
        reg("m113a_pump", PUMP);
        reg("m113a_welder", WELDER);
        reg("m113a_crusher", CRUSHER);
        reg("m113a_alarm", ALARM);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    public static boolean isMains(Block b) {
        return b == HV_CABLE || b == BUSBAR || b == CONTACTOR || b == FUSE_BOX || b == VARIAC
                || b == ELECTRIC_FURNACE || b == FAN || b == FRIDGE || b == PUMP
                || b == WELDER || b == CRUSHER || b == ALARM;
    }

    /** 交流接触器：红石控制通断，断开即回路断路点 */
    public static final class ContactorBlock extends MachineBlock<ContactorBlockEntity> {
        public static final BooleanProperty CLOSED = BooleanProperty.of("closed");
        public ContactorBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.GRAY)); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(CLOSED); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return this.getDefaultState().with(CLOSED, false); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ContactorBlockEntity(p, s); }
        @Override protected BlockEntityType<ContactorBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.CONTACTOR; }
        @Nullable @Override protected BlockEntityTicker<ContactorBlockEntity> getServerTicker() { return ContactorBlockEntity::tick; }
    }

    /** 熔断器盒：25A 保护，熔断后手持保险丝右键更换 */
    public static final class FuseBoxBlock extends MachineBlock<FuseBoxBlockEntity> {
        public static final BooleanProperty BLOWN = BooleanProperty.of("blown");
        public FuseBoxBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.LIGHT_GRAY)); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(BLOWN); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return this.getDefaultState().with(BLOWN, false); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FuseBoxBlockEntity(p, s); }
        @Override protected BlockEntityType<FuseBoxBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.FUSE_BOX; }
        @Nullable @Override protected BlockEntityTicker<FuseBoxBlockEntity> getServerTicker() { return null; }
    }

    /** 自耦调压器：右键 6 档调压 100%..50% */
    public static final class VariacBlock extends MachineBlock<VariacBlockEntity> {
        public VariacBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new VariacBlockEntity(p, s); }
        @Override protected BlockEntityType<VariacBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.VARIAC; }
        @Nullable @Override protected BlockEntityTicker<VariacBlockEntity> getServerTicker() { return null; }
    }

    /** 电炉：10A，≥180V 自动熔炼相邻容器物品 */
    public static final class ElectricFurnaceBlock extends MachineBlock<ElectricFurnaceBlockEntity> {
        public ElectricFurnaceBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ElectricFurnaceBlockEntity(p, s); }
        @Override protected BlockEntityType<ElectricFurnaceBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.ELECTRIC_FURNACE; }
        @Nullable @Override protected BlockEntityTicker<ElectricFurnaceBlockEntity> getServerTicker() { return ElectricFurnaceBlockEntity::tick; }
    }

    /** 电风扇：2A，≥100V 朝朝向吹动实体 */
    public static final class FanBlock extends MachineBlock<FanBlockEntity> {
        public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
        public FanBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.LIGHT_BLUE)); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(FACING); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite()); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FanBlockEntity(p, s); }
        @Override protected BlockEntityType<FanBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.FAN; }
        @Nullable @Override protected BlockEntityTicker<FanBlockEntity> getServerTicker() { return FanBlockEntity::tick; }
    }

    /** 电冰箱：6A，≥180V 冻结周围水源 */
    public static final class FridgeBlock extends MachineBlock<FridgeBlockEntity> {
        public static final BooleanProperty COOLING = BooleanProperty.of("cooling");
        public FridgeBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.WHITE)); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(COOLING); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return this.getDefaultState().with(COOLING, false); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FridgeBlockEntity(p, s); }
        @Override protected BlockEntityType<FridgeBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.FRIDGE; }
        @Nullable @Override protected BlockEntityTicker<FridgeBlockEntity> getServerTicker() { return FridgeBlockEntity::tick; }
    }

    /** 电水泵：3A，≥150V 灌溉农田 */
    public static final class PumpBlock extends MachineBlock<PumpBlockEntity> {
        public PumpBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PumpBlockEntity(p, s); }
        @Override protected BlockEntityType<PumpBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.PUMP; }
        @Nullable @Override protected BlockEntityTicker<PumpBlockEntity> getServerTicker() { return PumpBlockEntity::tick; }
    }

    /** 电焊机：9A，≥200V 修复附近玩家手持工具耐久 */
    public static final class WelderBlock extends MachineBlock<WelderBlockEntity> {
        public WelderBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new WelderBlockEntity(p, s); }
        @Override protected BlockEntityType<WelderBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.WELDER; }
        @Nullable @Override protected BlockEntityTicker<WelderBlockEntity> getServerTicker() { return WelderBlockEntity::tick; }
    }

    /** 粉碎机：7A，≥180V 把相邻容器里的石料粉碎成下级产物 */
    public static final class CrusherBlock extends MachineBlock<CrusherBlockEntity> {
        public CrusherBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.BROWN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CrusherBlockEntity(p, s); }
        @Override protected BlockEntityType<CrusherBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.CRUSHER; }
        @Nullable @Override protected BlockEntityTicker<CrusherBlockEntity> getServerTicker() { return CrusherBlockEntity::tick; }
    }

    /** 声光报警器：0.8A，≥180V 通电时输出红石 15 并鸣响 */
    public static final class AlarmBlock extends MachineBlock<AlarmBlockEntity> {
        public static final BooleanProperty SOUNDING = BooleanProperty.of("sounding");
        public AlarmBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.RED)); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(SOUNDING); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return this.getDefaultState().with(SOUNDING, false); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) { return signal(world, pos); }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) { return signal(world, pos); }
        private static int signal(BlockView world, BlockPos pos) {
            return world.getBlockEntity(pos) instanceof AlarmBlockEntity a && a.isActive() ? 15 : 0;
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AlarmBlockEntity(p, s); }
        @Override protected BlockEntityType<AlarmBlockEntity> getBlockEntityType() { return Mains113aBlockEntities.ALARM; }
        @Nullable @Override protected BlockEntityTicker<AlarmBlockEntity> getServerTicker() { return AlarmBlockEntity::tick; }
    }

    private Mains113aBlocks() {}
}
