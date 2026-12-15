package com.daqem.jobsplustools.client;

import com.daqem.jobsplustools.JobsPlusTools;
import com.daqem.jobsplustools.client.item.ExperienceJarExperienceProperty;
import com.daqem.jobsplustools.client.item.WandPotionChargesProperty;
import com.daqem.jobsplustools.client.item.WandPotionTintProperty;
import com.daqem.jobsplustools.entity.JobsPlusToolsEntityTypes;
import com.daqem.jobsplustools.item.CompoundBowItem;
import com.daqem.jobsplustools.item.FishingRodItem;
import com.daqem.jobsplustools.item.WandItem;
import com.daqem.jobsplustools.item.component.JobsPlusToolsDataComponentTypes;
import com.daqem.knot.Knot;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.function.BiConsumer;

public class JobsPlusToolsClient {

    public static final ResourceLocation PULL = ResourceLocation.withDefaultNamespace("pull");
    public static final ResourceLocation PULLING = ResourceLocation.withDefaultNamespace("pulling");
    public static final ResourceLocation CAST = ResourceLocation.withDefaultNamespace("cast");
    public static final ResourceLocation EXPERIENCE = JobsPlusTools.API.getId("experience");
    public static final ResourceLocation POTION_CHARGES = JobsPlusTools.API.getId("potion_charges");

    private static final ClampedItemPropertyFunction PULL_PROPERTY = (stack, level, entity, seed) ->
            entity == null || entity.getUseItem() != stack ? 0.0F : (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F;
    private static final ClampedItemPropertyFunction PULLING_PROPERTY = (stack, level, entity, seed) ->
            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F;
    private static final ClampedItemPropertyFunction CAST_PROPERTY = (stack, level, entity, seed) -> {
        if (!(entity instanceof Player player) || player.fishing == null) {
            return 0.0F;
        }
        boolean rodInMainHand = player.getMainHandItem().getItem() instanceof net.minecraft.world.item.FishingRodItem;
        return (rodInMainHand ? player.getMainHandItem() : player.getOffhandItem()) == stack ? 1.0F : 0.0F;
    };

    public static void initClient() {
        Knot.ENTITY_RENDERER_REGISTRY.register(JobsPlusToolsEntityTypes.FISHING_HOOK, FishingHookRenderer::new);
    }

    /**
     * Registers the predicates used by the {@code overrides} of our item models. Must be called after the items are
     * registered.
     */
    public static void registerItemProperties(ItemPropertyRegistrar registrar) {
        ClampedItemPropertyFunction experience = new ExperienceJarExperienceProperty();
        ClampedItemPropertyFunction potionCharges = new WandPotionChargesProperty();

        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof CompoundBowItem) {
                registrar.register(item, PULL, PULL_PROPERTY);
                registrar.register(item, PULLING, PULLING_PROPERTY);
            }
            if (item instanceof FishingRodItem) {
                registrar.register(item, CAST, CAST_PROPERTY);
            }
            if (item instanceof WandItem) {
                registrar.register(item, POTION_CHARGES, potionCharges);
            }
            if (item.components().has(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get())) {
                registrar.register(item, EXPERIENCE, experience);
            }
        }
    }

    /**
     * Registers the potion tint of our wands. Must be called after the items are registered.
     */
    public static void registerItemColors(BiConsumer<ItemColor, Item> registrar) {
        ItemColor potionTint = new WandPotionTintProperty();

        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof WandItem) {
                registrar.accept(potionTint, item);
            }
        }
    }

    @FunctionalInterface
    public interface ItemPropertyRegistrar {

        void register(Item item, ResourceLocation id, ClampedItemPropertyFunction property);
    }
}
