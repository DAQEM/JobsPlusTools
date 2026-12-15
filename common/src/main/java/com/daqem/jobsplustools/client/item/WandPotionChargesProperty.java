package com.daqem.jobsplustools.client.item;

import com.daqem.jobsplustools.item.component.JobsPlusToolsDataComponentTypes;
import com.daqem.jobsplustools.item.component.PotionStorageItemComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The potion charges of a wand. Item model predicates are clamped to {@code [0, 1]}, so any wand with at least one
 * charge yields {@code 1}.
 */
public class WandPotionChargesProperty implements ClampedItemPropertyFunction {

    @Override
    public float unclampedCall(@NotNull ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int seed) {
        PotionStorageItemComponent component = itemStack.get(JobsPlusToolsDataComponentTypes.POTION_STORAGE_ITEM_COMPONENT.get());
        return component != null ? component.charges() : 0.0F;
    }
}
