package com.daqem.jobsplustools.client.item;

import com.daqem.jobsplustools.item.component.JobsPlusToolsDataComponentTypes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ExperienceJarExperienceProperty implements ClampedItemPropertyFunction {

    @Override
    public float unclampedCall(@NotNull ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int seed) {
        var experienceComponent = itemStack.get(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get());
        if (experienceComponent != null) {
            int currentExperience = experienceComponent.experience();
            int capacity = experienceComponent.capacity();
            if (capacity != 0) {
                return (float) currentExperience / (float) capacity;
            }
        }
        return 0.0f;
    }
}
