package com.daqem.jobsplustools.item.component;

import com.daqem.jobsplustools.JobsPlusTools;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record PotionStorageItemComponent(PotionContents contents, int charges, int capacity, boolean isLingering) implements TooltipProvider {

    public static final Codec<PotionStorageItemComponent> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    PotionContents.CODEC.fieldOf("contents").forGetter(PotionStorageItemComponent::contents),
                    Codec.INT.fieldOf("charges").forGetter(PotionStorageItemComponent::charges),
                    Codec.INT.fieldOf("capacity").forGetter(PotionStorageItemComponent::capacity),
                    Codec.BOOL.fieldOf("is_lingering").forGetter(PotionStorageItemComponent::isLingering)
            ).apply(instance, PotionStorageItemComponent::new)
    );

    @Override
    public void addToTooltip(@NotNull List<Component> tooltip, @NotNull TooltipFlag tooltipFlag) {
        if (this.charges() > 0) {
            tooltip.add(JobsPlusTools.API.translatable("tooltip.wand.shoot").withStyle(ChatFormatting.GRAY));
            PotionUtils.addPotionTooltip(this.contents().getAllEffects(), tooltip, 1.0F);
            tooltip.add(JobsPlusTools.API.translatable("tooltip.potion_storage.charges", this.charges(), this.capacity()).withStyle(ChatFormatting.GRAY));
            tooltip.add(JobsPlusTools.API.translatable("tooltip.potion_storage.type", 
                this.isLingering() ? 
                    JobsPlusTools.API.translatable("tooltip.potion_storage.type.lingering") : 
                    JobsPlusTools.API.translatable("tooltip.potion_storage.type.splash")
            ).withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(JobsPlusTools.API.translatable("tooltip.wand.use").withStyle(ChatFormatting.GRAY));
            tooltip.add(JobsPlusTools.API.translatable("tooltip.wand.shoot").withStyle(ChatFormatting.GRAY));
        }
    }

    public InteractionResult addPotion(ItemStack stack, PotionContents potionContents, boolean isLingering) {
        // Potions without effects, such as water and awkward potions, would do nothing when shot
        if (!potionContents.hasEffects()) return InteractionResult.PASS;

        int correctCapacity = getCorrectCapacity(stack);

        if (charges >= correctCapacity) return InteractionResult.PASS;

        // If empty, initialize
        if (charges == 0) {
            JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.set(stack,
                    new PotionStorageItemComponent(potionContents, 1, correctCapacity, isLingering));
            return InteractionResult.SUCCESS;
        }

        // Check compatibility
        if (this.isLingering == isLingering && this.contents.equals(potionContents)) {
            JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.set(stack,
                    new PotionStorageItemComponent(this.contents, this.charges + 1, correctCapacity, this.isLingering)
            );
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public InteractionResult consumeCharge(ItemStack stack) {
        int correctCapacity = getCorrectCapacity(stack);

        if (charges > 0) {
            JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.set(stack,
                    new PotionStorageItemComponent(this.contents, this.charges - 1, correctCapacity, this.isLingering)
            );
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    private int getCorrectCapacity(ItemStack stack) {
        var defaultComp = JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.get(stack.getItem().getDefaultInstance());
        return defaultComp != null ? defaultComp.capacity() : this.capacity;
    }

    public int getColorOr(int defaultColor) {
        return this.contents.getColorOr(defaultColor);
    }
}
