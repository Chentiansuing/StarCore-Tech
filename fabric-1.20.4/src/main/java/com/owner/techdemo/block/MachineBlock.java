package com.owner.techdemo.block;

import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * 机器方块基类 - Demo 4 新增。
 * 直接实现 BlockEntityProvider（兼容 1.20.1 / 1.20.4，避免 BlockWithEntity 的 getCodec 差异），
 * 统一处理 ticker 类型校验。
 *
 * @param <E> 方块实体类型
 */
public abstract class MachineBlock<E extends BlockEntity> extends Block implements BlockEntityProvider {

    protected MachineBlock(FabricBlockSettings settings) {
        super(settings);
    }

    /** 子类返回自身期望的 BlockEntityType，用于 ticker 类型校验 */
    protected abstract BlockEntityType<E> getBlockEntityType();

    /** 子类的静态 tick 方法引用；无 ticker 的机器返回 null */
    @Nullable
    protected abstract BlockEntityTicker<E> getServerTicker();

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient || type != getBlockEntityType()) {
            return null;
        }
        BlockEntityTicker<E> serverTicker = getServerTicker();
        if (serverTicker == null) {
            return null;
        }
        // 类型已校验相等，安全转换
        @SuppressWarnings("unchecked")
        BlockEntityTicker<T> cast = (BlockEntityTicker<T>) (BlockEntityTicker<?>) serverTicker;
        return cast;
    }
}
