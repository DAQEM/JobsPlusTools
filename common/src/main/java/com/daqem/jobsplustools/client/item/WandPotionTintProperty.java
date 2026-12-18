package com.daqem.jobsplustools.client.item;

import com.daqem.jobsplustools.item.component.JobsPlusToolsItemComponents;
import com.daqem.jobsplustools.item.component.PotionStorageItemComponent;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Tints the potion overlay ({@code layer1}) of a wand with the color of the stored potion.
 */
public class WandPotionTintProperty implements ItemColor {

    /**
     * The color vanilla gives to potions without effects.
     */
    public static final int DEFAULT_COLOR = PotionUtils.getColor(List.of());
    public static final int POTION_LAYER = 1;
    private static final int NO_TINT = -1;

    @Override
    public int getColor(@NotNull ItemStack itemStack, int tintIndex) {
        if (tintIndex != POTION_LAYER) {
            return NO_TINT;
        }
        PotionStorageItemComponent component = JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.get(itemStack);
        if (component == null || component.charges() <= 0) {
            return NO_TINT;
        }
        return component.getColorOr(DEFAULT_COLOR);
    }
}
