package com.owner.techdemo.beta3.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Beta 3 MixinExtras 展示 —— 用 @WrapOperation 拦截方块掉落物生成。
 * 挖掘方块时，有 12% 概率额外掉落一枚"公司代币"（Corp Coin）。
 * 这是 MixinExtras 招牌注解 @WrapOperation 的真实例子。
 */
@Mixin(Block.class)
public class CorpDropMixin {

    @WrapOperation(
            method = "dropStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerWorld;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean starcoretech$corpCoinDrop(ServerWorld world, Entity entity, Operation<Boolean> original) {
        boolean spawned = original.call(world, entity);
        if (spawned && entity instanceof ItemEntity itemEntity && world.random.nextInt(100) < 12) {
            ItemStack coin = new ItemStack(
                    net.minecraft.registry.Registries.ITEM.get(
                            new net.minecraft.util.Identifier("starcoretech", "corp_coin")));
            ItemEntity bonus = new ItemEntity(world,
                    itemEntity.getX(), itemEntity.getY() + 0.2, itemEntity.getZ(), coin);
            world.spawnEntity(bonus);
        }
        return spawned;
    }
}
