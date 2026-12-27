package com.daqem.jobsplustools.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.daqem.jobsplustools.item.component.ItemComponentType;
import com.daqem.jobsplustools.item.component.JobsPlusToolsItemComponents;
import com.daqem.jobsplustools.item.component.TooltipProvider;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

@Mixin(ItemStack.class)
public abstract class MixinItemStack {

    @Inject(
            method = "getTooltipLines",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Ljava/util/List;Lnet/minecraft/world/item/TooltipFlag;)V"
            )
    )
    private void jobsplustools$addDetailsToTooltip(Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable<List<Component>> cir, @Local List<Component> tooltip) {
        this.jobsplustools$addToTooltip(JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT, tooltip, tooltipFlag);
        this.jobsplustools$addToTooltip(JobsPlusToolsItemComponents.EXPERIENCE_ITEM_COMPONENT, tooltip, tooltipFlag);
        this.jobsplustools$addToTooltip(JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT, tooltip, tooltipFlag);
    }

    @Unique
    private void jobsplustools$addToTooltip(ItemComponentType<? extends TooltipProvider> componentType, List<Component> tooltip, TooltipFlag tooltipFlag) {
        TooltipProvider component = componentType.get((ItemStack) (Object) this);
        if (component != null) {
            component.addToTooltip(tooltip, tooltipFlag);
        }
    }
}
