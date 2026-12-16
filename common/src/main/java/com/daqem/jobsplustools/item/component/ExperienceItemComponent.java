package com.daqem.jobsplustools.item.component;

import com.daqem.jobsplustools.JobsPlusTools;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record ExperienceItemComponent(int experience, int capacity) implements TooltipProvider {

    public static final Codec<ExperienceItemComponent> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.INT.fieldOf("experience").forGetter(ExperienceItemComponent::experience),
                    Codec.INT.fieldOf("capacity").forGetter(ExperienceItemComponent::capacity)
            ).apply(instance, ExperienceItemComponent::new)
    );

    @Override
    public void addToTooltip(@NotNull List<Component> tooltip, @NotNull TooltipFlag tooltipFlag) {
        tooltip.add(JobsPlusTools.API.translatable("tooltip.experience", this.experience(), this.capacity()).withStyle(ChatFormatting.GRAY));
        tooltip.add(JobsPlusTools.API.translatable("tooltip.experience.usage.insert").withStyle(ChatFormatting.GRAY));
        tooltip.add(JobsPlusTools.API.translatable("tooltip.experience.usage.extract").withStyle(ChatFormatting.GRAY));
    }

    public void extractExperience(ItemStack itemStack, int experienceToExtract) {
        int correctCapacity = getCorrectCapacity(itemStack);

        int newExperience = Math.max(0, this.experience - experienceToExtract);
        JobsPlusToolsItemComponents.EXPERIENCE_ITEM_COMPONENT.set(itemStack,
                new ExperienceItemComponent(newExperience, correctCapacity)
        );
    }

    public void insertExperience(ItemStack itemStack, int experienceToInsert) {
        int correctCapacity = getCorrectCapacity(itemStack);

        int newExperience = Math.min(correctCapacity, this.experience + experienceToInsert);
        JobsPlusToolsItemComponents.EXPERIENCE_ITEM_COMPONENT.set(itemStack,
                new ExperienceItemComponent(newExperience, correctCapacity)
        );
    }

    private int getCorrectCapacity(ItemStack stack) {
        var defaultComp = JobsPlusToolsItemComponents.EXPERIENCE_ITEM_COMPONENT.get(stack.getItem().getDefaultInstance());
        return defaultComp != null ? defaultComp.capacity() : this.capacity;
    }
}
