package com.daqem.jobsplustools.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class HatchetItem extends Item {

    public HatchetItem(ToolMaterial toolMaterial, float attackDamage, float attackSpeed, Properties properties) {
        super(properties.axe(toolMaterial, attackDamage, attackSpeed));
    }
}
