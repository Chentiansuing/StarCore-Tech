package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/** 铸币机：熔掉金锭，按 1 金锭 = 32 信用点注入国库、16 点返还玩家。 */
public class MintBlockEntity extends BlockEntity {
    public MintBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.MINT, pos, state);
    }
}
