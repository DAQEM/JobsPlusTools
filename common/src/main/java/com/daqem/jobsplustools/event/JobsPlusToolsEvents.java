package com.daqem.jobsplustools.event;

import com.daqem.jobsplustools.item.WrenchItem;
import com.daqem.jobsplustools.item.component.ExperienceItemComponent;
import com.daqem.jobsplustools.item.component.JobsPlusToolsDataComponentTypes;
import com.daqem.jobsplustools.item.component.ModeItemComponent;
import com.daqem.jobsplustools.item.component.PotionStorageItemComponent;
import com.daqem.jobsplustools.item.mode.IMode;
import com.daqem.jobsplustools.item.mode.breaker.connected.ConnectedBlockBreakerModes;
import com.daqem.jobsplustools.item.mode.type.BlockBreakerType;
import com.daqem.jobsplustools.item.mode.type.IModeType;
import com.daqem.jobsplustools.item.mode.type.breaker.ConnectedBlockBreakerType;
import com.daqem.jobsplustools.item.mode.type.breaker.MultiBlockBreakerType;
import com.daqem.jobsplustools.item.mode.type.replacer.BlockReplacerType;
import com.daqem.jobsplustools.util.ExperienceHandler;
import com.daqem.knot.Knot;
import com.daqem.knot.events.EventPriority;
import com.daqem.knot.events.EventResult;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class JobsPlusToolsEvents {

    private static final EquipmentSlot[] REPAIRABLE_ARMOR_STAND_SLOTS = new EquipmentSlot[]{
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND
    };

    public static void registerEvents() {
        Knot.Events.Block.GET_DESTROY_SPEED.register((player, blockState, blockPos, itemStack, speed) -> {
            ItemStack mainHand = player.getMainHandItem();
            if (mainHand.isCorrectToolForDrops(blockState) && mainHand.has(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get())) {
                ModeItemComponent modeItemComponent = mainHand.get(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get());
                if (modeItemComponent == null) return EventResult.PASS;
                IModeType modeType = modeItemComponent.getModeType();
                IMode selectedMode = modeType.getSelectedMode(modeItemComponent);
                Level level = player.level();
                if (modeType instanceof MultiBlockBreakerType multiBlockBreaker) {
                    Set<BlockPos> blocksToMine = multiBlockBreaker.getBlocksToMine(selectedMode, player, level, blockPos);
                    if (blocksToMine.size() > 1) {
                        speed.setValue(getNewDestroySpeed(speed.floatValue(), blockState, player, level, blocksToMine));
                        return EventResult.PASS;
                    }
                }
                if (modeType instanceof ConnectedBlockBreakerType connectedBlockBreaker) {
                    if (selectedMode == ConnectedBlockBreakerModes.ON) {
                        Set<BlockPos> blocksToMine = connectedBlockBreaker.getBlocksToMine(selectedMode, player, level, blockPos);
                        if (blocksToMine.size() > 1) {
                            speed.setValue(getNewDestroySpeed(speed.floatValue(), blockState, player, level, blocksToMine));
                        }
                    }
                }
            }
            return EventResult.PASS;
        }, EventPriority.HIGH);

        Knot.Events.Entity.INTERACT_WITH_ENTITY_AT.register((player, entity, hand, location, result) -> {
            if (!(entity instanceof ArmorStand armorStand) || armorStand.isMarker() || player.isSpectator()) {
                return EventResult.PASS;
            }
            ItemStack itemStack = player.getItemInHand(hand);
            if (!(player instanceof ServerPlayer) || !(itemStack.getItem() instanceof WrenchItem)) {
                return EventResult.PASS;
            }

            if (isArmorStandEmpty(armorStand)) {
                armorStand.setShowArms(!armorStand.showArms());
                result.setValue(InteractionResult.SUCCESS);
                return EventResult.INTERRUPT_TRUE;
            }

            List<ItemStack> damagedItems = new ArrayList<>();
            for (EquipmentSlot slot : REPAIRABLE_ARMOR_STAND_SLOTS) {
                ItemStack equippedStack = armorStand.getItemBySlot(slot);
                if (!equippedStack.isEmpty() && equippedStack.isDamaged()) {
                    damagedItems.add(equippedStack);
                }
            }

            if (damagedItems.isEmpty()) {
                result.setValue(InteractionResult.SUCCESS);
                return EventResult.INTERRUPT_TRUE;
            }

            int wrenchAvailableDurability = itemStack.getMaxDamage() - itemStack.getDamageValue();
            int maxRepairPoints = wrenchAvailableDurability * 4;
            if (maxRepairPoints <= 0) {
                result.setValue(InteractionResult.PASS);
                return EventResult.INTERRUPT_TRUE;
            }

            int totalDamageAcrossItems = 0;
            for (ItemStack stack : damagedItems) {
                totalDamageAcrossItems += stack.getDamageValue();
            }

            int pointsToSpend = Math.min(totalDamageAcrossItems, maxRepairPoints);
            int totalRepaired = 0;

            while (pointsToSpend > 0 && !damagedItems.isEmpty()) {
                int itemCount = damagedItems.size();
                int budgetPerItem = (int) Math.ceil((double) pointsToSpend / itemCount);

                Iterator<ItemStack> iterator = damagedItems.iterator();
                while (iterator.hasNext()) {
                    ItemStack stack = iterator.next();
                    int currentItemDamage = stack.getDamageValue();
                    int amountToRepair = Math.min(Math.min(currentItemDamage, budgetPerItem), pointsToSpend);

                    if (amountToRepair > 0) {
                        stack.setDamageValue(currentItemDamage - amountToRepair);
                        pointsToSpend -= amountToRepair;
                        totalRepaired += amountToRepair;
                    }

                    if (!stack.isDamaged()) {
                        iterator.remove();
                    }

                    if (pointsToSpend == 0) break;
                }
            }

            if (totalRepaired > 0) {
                int costToWrench = (int) Math.ceil((double) totalRepaired / 4.0);
                itemStack.hurtAndBreak(costToWrench, player, hand.asEquipmentSlot());

                armorStand.level().playSound(null, armorStand.getX(), armorStand.getY(), armorStand.getZ(),
                        SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1.0F, 1.0F);

                if (armorStand.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            ParticleTypes.HAPPY_VILLAGER,
                            armorStand.getX(),
                            armorStand.getEyeY(),
                            armorStand.getZ(),
                            10, 0.5, 0.5, 0.5, 0.0
                    );
                }

                result.setValue(InteractionResult.SUCCESS);
                return EventResult.INTERRUPT_TRUE;
            }

            return EventResult.PASS;
        });

        Knot.Events.Menu.SMITHING_ASSEMBLE.register((recipe, input, result) -> {
            if (!result.isEmpty()) {
                ItemStack defaultStack = result.getItem().getDefaultInstance();

                if (result.has(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get())) {
                    ModeItemComponent defaultMode = defaultStack.get(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get());
                    if (defaultMode != null) {
                        result.update(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get(), defaultMode, current ->
                                new ModeItemComponent(
                                        current.modeType(),
                                        current.selectedMode(),
                                        defaultMode.availableModes()
                                )
                        );
                    }
                }

                if (result.has(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get())) {
                    ExperienceItemComponent defaultExp = defaultStack.get(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get());
                    if (defaultExp != null) {
                        result.update(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get(), defaultExp, current ->
                                new ExperienceItemComponent(
                                        current.experience(),
                                        defaultExp.capacity()
                                )
                        );
                    }
                }

                if (result.has(JobsPlusToolsDataComponentTypes.POTION_STORAGE_ITEM_COMPONENT.get())) {
                    PotionStorageItemComponent defaultPotion = defaultStack.get(JobsPlusToolsDataComponentTypes.POTION_STORAGE_ITEM_COMPONENT.get());
                    if (defaultPotion != null) {
                        result.update(JobsPlusToolsDataComponentTypes.POTION_STORAGE_ITEM_COMPONENT.get(), defaultPotion, current ->
                                new PotionStorageItemComponent(
                                        current.contents(),
                                        current.charges(),
                                        defaultPotion.capacity(),
                                        current.isLingering()
                                )
                        );
                    }
                }
            }
        });

        Knot.Events.Item.USE_ITEM_POST.register((level, player, hand, itemStack, result) -> {
            InteractionResult original = result.getValue();
            if (!original.consumesAction() && player instanceof ServerPlayer serverPlayer) {
                if (hand == InteractionHand.MAIN_HAND && itemStack.has(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get())) {
                    ModeItemComponent modeItemComponent = itemStack.get(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get());
                    if (modeItemComponent != null) {
                        if (serverPlayer.isCrouching()) {
                            if (modeItemComponent.switchMode(itemStack)) {
                                ModeItemComponent newModeItemComponent = itemStack.get(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get());
                                if (newModeItemComponent != null) {
                                    IModeType modeType = newModeItemComponent.getModeType();
                                    IMode selectedMode = modeType.getSelectedMode(newModeItemComponent);
                                    serverPlayer.sendSystemMessage(selectedMode.getName().withStyle(ChatFormatting.GREEN), true);
                                    result.setValue(InteractionResult.SUCCESS);
                                    return;
                                }
                            }
                        } else if (modeItemComponent.getModeType() instanceof BlockReplacerType blockReplacer) {
                            IMode selectedMode = blockReplacer.getSelectedMode(modeItemComponent);
                            BlockHitResult blockHitResult = BlockBreakerType.getBlockHitResult(player, level);
                            blockReplacer.replaceBlocks(selectedMode, serverPlayer, player.level(), blockHitResult.getBlockPos());
                        }
                    }
                }
                if (itemStack.has(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get())) {
                    ExperienceItemComponent experienceItemComponent = itemStack.get(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get());
                    if (experienceItemComponent != null) {
                        if (player.isCrouching()) {
                            int totalExperienceForNextLevel = serverPlayer.getXpNeededForNextLevel();
                            float progressToNextLevel = serverPlayer.experienceProgress;
                            int experienceNeededForNextLevel = Math.max(totalExperienceForNextLevel - Mth.floor(progressToNextLevel * totalExperienceForNextLevel), 1);
                            int experienceInJar = experienceItemComponent.experience();
                            int experienceToExtract = Math.min(experienceInJar, experienceNeededForNextLevel);
                            experienceItemComponent.extractExperience(itemStack, experienceToExtract);
                            serverPlayer.giveExperiencePoints(experienceToExtract);
                        } else {
                            int totalExperience = (int) (ExperienceHandler.getExperienceForLevel(serverPlayer.experienceLevel) + (serverPlayer.experienceProgress * serverPlayer.getXpNeededForNextLevel()));
                            int jarCapacity = experienceItemComponent.capacity();
                            int experienceInJar = experienceItemComponent.experience();
                            int spaceInJar = jarCapacity - experienceInJar;
                            int experienceToInsert = Math.min(totalExperience, spaceInJar);
                            experienceItemComponent.insertExperience(itemStack, experienceToInsert);
                            serverPlayer.giveExperiencePoints(-experienceToInsert);
                        }
                        result.setValue(InteractionResult.SUCCESS);
                    }
                }
            }
        });
    }

    private static boolean isArmorStandEmpty(ArmorStand armorStand) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (!armorStand.getItemBySlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static float getNewDestroySpeed(float original, BlockState blockState, Player player, Level level, Set<BlockPos> blocksToMine) {
        BlockHitResult blockHitResult = BlockBreakerType.getBlockHitResult(player, level);
        float targetHardness = blockState.getDestroySpeed(level, blockHitResult.getBlockPos());
        float totalHardness = blocksToMine.stream()
                .map(pos -> level.getBlockState(pos).getDestroySpeed(level, pos))
                .reduce(0.0f, Float::sum);

        if (totalHardness > 0) {
            return (original * targetHardness * 2.0f) / totalHardness;
        }
        return original;
    }
}
