package com.daqem.jobsplustools.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ExcavatorItem extends Item {
    
    public ExcavatorItem(ToolMaterial toolMaterial, float f, float g, Properties properties) {
        super(properties.shovel(toolMaterial, f, g));
    }
}