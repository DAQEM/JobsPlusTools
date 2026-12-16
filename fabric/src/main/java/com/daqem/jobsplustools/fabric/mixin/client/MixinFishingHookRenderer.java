package com.daqem.jobsplustools.fabric.mixin.client;

import com.daqem.jobsplustools.item.FishingRodItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Vanilla 1.20.1 only recognises {@code minecraft:fishing_rod} when it decides from which hand the fishing line starts,
 * so the line of our fishing rods would start from the wrong hand. Forge already patches this check.
 */
@Mixin(FishingHookRenderer.class)
public class MixinFishingHookRenderer {

    @ModifyExpressionValue(
            method = "render(Lnet/minecraft/world/entity/projectile/FishingHook;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"
            )
    )
    private boolean jobsplustools$isFishingRod(boolean original, @Local ItemStack mainHandItem) {
        return original || mainHandItem.getItem() instanceof FishingRodItem;
    }
}
