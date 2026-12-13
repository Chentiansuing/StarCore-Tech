package com.owner.techdemo.beta3.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Beta 3 MixinExtras 展示 —— @WrapOperation + @Local 双招牌注解。
 * Pre-release 1 经济修复：只有"玩家亲手挖掘"时才掉公司代币（防止刷石机刷币）。
 */
@Mixin(Block.class)
public class CorpDropMixin {

    @WrapOperation(
            method = "dropStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerWorld;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean starcoretech$corpCoinDrop(ServerWorld world, Entity entity, Operation<Boolean> original,
                                               @Local(argsOnly = true) Entity miner) {
        boolean spawned = original.call(world, entity);
        // 只有玩家挖掘、且掉落物是普通可堆叠物品时，6% 概率掉公司代币
        if (spawned && entity instanceof ItemEntity itemEntity
                && miner instanceof net.minecraft.entity.player.PlayerEntity
                && world.random.nextInt(100) < 6) {
            ItemStack drop = itemEntity.getStack();
            if (!drop.isEmpty() && drop.getCount() <= 16) {
                ItemStack coin = new ItemStack(
                        net.minecraft.registry.Registries.ITEM.get(
                                new net.minecraft.util.Identifier("starcoretech", "corp_coin")));
                ItemEntity bonus = new ItemEntity(world,
                        itemEntity.getX(), itemEntity.getY() + 0.2, itemEntity.getZ(), coin);
                world.spawnEntity(bonus);
            }
        }
        return spawned;
    }
}
