package com.daqem.jobsplustools.item;

import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public class LongswordItem extends SwordItem {

    public LongswordItem(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        // SwordItem#createAttributes is the same, but only takes whole numbers as attack damage
        super(tier, properties.attributes(DiggerItem.createAttributes(tier, attackDamage, attackSpeed)));
    }
}
