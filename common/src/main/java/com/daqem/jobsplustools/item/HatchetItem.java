package com.daqem.jobsplustools.item;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Tier;

public class HatchetItem extends AxeItem {

    public HatchetItem(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, properties.attributes(createAttributes(tier, attackDamage, attackSpeed)));
    }
}
