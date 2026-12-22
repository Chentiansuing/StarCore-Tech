package com.owner.techdemo.econ177a;

import com.owner.techdemo.TechDemo;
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
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;

/** 1.3 build 177a — 经济学方块实体类型与实现。 */
public final class EconBlockEntities {
    public static final BlockEntityType<BankBlockEntity> BANK = BlockEntityType.Builder
            .create(BankBlockEntity::new, EconBlocks.BANK).build(null);
    public static final BlockEntityType<MarketBlockEntity> MARKET = BlockEntityType.Builder
            .create(MarketBlockEntity::new, EconBlocks.MARKET).build(null);
    public static final BlockEntityType<VendorBlockEntity> VENDOR = BlockEntityType.Builder
            .create(VendorBlockEntity::new, EconBlocks.VENDOR).build(null);
    public static final BlockEntityType<LenderBlockEntity> LENDER = BlockEntityType.Builder
            .create(LenderBlockEntity::new, EconBlocks.LENDER).build(null);
    public static final BlockEntityType<TaxBlockEntity> TAX = BlockEntityType.Builder
            .create(TaxBlockEntity::new, EconBlocks.TAX).build(null);
    public static final BlockEntityType<VaultBlockEntity> VAULT = BlockEntityType.Builder
            .create(VaultBlockEntity::new, EconBlocks.VAULT).build(null);
    public static final BlockEntityType<PriceBoardBlockEntity> PRICE_BOARD = BlockEntityType.Builder
            .create(PriceBoardBlockEntity::new, EconBlocks.PRICE_BOARD).build(null);
    public static final BlockEntityType<PayrollBlockEntity> PAYROLL = BlockEntityType.Builder
            .create(PayrollBlockEntity::new, EconBlocks.PAYROLL).build(null);
    public static final BlockEntityType<AuctionBlockEntity> AUCTION = BlockEntityType.Builder
            .create(AuctionBlockEntity::new, EconBlocks.AUCTION).build(null);
    public static final BlockEntityType<MintBlockEntity> MINT = BlockEntityType.Builder
            .create(MintBlockEntity::new, EconBlocks.MINT).build(null);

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

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private EconBlockEntities() {}
}
