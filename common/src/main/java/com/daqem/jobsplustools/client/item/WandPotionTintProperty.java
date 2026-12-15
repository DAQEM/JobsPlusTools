package com.daqem.jobsplustools.client.item;

import com.daqem.jobsplustools.item.component.JobsPlusToolsDataComponentTypes;
import com.daqem.jobsplustools.item.component.PotionStorageItemComponent;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Tints the potion overlay ({@code layer1}) of a wand with the color of the stored potion.
 */
public class WandPotionTintProperty implements ItemColor {

    public static final int DEFAULT_COLOR = 0x00000000;
    public static final int POTION_LAYER = 1;
    private static final int NO_TINT = -1;

    @Override
    public int getColor(@NotNull ItemStack itemStack, int tintIndex) {
        if (tintIndex != POTION_LAYER) {
            return NO_TINT;
        }
        PotionStorageItemComponent component = itemStack.get(JobsPlusToolsDataComponentTypes.POTION_STORAGE_ITEM_COMPONENT.get());
        return (component != null && component.charges() > 0) ? FastColor.ARGB32.opaque(component.getColorOr(DEFAULT_COLOR)) : DEFAULT_COLOR;
    }
}
