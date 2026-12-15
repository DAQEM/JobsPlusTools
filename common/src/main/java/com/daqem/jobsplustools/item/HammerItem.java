package com.daqem.jobsplustools.item;

import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;

public class HammerItem extends PickaxeItem {

    public HammerItem(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, properties.attributes(createAttributes(tier, attackDamage, attackSpeed)));
    }
}
