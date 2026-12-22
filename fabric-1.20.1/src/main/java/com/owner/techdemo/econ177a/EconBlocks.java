package com.owner.techdemo.econ177a;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.econ177a.entity.AuctionBlockEntity;
import com.owner.techdemo.econ177a.entity.BankBlockEntity;
import com.owner.techdemo.econ177a.entity.LenderBlockEntity;
import com.owner.techdemo.econ177a.entity.MarketBlockEntity;
import com.owner.techdemo.econ177a.entity.MintBlockEntity;
import com.owner.techdemo.econ177a.entity.PayrollBlockEntity;
import com.owner.techdemo.econ177a.entity.PriceBoardBlockEntity;
import com.owner.techdemo.econ177a.entity.TaxBlockEntity;
import com.owner.techdemo.econ177a.entity.VaultBlockEntity;
import com.owner.techdemo.econ177a.entity.VendorBlockEntity;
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
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/** 1.3 build 177a — 经济学系统方块（10 种）。 */
public final class EconBlocks {
    public static final Block BANK = new BankBlock();
    public static final Block MARKET = new MarketBlock();
    public static final Block VENDOR = new VendorBlock();
    public static final Block LENDER = new LenderBlock();
    public static final Block TAX = new TaxBlock();
    public static final Block VAULT = new VaultBlock();
    public static final Block PRICE_BOARD = new PriceBoardBlock();
    public static final Block PAYROLL = new PayrollBlock();
    public static final Block AUCTION = new AuctionBlock();
    public static final Block MINT = new MintBlock();

    public static void register() {
        reg("e177a_bank", BANK);
        reg("e177a_market", MARKET);
        reg("e177a_vendor", VENDOR);
        reg("e177a_lender", LENDER);
        reg("e177a_tax", TAX);
        reg("e177a_vault", VAULT);
        reg("e177a_price_board", PRICE_BOARD);
        reg("e177a_payroll", PAYROLL);
        reg("e177a_auction", AUCTION);
        reg("e177a_mint", MINT);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    public static boolean isEcon(Block b) {
        return b == BANK || b == MARKET || b == VENDOR || b == LENDER || b == TAX
                || b == VAULT || b == PRICE_BOARD || b == PAYROLL || b == AUCTION || b == MINT;
    }

    public static final class BankBlock extends MachineBlock<BankBlockEntity> {
        public BankBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new BankBlockEntity(p, s); }
        @Override protected BlockEntityType<BankBlockEntity> getBlockEntityType() { return EconBlockEntities.BANK; }
        @Nullable @Override protected BlockEntityTicker<BankBlockEntity> getServerTicker() { return null; }
    }

    public static final class MarketBlock extends MachineBlock<MarketBlockEntity> {
        public MarketBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MarketBlockEntity(p, s); }
        @Override protected BlockEntityType<MarketBlockEntity> getBlockEntityType() { return EconBlockEntities.MARKET; }
        @Nullable @Override protected BlockEntityTicker<MarketBlockEntity> getServerTicker() { return null; }
    }

    public static final class VendorBlock extends MachineBlock<VendorBlockEntity> {
        public VendorBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new VendorBlockEntity(p, s); }
        @Override protected BlockEntityType<VendorBlockEntity> getBlockEntityType() { return EconBlockEntities.VENDOR; }
        @Nullable @Override protected BlockEntityTicker<VendorBlockEntity> getServerTicker() { return null; }
    }

    public static final class LenderBlock extends MachineBlock<LenderBlockEntity> {
        public LenderBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.YELLOW)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new LenderBlockEntity(p, s); }
        @Override protected BlockEntityType<LenderBlockEntity> getBlockEntityType() { return EconBlockEntities.LENDER; }
        @Nullable @Override protected BlockEntityTicker<LenderBlockEntity> getServerTicker() { return null; }
    }

    public static final class TaxBlock extends MachineBlock<TaxBlockEntity> {
        public TaxBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TaxBlockEntity(p, s); }
        @Override protected BlockEntityType<TaxBlockEntity> getBlockEntityType() { return EconBlockEntities.TAX; }
        @Nullable @Override protected BlockEntityTicker<TaxBlockEntity> getServerTicker() { return null; }
    }

    public static final class VaultBlock extends MachineBlock<VaultBlockEntity> {
        public VaultBlock() { super(FabricBlockSettings.create().hardness(6.0F).resistance(12.0F).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new VaultBlockEntity(p, s); }
        @Override protected BlockEntityType<VaultBlockEntity> getBlockEntityType() { return EconBlockEntities.VAULT; }
        @Nullable @Override protected BlockEntityTicker<VaultBlockEntity> getServerTicker() { return null; }
    }

    /** 行情板：RISING 状态随价格涨跌翻转 */
    public static final class PriceBoardBlock extends MachineBlock<PriceBoardBlockEntity> {
        public static final BooleanProperty RISING = BooleanProperty.of("rising");
        public PriceBoardBlock() { super(FabricBlockSettings.create().hardness(2.0F).resistance(4.0F).mapColor(MapColor.LIME)); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(RISING); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return this.getDefaultState().with(RISING, false); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PriceBoardBlockEntity(p, s); }
        @Override protected BlockEntityType<PriceBoardBlockEntity> getBlockEntityType() { return EconBlockEntities.PRICE_BOARD; }
        @Nullable @Override protected BlockEntityTicker<PriceBoardBlockEntity> getServerTicker() { return PriceBoardBlockEntity::tick; }
    }

    public static final class PayrollBlock extends MachineBlock<PayrollBlockEntity> {
        public PayrollBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.WHITE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PayrollBlockEntity(p, s); }
        @Override protected BlockEntityType<PayrollBlockEntity> getBlockEntityType() { return EconBlockEntities.PAYROLL; }
        @Nullable @Override protected BlockEntityTicker<PayrollBlockEntity> getServerTicker() { return PayrollBlockEntity::tick; }
    }

    public static final class AuctionBlock extends MachineBlock<AuctionBlockEntity> {
        public AuctionBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AuctionBlockEntity(p, s); }
        @Override protected BlockEntityType<AuctionBlockEntity> getBlockEntityType() { return EconBlockEntities.AUCTION; }
        @Nullable @Override protected BlockEntityTicker<AuctionBlockEntity> getServerTicker() { return null; }
    }

    public static final class MintBlock extends MachineBlock<MintBlockEntity> {
        public MintBlock() { super(FabricBlockSettings.create().hardness(6.0F).resistance(12.0F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MintBlockEntity(p, s); }
        @Override protected BlockEntityType<MintBlockEntity> getBlockEntityType() { return EconBlockEntities.MINT; }
        @Nullable @Override protected BlockEntityTicker<MintBlockEntity> getServerTicker() { return null; }
    }

    private EconBlocks() {}
}
