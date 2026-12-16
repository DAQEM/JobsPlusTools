package com.daqem.jobsplustools.item.component;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * An item component that adds lines to the tooltip of its item.
 */
public interface TooltipProvider {

    void addToTooltip(@NotNull List<Component> tooltip, @NotNull TooltipFlag tooltipFlag);
}
