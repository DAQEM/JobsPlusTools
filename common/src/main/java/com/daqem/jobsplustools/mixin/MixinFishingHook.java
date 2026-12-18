package com.daqem.jobsplustools.mixin;

import com.daqem.jobsplustools.entity.FireProtectedItemEntity;
import com.daqem.jobsplustools.entity.JobsPlusToolsFishingHook;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHook.class)
public abstract class MixinFishingHook {

    @Unique
    private static final int jobsplustools$CATCH_FIRE_PROTECTION_TICKS = 100;

    @Inject(method = "updateOwnerInfo", at = @At("HEAD"), cancellable = true)
    private void jobsplustools$updateOwnerInfo(FishingHook hook, CallbackInfo ci) {
        FishingHook self = (FishingHook) (Object) this;
        if (self instanceof JobsPlusToolsFishingHook jobsPlusToolsFishingHook) {
            jobsPlusToolsFishingHook.jobsplustools$updateOwnerInfo(hook);
            ci.cancel();
        }
    }

    @Inject(method = "shouldStopFishing", at = @At("HEAD"), cancellable = true)
    private void jobsplustools$shouldStopFishing(Player owner, CallbackInfoReturnable<Boolean> cir) {
        FishingHook self = (FishingHook) (Object) this;
        if (self instanceof JobsPlusToolsFishingHook jobsPlusToolsFishingHook) {
            cir.setReturnValue(jobsPlusToolsFishingHook.jobsplustools$shouldStopFishing(owner));
        }
    }

    @Unique
    private boolean jobsplustools$canFishInLava() {
        return (Object) this instanceof JobsPlusToolsFishingHook hook && hook.canFishInLava();
    }

    /**
     * Lets lava-proof hooks float, catch fish, and find open water in lava like vanilla hooks do in water.
     */
    @WrapOperation(
            method = {"tick", "getOpenWaterTypeForBlock"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"
            )
    )
    private boolean jobsplustools$treatLavaAsWater(FluidState fluidState, TagKey<Fluid> fluid, Operation<Boolean> original) {
        return original.call(fluidState, fluid) || this.jobsplustools$canFishInLava() && original.call(fluidState, FluidTags.LAVA);
    }

    @WrapOperation(
            method = "catchingFish",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"
            )
    )
    private boolean jobsplustools$showParticlesOnLava(BlockState blockState, Block block, Operation<Boolean> original) {
        return original.call(blockState, block) || this.jobsplustools$canFishInLava() && original.call(blockState, Blocks.LAVA);
    }

    @ModifyArg(
            method = "catchingFish",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"
            ),
            index = 0
    )
    private ParticleOptions jobsplustools$replaceWaterParticles(ParticleOptions particle, @Local(argsOnly = true) BlockPos pos) {
        if (!this.jobsplustools$canFishInLava() || !((FishingHook) (Object) this).level().getFluidState(pos).is(FluidTags.LAVA)) {
            return particle;
        }
        if (particle == ParticleTypes.BUBBLE) return ParticleTypes.LAVA;
        if (particle == ParticleTypes.FISHING) return ParticleTypes.SMALL_FLAME;
        if (particle == ParticleTypes.SPLASH) return ParticleTypes.SMOKE;
        return particle;
    }

    /**
     * The catch spawns inside the lava, where it would burn before it reaches the player.
     */
    @ModifyExpressionValue(
            method = "retrieve",
            at = @At(
                    value = "NEW",
                    target = "(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/item/ItemEntity;"
            )
    )
    private ItemEntity jobsplustools$protectCatchFromLava(ItemEntity itemEntity) {
        if (this.jobsplustools$canFishInLava()) {
            ((FireProtectedItemEntity) itemEntity).jobsplustools$protectFromFire(jobsplustools$CATCH_FIRE_PROTECTION_TICKS);
        }
        return itemEntity;
    }
}
