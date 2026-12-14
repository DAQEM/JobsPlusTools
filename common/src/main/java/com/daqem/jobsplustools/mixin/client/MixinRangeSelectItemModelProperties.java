package com.daqem.jobsplustools.mixin.client;

import com.daqem.jobsplustools.JobsPlusTools;
import com.daqem.jobsplustools.client.item.ExperienceJarExperienceProperty;
import com.daqem.jobsplustools.client.item.WandPotionChargesProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RangeSelectItemModelProperties.class)
public class MixinRangeSelectItemModelProperties {

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void onBootstrap(WritableRegistry<MapCodec<? extends RangeSelectItemModelProperty>> registry, CallbackInfo ci) {
        Registry.register(registry, JobsPlusTools.API.getId("experience"), ExperienceJarExperienceProperty.TYPE);
        Registry.register(registry, JobsPlusTools.API.getId("potion_charges"), WandPotionChargesProperty.TYPE);
    }
}
