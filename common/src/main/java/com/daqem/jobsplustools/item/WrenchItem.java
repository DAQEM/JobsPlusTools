package com.daqem.jobsplustools.item;

import com.daqem.jobsplustools.JobsPlusTools;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WrenchItem extends DiggerItem {

    public WrenchItem(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(attackDamage, attackSpeed, tier, TagKey.create(Registries.BLOCK, JobsPlusTools.API.getId("mineable/wrench")), properties);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemStack, @Nullable Level level, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        tooltipComponents.add(JobsPlusTools.API.translatable("tooltip.wrench.use").withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(JobsPlusTools.API.translatable("tooltip.wrench.arms").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(itemStack, level, tooltipComponents, tooltipFlag);
    }
}
