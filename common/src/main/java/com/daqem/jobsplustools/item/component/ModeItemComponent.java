package com.daqem.jobsplustools.item.component;

import com.daqem.jobsplustools.JobsPlusTools;
import com.daqem.jobsplustools.item.mode.IMode;
import com.daqem.jobsplustools.item.mode.type.IModeType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record ModeItemComponent(
        ResourceLocation modeType,
        int selectedMode,
        List<Integer> availableModes
) implements TooltipProvider {

    public static final Codec<ModeItemComponent> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ResourceLocation.CODEC.fieldOf("type").forGetter(ModeItemComponent::modeType),
                    Codec.INT.fieldOf("selected").forGetter(ModeItemComponent::selectedMode),
                    Codec.list(Codec.INT).fieldOf("available").forGetter(ModeItemComponent::availableModes)
            ).apply(instance, ModeItemComponent::new)
    );

    @Override
    public void addToTooltip(@NotNull List<Component> tooltip, @NotNull TooltipFlag tooltipFlag) {
        IModeType modeType = this.getModeType();
        if (modeType != null) {
            Class<? extends IMode> modeClass = modeType.getModeClass();
            IMode[] allModes = modeClass.getEnumConstants();
            List<Integer> availableModesInts = this.availableModes();
            List<IMode> availableModes = new ArrayList<>();
            for (int i = 0; i < allModes.length; i++) {
                if (availableModesInts.contains(i)) {
                    availableModes.add(allModes[i]);
                }
            }

            if (availableModes.isEmpty()) {
                tooltip.add(JobsPlusTools.API.translatable("tooltip.no_modes").copy().setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
                return;
            }
            MutableComponent modes = JobsPlusTools.API.literal("").copy();
            for (IMode mode : availableModes) {
                MutableComponent component = mode.getName().copy();

                int selectedIndex = this.selectedMode();
                if (selectedIndex >= 0 && selectedIndex < allModes.length && mode.equals(allModes[selectedIndex])) {
                    component.setStyle(Style.EMPTY.withColor(ChatFormatting.GREEN));
                } else {
                    component.setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
                }

                if (availableModes.indexOf(mode) != availableModes.size() - 1) {
                    component.append(JobsPlusTools.API.literal(", ").copy().setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
                }
                modes.append(component);
            }
            tooltip.add(JobsPlusTools.API.translatable("tooltip.modes", modes).copy().setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
            tooltip.add(JobsPlusTools.API.translatable("tooltip.switch_mode").copy().setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
        }
    }

    public boolean switchMode(ItemStack itemStack) {
        ItemStack defaultInstance = itemStack.getItem().getDefaultInstance();
        ModeItemComponent defaultComponent = JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT.get(defaultInstance);

        List<Integer> correctModes = (defaultComponent != null) ? defaultComponent.availableModes() : this.availableModes();

        if (correctModes.size() <= 1) {
            return false;
        }

        JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT.update(itemStack,
                this,
                x -> {
                    int nextIndex = correctModes.indexOf(x.selectedMode()) + 1;
                    if (nextIndex >= correctModes.size()) {
                        nextIndex = 0;
                    }

                    return new ModeItemComponent(
                            x.modeType(),
                            correctModes.get(nextIndex),
                            correctModes
                    );
                }
        );
        return true;
    }

    public IModeType getModeType() {
        Set<ResourceLocation> locations = IModeType.MODE_TYPES.keySet();
        if (locations.contains(this.modeType())) {
            return IModeType.MODE_TYPES.get(this.modeType());
        }
        throw new IllegalStateException("Invalid mode type: " + this.modeType());
    }
}
