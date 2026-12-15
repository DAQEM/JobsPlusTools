package com.daqem.jobsplustools.item;

import com.daqem.jobsplustools.JobsPlusTools;
import com.daqem.jobsplustools.item.component.JobsPlusToolsDataComponentTypes;
import com.daqem.jobsplustools.item.component.ModeItemComponent;
import com.daqem.jobsplustools.item.mode.IMode;
import com.daqem.jobsplustools.item.mode.type.IModeType;
import com.daqem.jobsplustools.item.mode.type.placer.MultiBlockPlacerType;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import org.jetbrains.annotations.NotNull;

public class TrowelItem extends DiggerItem {
    public TrowelItem(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, TagKey.create(Registries.BLOCK, JobsPlusTools.API.getId("mineable/trowel")), properties.attributes(createAttributes(tier, attackDamage, attackSpeed)));
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() != null && context.getPlayer().isCrouching()) {
            return InteractionResult.PASS;
        }

        if (context.getItemInHand().has(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get())) {
            ModeItemComponent modeItemComponent = context.getItemInHand().get(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get());
            if (modeItemComponent != null) {
                IModeType modeType = modeItemComponent.getModeType();
                if (modeType instanceof MultiBlockPlacerType placerType) {
                    IMode selectedMode = placerType.getSelectedMode(modeItemComponent);
                    return placerType.onPlace(selectedMode, context);
                }
            }
        }
        return super.useOn(context);
    }
}