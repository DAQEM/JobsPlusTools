package com.daqem.jobsplustools.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.daqem.jobsplustools.item.component.JobsPlusToolsDataComponentTypes;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TooltipProvider;

@Mixin(ItemStack.class)
public abstract class MixinItemStack {

    @Shadow
    public abstract <T extends TooltipProvider> void addToTooltip(DataComponentType<T> type, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> consumer, TooltipFlag flag);

    @Inject(
            method = "addDetailsToTooltip",
            at = @At(value = "HEAD")
    )
    private void jobsplustools$addDetailsToTooltip(Item.TooltipContext context, TooltipDisplay display, Player player, TooltipFlag tooltipFlag, Consumer<Component> builder, CallbackInfo ci) {
        this.addToTooltip(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get(), context, display, builder, tooltipFlag);
        this.addToTooltip(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get(), context, display, builder, tooltipFlag);
        this.addToTooltip(JobsPlusToolsDataComponentTypes.POTION_STORAGE_ITEM_COMPONENT.get(), context, display, builder, tooltipFlag);
    }
}
