package com.daqem.jobsplustools.item;

import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;

public class ExcavatorItem extends ShovelItem {

    public ExcavatorItem(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, properties.attributes(createAttributes(tier, attackDamage, attackSpeed)));
    }
}
