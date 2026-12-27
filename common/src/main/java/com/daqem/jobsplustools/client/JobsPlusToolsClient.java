package com.daqem.jobsplustools.client;

import com.daqem.jobsplustools.item.component.ModeItemComponent;
import com.daqem.jobsplustools.item.mode.IMode;
import com.daqem.jobsplustools.item.mode.type.IModeType;
import com.daqem.jobsplustools.item.mode.type.breaker.ConnectedBlockBreakerType;
import com.daqem.jobsplustools.item.mode.type.breaker.MultiBlockBreakerType;
import com.daqem.jobsplustools.item.mode.type.placer.MultiBlockPlacerType;
import com.daqem.jobsplustools.item.mode.type.replacer.MultiBlockReplacerType;
import com.daqem.jobsplustools.item.mode.type.replacer.result.ReplaceableResult;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.List;
import com.daqem.jobsplustools.item.JobsPlusToolsItems;
import com.daqem.knot.events.client.ClientLevelRenderEvent;
import com.daqem.jobsplustools.JobsPlusTools;
import com.daqem.jobsplustools.client.item.ExperienceJarExperienceProperty;
import com.daqem.jobsplustools.client.item.WandPotionChargesProperty;
import com.daqem.jobsplustools.client.item.WandPotionTintProperty;
import com.daqem.jobsplustools.entity.JobsPlusToolsEntityTypes;
import com.daqem.jobsplustools.item.FishingRodItem;
import com.daqem.jobsplustools.item.component.JobsPlusToolsDataComponentTypes;
import com.daqem.knot.Knot;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;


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
        Knot.Events.Client.LEVEL_RENDER_HIT_OUTLINE.register(JobsPlusToolsClient::renderHitOutline);
        var experience = new ExperienceJarExperienceProperty();
        var charges = new WandPotionChargesProperty();
        var tint = new WandPotionTintProperty();
        for (var item : List.of(
                JobsPlusToolsItems.WOODEN_COMPOUND_BOW,
                JobsPlusToolsItems.STONE_COMPOUND_BOW,
                JobsPlusToolsItems.COPPER_COMPOUND_BOW,
                JobsPlusToolsItems.IRON_COMPOUND_BOW,
                JobsPlusToolsItems.GOLDEN_COMPOUND_BOW,
                JobsPlusToolsItems.DIAMOND_COMPOUND_BOW,
                JobsPlusToolsItems.NETHERITE_COMPOUND_BOW)) {
            Knot.ITEM_PROPERTIES_REGISTRY.register(item, PULL, PULL_PROPERTY);
            Knot.ITEM_PROPERTIES_REGISTRY.register(item, PULLING, PULLING_PROPERTY);
        }
        for (var item : List.of(
                JobsPlusToolsItems.STONE_FISHING_ROD,
                JobsPlusToolsItems.COPPER_FISHING_ROD,
                JobsPlusToolsItems.IRON_FISHING_ROD,
                JobsPlusToolsItems.GOLDEN_FISHING_ROD,
                JobsPlusToolsItems.DIAMOND_FISHING_ROD,
                JobsPlusToolsItems.NETHERITE_FISHING_ROD)) {
            Knot.ITEM_PROPERTIES_REGISTRY.register(item, CAST, CAST_PROPERTY);
        }
        for (var item : List.of(
                JobsPlusToolsItems.WOODEN_WAND,
                JobsPlusToolsItems.STONE_WAND,
                JobsPlusToolsItems.COPPER_WAND,
                JobsPlusToolsItems.IRON_WAND,
                JobsPlusToolsItems.GOLDEN_WAND,
                JobsPlusToolsItems.DIAMOND_WAND,
                JobsPlusToolsItems.NETHERITE_WAND)) {
            Knot.ITEM_PROPERTIES_REGISTRY.register(item, POTION_CHARGES, charges);
            Knot.COLOR_HANDLER_REGISTRY.registerItemColors(tint, item);
        }
        for (var item : List.of(
                JobsPlusToolsItems.WOODEN_EXPERIENCE_JAR,
                JobsPlusToolsItems.STONE_EXPERIENCE_JAR,
                JobsPlusToolsItems.COPPER_EXPERIENCE_JAR,
                JobsPlusToolsItems.IRON_EXPERIENCE_JAR,
                JobsPlusToolsItems.GOLDEN_EXPERIENCE_JAR,
                JobsPlusToolsItems.DIAMOND_EXPERIENCE_JAR,
                JobsPlusToolsItems.NETHERITE_EXPERIENCE_JAR)) {
            Knot.ITEM_PROPERTIES_REGISTRY.register(item, EXPERIENCE, experience);
        }
    }

    private static void renderHitOutline(PoseStack poseStack, VertexConsumer consumer, Entity entity, double camX, double camY, double camZ,
                                         BlockPos hitPos, BlockState hitState, ClientLevelRenderEvent.ShapeOutlineRenderer renderer) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        ClientLevel level = minecraft.level;
        if (player == null || level == null) return;

        HitResult hitResult = minecraft.hitResult;
        if (!(hitResult instanceof BlockHitResult blockHitResult) || hitResult.getType() != HitResult.Type.BLOCK)
            return;

        ItemStack mainHandItem = player.getMainHandItem();
        if (mainHandItem.has(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get())) {
            ModeItemComponent modeItemComponent = mainHandItem.get(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get());
            if (modeItemComponent == null) return;

            BlockPos blockPos = blockHitResult.getBlockPos();
            BlockState blockState = level.getBlockState(blockPos);
            IModeType modeType = modeItemComponent.getModeType();
            if (modeType == null) return;
            IMode selectedMode = modeType.getSelectedMode(modeItemComponent);
            if (selectedMode == null) return;

            // For Placer, we don't need correct tool check, but for others we might
            if (!(modeType instanceof MultiBlockPlacerType) && !mainHandItem.isCorrectToolForDrops(blockState)) {
                if (modeType instanceof MultiBlockReplacerType multiBlockReplacer) {
                    ReplaceableResult result = multiBlockReplacer.isReplaceable(blockState);
                    if (!result.shouldBreak() && !result.shouldPlace()) {
                        return;
                    }
                } else {
                    return;
                }
            }

            Collection<BlockPos> extraBlocks = Collections.emptyList();

            switch (modeType) {
                case MultiBlockBreakerType breaker ->
                        extraBlocks = breaker.getBlocksToMine(selectedMode, player, level, blockPos);
                case ConnectedBlockBreakerType breaker ->
                        extraBlocks = breaker.getBlocksToMine(selectedMode, player, level, blockPos);
                case MultiBlockReplacerType replacer ->
                        extraBlocks = replacer.getBlocksToMine(selectedMode, player, level, blockPos).stream()
                                .filter(pos -> !pos.equals(blockPos))
                                .filter(pos -> {
                                    BlockState stateAtPos = level.getBlockState(pos);
                                    ReplaceableResult result = replacer.isReplaceable(stateAtPos);
                                    return result.shouldBreak() || result.shouldPlace();
                                })
                                .collect(Collectors.toSet());
                case MultiBlockPlacerType placer ->
                        extraBlocks = placer.getBlocksToPlace(selectedMode, player, level, blockPos, blockHitResult.getDirection());
                default -> {
                }
            }

            if (extraBlocks.isEmpty()) return;

            for (BlockPos pos : extraBlocks) {
                if (pos.equals(blockPos)) continue;

                VoxelShape shape;
                if (modeType instanceof MultiBlockPlacerType) {
                    // Render full cube for placement preview
                    shape = Shapes.block();
                } else {
                    BlockState stateAtPos = level.getBlockState(pos);
                    if (stateAtPos.isAir() || !level.getWorldBorder().isWithinBounds(pos)) continue;
                    shape = stateAtPos.getShape(level, pos, CollisionContext.of(player));
                }

                if (shape.isEmpty()) continue;

                // Same color as vanilla's LevelRenderer#renderHitOutline
                renderer.renderShape(poseStack, consumer, shape, pos.getX() - camX, pos.getY() - camY, pos.getZ() - camZ, 0.0F, 0.0F, 0.0F, 0.4F);
            }
        }
    }
}
