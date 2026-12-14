package com.daqem.jobsplustools.mixin.client;

import com.daqem.jobsplustools.JobsPlusTools;
import com.daqem.jobsplustools.client.item.WandPotionTintProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemTintSources.class)
public class MixinItemTintSources {

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void onBootstrap(WritableRegistry<MapCodec<? extends ItemTintSource>> registry, CallbackInfo ci) {
        Registry.register(registry, JobsPlusTools.API.getId("potion"), WandPotionTintProperty.TYPE);
    }
}
