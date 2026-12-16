package com.daqem.jobsplustools.item;

import com.daqem.jobsplustools.JobsPlusTools;
import com.daqem.jobsplustools.item.component.JobsPlusToolsItemComponents;
import com.daqem.jobsplustools.item.component.PotionContents;
import com.daqem.jobsplustools.item.component.PotionStorageItemComponent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.jetbrains.annotations.NotNull;

public class WandItem extends DiggerItem {

    private final int maxCapacity;

    public WandItem(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(attackDamage, attackSpeed, tier, TagKey.create(Registries.BLOCK, JobsPlusTools.API.getId("mineable/wand")), properties);
        this.maxCapacity = getCapacityForTier(tier);
    }

    private int getCapacityForTier(Tier tier) {
        if (tier == Tiers.WOOD) return 3;
        if (tier == Tiers.STONE) return 9;
        if (tier == JobsPlusToolsTiers.COPPER) return 9;
        if (tier == Tiers.IRON) return 27;
        if (tier == Tiers.GOLD) return 27;
        if (tier == Tiers.DIAMOND) return 64;
        if (tier == Tiers.NETHERITE) return 128;
        return 3;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        Player player = context.getPlayer();

        if (player != null && player.isCrouching() && blockEntity instanceof BrewingStandBlockEntity brewingStand) {
            ItemStack stack = context.getItemInHand();
            boolean changed = false;
            
            for (int i = 0; i < 3; i++) {
                PotionStorageItemComponent component = JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.getOrDefault(stack, 
                    new PotionStorageItemComponent(PotionContents.EMPTY, 0, maxCapacity, false)
                );

                ItemStack potionStack = brewingStand.getItem(i);
                if (potionStack.isEmpty()) continue;

                boolean isSplash = potionStack.getItem() == Items.SPLASH_POTION || potionStack.getItem() == Items.POTION;
                boolean isLingering = potionStack.getItem() == Items.LINGERING_POTION;

                if (!isSplash && !isLingering) continue;

                PotionContents potionContents = PotionContents.of(potionStack);
                if (!potionContents.hasEffects()) continue;

                if (component.addPotion(stack, potionContents, isLingering) == InteractionResult.SUCCESS) {
                    potionStack.shrink(1);
                    brewingStand.setItem(i, potionStack);
                    changed = true;
                }
            }

            if (changed) {
                level.playSound(player, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
        }
        return super.useOn(context);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        
        if (player.isCrouching()) {
            return InteractionResultHolder.pass(stack);
        }

        PotionStorageItemComponent component = JobsPlusToolsItemComponents.POTION_STORAGE_ITEM_COMPONENT.get(stack);

        if (component != null && component.charges() > 0) {
            if (!level.isClientSide()) {
                ItemStack projectileStack = new ItemStack(component.isLingering() ? Items.LINGERING_POTION : Items.SPLASH_POTION);
                component.contents().applyTo(projectileStack);

                // The thrown item decides whether the potion splashes or lingers
                ThrownPotion thrownPotion = new ThrownPotion(level, player);
                thrownPotion.setItem(projectileStack);
                thrownPotion.shootFromRotation(player, player.getXRot(), player.getYRot(), -20.0F, 0.5F, 1.0F);
                level.addFreshEntity(thrownPotion);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));

            if (!player.getAbilities().instabuild) {
                if (component.consumeCharge(stack) == InteractionResult.CONSUME) {
                    player.setItemInHand(usedHand, stack);
                    stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(usedHand));
                }
            }

            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        return super.use(level, player, usedHand);
    }
}
