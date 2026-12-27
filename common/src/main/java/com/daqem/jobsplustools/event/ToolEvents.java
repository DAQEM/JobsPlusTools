package com.daqem.jobsplustools.event;

import com.daqem.knot.events.EventResult;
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
import com.google.common.collect.Iterables;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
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
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import com.daqem.knot.Knot;

public final class ToolEvents {
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
    };

    public static void registerEvents() {
        Knot.Events.Block.GET_DESTROY_SPEED.register((player, state, pos, stack, speed) -> {
            speed.setValue(adjustSpeed(speed.floatValue(), state, player, pos));
            return EventResult.PASS;
        });
        Knot.Events.Item.USE_ITEM_POST.register((level, player, hand, stack, result) ->
                result.setValue(useItem(result.getValue(), level, player, hand, stack)));
        Knot.Events.Item.SMITHING_ASSEMBLE.register((recipe, input, registries, result) -> updateComponents(result));
        Knot.Events.Entity.ARMOR_STAND_INTERACT.register((stand, player, location, hand, stack, result) -> {
            if (!(player instanceof ServerPlayer) || !(stack.getItem() instanceof WrenchItem)) return EventResult.PASS;
            result.setValue(useWrench(stand, player, hand, stack));
            return EventResult.INTERRUPT;
        });
    }

    private static float adjustSpeed(float original, BlockState blockState, Player player, BlockPos blockPos) {
        ItemStack itemStack = player.getMainHandItem();
        if (itemStack.isCorrectToolForDrops(blockState) && itemStack.has(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get())) {
            ModeItemComponent modeItemComponent = itemStack.get(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get());
            if (modeItemComponent == null) return original;
            IModeType modeType = modeItemComponent.getModeType();
            IMode selectedMode = modeType.getSelectedMode(modeItemComponent);
            Level level = player.level();
            if (modeType instanceof MultiBlockBreakerType multiBlockBreaker) {
                Set<BlockPos> blocksToMine = multiBlockBreaker.getBlocksToMine(selectedMode, player, level, blockPos);
                if (blocksToMine.size() > 1) {
                    return newSpeed(original, blockState, player, level, blocksToMine);
                }
            }
            if (modeType instanceof ConnectedBlockBreakerType connectedBlockBreaker) {
                if (selectedMode == ConnectedBlockBreakerModes.ON) {
                    Set<BlockPos> blocksToMine = connectedBlockBreaker.getBlocksToMine(selectedMode, player, level, blockPos);
                    if (blocksToMine.size() > 1) {
                        return newSpeed(original, blockState, player, level, blocksToMine);
                    }
                }
            }
        }
        return original;
    }

    private static float newSpeed(float original, BlockState blockState, Player player, Level level, Set<BlockPos> blocksToMine) {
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

    private static InteractionResultHolder<ItemStack> useItem(InteractionResultHolder<ItemStack> original, Level level, Player player, InteractionHand hand, ItemStack itemStack) {
        if (!original.getResult().consumesAction() && player instanceof ServerPlayer serverPlayer) {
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
                                return InteractionResultHolder.consume(itemStack);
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
                    return InteractionResultHolder.consume(itemStack);
                }
            }
        }
        return original;
    }

    private static void updateComponents(ItemStack result) {
        if (!result.isEmpty()) {
            ItemStack defaultStack = result.getItem().getDefaultInstance();

            // 1. Fix Modes (adds 5x5x5, etc.)
            if (result.has(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get())) {
                ModeItemComponent defaultMode = defaultStack.get(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get());
                if (defaultMode != null) {
                    result.update(JobsPlusToolsDataComponentTypes.MODE_ITEM_COMPONENT.get(), defaultMode, current ->
                            new ModeItemComponent(
                                    current.modeType(),
                                    current.selectedMode(),
                                    defaultMode.availableModes() // Use the new tier's available modes
                            )
                    );
                }
            }

            // 2. Fix Experience Jar Capacity (e.g. Diamond 10k -> Netherite 25k)
            if (result.has(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get())) {
                ExperienceItemComponent defaultExp = defaultStack.get(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get());
                if (defaultExp != null) {
                    result.update(JobsPlusToolsDataComponentTypes.EXPERIENCE_ITEM_COMPONENT.get(), defaultExp, current ->
                            new ExperienceItemComponent(
                                    current.experience(),
                                    defaultExp.capacity() // Use the new tier's capacity
                            )
                    );
                }
            }

            // 3. Fix Wand Potion Capacity
            if (result.has(JobsPlusToolsDataComponentTypes.POTION_STORAGE_ITEM_COMPONENT.get())) {
                PotionStorageItemComponent defaultPotion = defaultStack.get(JobsPlusToolsDataComponentTypes.POTION_STORAGE_ITEM_COMPONENT.get());
                if (defaultPotion != null) {
                    result.update(JobsPlusToolsDataComponentTypes.POTION_STORAGE_ITEM_COMPONENT.get(), defaultPotion, current ->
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

    private static InteractionResult useWrench(ArmorStand stand, Player player, InteractionHand hand, ItemStack itemStack) {
        if (Iterables.all(stand.getAllSlots(), ItemStack::isEmpty)) {
            stand.setShowArms(!stand.isShowArms());
            return InteractionResult.SUCCESS;
        } else {
            // 1. Identify all damaged items on the Armor Stand
            List<ItemStack> damagedItems = new ArrayList<>();
            for (EquipmentSlot slot : EQUIPMENT_SLOTS) {
                ItemStack equippedStack = stand.getItemBySlot(slot);
                if (!equippedStack.isEmpty() && equippedStack.isDamaged()) {
                    damagedItems.add(equippedStack);
                }
            }

            // If nothing needs repair, return SUCCESS to prevent swapping the Wrench with the item in hand
            if (damagedItems.isEmpty()) {
                return InteractionResult.SUCCESS;
            }

            // 2. Calculate available repair points based on Wrench durability
            int wrenchDamage = itemStack.getDamageValue();
            int wrenchMaxDamage = itemStack.getMaxDamage();
            int wrenchAvailableDurability = wrenchMaxDamage - wrenchDamage;

            // 1 Wrench Durability = 4 Repair Points
            int maxRepairPoints = wrenchAvailableDurability * 4;

            if (maxRepairPoints <= 0) {
                // Wrench is broken or has no durability left
                return InteractionResult.PASS;
            }

            // 3. Calculate the total repair needed across all items
            int totalDamageAcrossItems = 0;
            for (ItemStack stack : damagedItems) {
                totalDamageAcrossItems += stack.getDamageValue();
            }

            // The actual amount we will repair is limited by either the total damage needed
            // or the max repair points the wrench can provide.
            int pointsToSpend = Math.min(totalDamageAcrossItems, maxRepairPoints);
            int totalRepaired = 0;

            // 4. Distribute the points evenly
            // We loop until we have spent all our allocated points or repaired everything
            while (pointsToSpend > 0 && !damagedItems.isEmpty()) {
                // Determine the 'fair share' for this pass
                // We use ceil to ensure we don't get stuck with 1 point remainder not being assigned
                int itemCount = damagedItems.size();
                int budgetPerItem = (int) Math.ceil((double) pointsToSpend / itemCount);

                Iterator<ItemStack> iterator = damagedItems.iterator();
                while (iterator.hasNext()) {
                    ItemStack stack = iterator.next();
                    int currentItemDamage = stack.getDamageValue();

                    // Repair the item by the budget amount, but don't over-repair (exceeding 0 damage)
                    // and don't spend more than the global pointsToSpend
                    int amountToRepair = Math.min(currentItemDamage, budgetPerItem);
                    amountToRepair = Math.min(amountToRepair, pointsToSpend);

                    if (amountToRepair > 0) {
                        stack.setDamageValue(currentItemDamage - amountToRepair);
                        pointsToSpend -= amountToRepair;
                        totalRepaired += amountToRepair;
                    }

                    // If the item is fully repaired, remove it from the list
                    // so the remaining budget concentrates on the remaining items in the next loop
                    if (!stack.isDamaged()) {
                        iterator.remove();
                    }

                    // Break early if we ran out of points mid-loop
                    if (pointsToSpend == 0) break;
                }
            }

            // 5. Apply the cost to the Wrench and provide feedback
            if (totalRepaired > 0) {
                // Cost is 1 durability per 4 points repaired (rounded up)
                int costToWrench = (int) Math.ceil((double) totalRepaired / 4.0);

                itemStack.hurtAndBreak(costToWrench, player, LivingEntity.getSlotForHand(hand));

                // Play an anvil sound to indicate repair success
                stand.level().playSound(null, stand.getX(), stand.getY(), stand.getZ(),
                        SoundEvents.ANVIL_USE,
                        SoundSource.PLAYERS, 1.0F, 1.0F);

                // Spawn happy villager particles
                if (stand.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            ParticleTypes.HAPPY_VILLAGER,
                            stand.getX(),
                            stand.getEyeY(),
                            stand.getZ(),
                            10,
                            0.5,
                            0.5,
                            0.5,
                            0.0
                    );
                }

                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
