package com.daqem.jobsplustools.mixin;

import com.daqem.jobsplustools.item.component.ExperienceItemComponent;
import com.daqem.jobsplustools.item.component.JobsPlusToolsItemComponents;
import com.daqem.jobsplustools.item.component.ModeItemComponent;
import com.daqem.jobsplustools.item.component.PotionStorageItemComponent;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SmithingTransformRecipe.class)
public class MixinSmithingTransformRecipe {

    @Inject(method = "assemble(Lnet/minecraft/world/Container;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void jobsplustools$assemble(Container container, RegistryAccess registryAccess, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();

        if (!result.isEmpty()) {
            ItemStack defaultStack = result.getItem().getDefaultInstance();

            // 1. Fix Modes (adds 5x5x5, etc.)
            if (JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT.has(result)) {
                ModeItemComponent defaultMode = JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT.get(defaultStack);
                if (defaultMode != null) {
                    JobsPlusToolsItemComponents.MODE_ITEM_COMPONENT.update(result, defaultMode, current ->
                            new ModeItemComponent(
                                    current.modeType(),
                                    current.selectedMode(),
                                    defaultMode.availableModes() // Use the new tier's available modes
                            )
                    );
                }
            }

            // 2. Fix Experience Jar Capacity (e.g. Diamond 10k -> Netherite 25k)
            if (JobsPlusToolsItemComponents.EXPERIENCE_ITEM_COMPONENT.has(result)) {
                ExperienceItemComponent defaultExp = JobsPlusToolsItemComponents.EXPERIENCE_ITEM_COMPONENT.get(defaultStack);
                if (defaultExp != null) {
                    JobsPlusToolsItemComponents.EXPERIENCE_ITEM_COMPONENT.update(result, defaultExp, current ->
                            new ExperienceItemComponent(
                                    current.experience(),
                                    defaultExp.capacity() // Use the new tier's capacity
                            )
                    );
                }
            }

            // 3. Fix Wand Potion Capacity
            if (JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.has(result)) {
                PotionStorageItemComponent defaultPotion = JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.get(defaultStack);
                if (defaultPotion != null) {
                    JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.update(result, defaultPotion, current ->
                            new PotionStorageItemComponent(
                                    current.contents(),
                                    current.charges(),
                                    defaultPotion.capacity(), // Use the new tier's capacity
                                    current.isLingering()
                            )
                    );
                }
            }
        }
    }
}
