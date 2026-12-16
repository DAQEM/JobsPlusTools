package com.daqem.jobsplustools.event;

import com.daqem.jobsplustools.item.component.JobsPlusToolsItemComponents;
import com.daqem.jobsplustools.item.component.ModeItemComponent;
import com.daqem.jobsplustools.item.mode.IMode;
import com.daqem.jobsplustools.item.mode.type.BlockBreakerType;
import com.daqem.jobsplustools.player.JobsPlusToolsPlayer;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.block.BlockEvent;
import net.minecraft.world.item.ItemStack;

public class BreakBlockEvent {

    public static void registerEvent() {
        BlockEvent.BREAK_BLOCK.register((level, pos, state, player) -> {

            ItemStack itemStack = player.getMainHandItem();

            if (player instanceof JobsPlusToolsPlayer jobsPlusToolsPlayer
                    && !jobsPlusToolsPlayer.jobsplustools$isBreakingBlock()
                    && itemStack.isCorrectToolForDrops(state)) {

                ModeItemComponent modeItemComponent = JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT.get(itemStack);

                if (modeItemComponent != null && modeItemComponent.getModeType() instanceof BlockBreakerType blockBreakerType) {
                    IMode selectedMode = blockBreakerType.getSelectedMode(modeItemComponent);
                    blockBreakerType.onBlockBreak(selectedMode, player, level, pos, state);
                }
            }
            return EventResult.PASS;
        });
    }
}
