package com.daqem.jobsplustools.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.daqem.jobsplustools.item.component.ExperienceItemComponent;
import com.daqem.jobsplustools.item.component.ItemComponentType;
import com.daqem.jobsplustools.item.component.JobsPlusToolsItemComponents;
import com.daqem.jobsplustools.item.component.ModeItemComponent;
import com.daqem.jobsplustools.item.component.TooltipProvider;
import com.daqem.jobsplustools.item.mode.IMode;
import com.daqem.jobsplustools.item.mode.type.BlockBreakerType;
import com.daqem.jobsplustools.item.mode.type.IModeType;
import com.daqem.jobsplustools.item.mode.type.replacer.BlockReplacerType;
import com.daqem.jobsplustools.util.ExperienceHandler;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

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

    @ModifyExpressionValue(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/Item;use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;"
            )
    )
    private InteractionResultHolder<ItemStack> jobsplustools$modifyUseInteractionResult(InteractionResultHolder<ItemStack> original, Level level, Player player, InteractionHand hand) {
        if (!original.getResult().consumesAction() && player instanceof ServerPlayer serverPlayer) {
            ItemStack itemStack = (ItemStack) (Object) this;
            if (hand == InteractionHand.MAIN_HAND && JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT.has(itemStack)) {
                ModeItemComponent modeItemComponent = JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT.get(itemStack);
                if (modeItemComponent != null) {
                    if (serverPlayer.isCrouching()) {
                        if (modeItemComponent.switchMode(itemStack)) {
                            ModeItemComponent newModeItemComponent = JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT.get(itemStack);
                            if (newModeItemComponent != null) {
                                IModeType modeType = newModeItemComponent.getModeType();
                                IMode selectedMode = modeType.getSelectedMode(newModeItemComponent);
                                serverPlayer.sendSystemMessage(selectedMode.getName().withStyle(ChatFormatting.GREEN), true);
                                return InteractionResultHolder.consume(itemStack);
                            }
                        }
                    } else if (modeItemComponent.getModeType() instanceof BlockReplacerType blockReplacer) {
                        IMode selectedMode = blockReplacer.getSelectedMode(modeItemComponent);
                        BlockHitResult blockHitResult = BlockBreakerType.getBlockHitResult(player, level);
                        blockReplacer.replaceBlocks(selectedMode, serverPlayer, player.level(), blockHitResult.getBlockPos());
                    }
                }
            }
            if (JobsPlusToolsItemComponents.EXPERIENCE_ITEM_COMPONENT.has(itemStack)) {
                ExperienceItemComponent experienceItemComponent = JobsPlusToolsItemComponents.EXPERIENCE_ITEM_COMPONENT.get(itemStack);
                if (experienceItemComponent != null) {
                    if (player.isCrouching()) {
                        int totalExperienceForNextLevel = serverPlayer.getXpNeededForNextLevel();
                        float progressToNextLevel = serverPlayer.experienceProgress;
                        int experienceNeededForNextLevel = Math.max(totalExperienceForNextLevel - Mth.floor(progressToNextLevel * totalExperienceForNextLevel), 1);
                        int experienceInJar = experienceItemComponent.experience();
                        int experienceToExtract = Math.min(experienceInJar, experienceNeededForNextLevel);
                        experienceItemComponent.extractExperience(itemStack, experienceToExtract);
                        serverPlayer.giveExperiencePoints(experienceToExtract);
                    } else {
                        int totalExperience = (int) (ExperienceHandler.getExperienceForLevel(serverPlayer.experienceLevel) + (serverPlayer.experienceProgress * serverPlayer.getXpNeededForNextLevel()));
                        int jarCapacity = experienceItemComponent.capacity();
                        int experienceInJar = experienceItemComponent.experience();
                        int spaceInJar = jarCapacity - experienceInJar;
                        int experienceToInsert = Math.min(totalExperience, spaceInJar);
                        experienceItemComponent.insertExperience(itemStack, experienceToInsert);
                        serverPlayer.giveExperiencePoints(-experienceToInsert);
                    }
                    return InteractionResultHolder.consume(itemStack);
                }
            }
        }
        return original;
    }
}
