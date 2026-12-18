package com.daqem.jobsplustools.item.component;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The potion, custom effects, and custom color of a potion item, in the same format as in the tag of the item.
 */
public record PotionContents(CompoundTag tag) {

    public static final PotionContents EMPTY = new PotionContents(new CompoundTag());

    public static final Codec<PotionContents> CODEC = CompoundTag.CODEC.xmap(PotionContents::new, PotionContents::tag);

    private static final List<String> KEYS = List.of(PotionUtils.TAG_POTION, PotionUtils.TAG_CUSTOM_POTION_EFFECTS, PotionUtils.TAG_CUSTOM_POTION_COLOR);

    public static PotionContents of(@NotNull ItemStack itemStack) {
        CompoundTag itemTag = itemStack.getTag();
        if (itemTag == null) {
            return EMPTY;
        }
        CompoundTag tag = new CompoundTag();
        for (String key : KEYS) {
            Tag value = itemTag.get(key);
            if (value != null) {
                tag.put(key, value.copy());
            }
        }
        return new PotionContents(tag);
    }

    public void applyTo(@NotNull ItemStack itemStack) {
        itemStack.getOrCreateTag().merge(this.tag);
    }

    public List<MobEffectInstance> getAllEffects() {
        return PotionUtils.getAllEffects(this.tag);
    }

    public boolean hasEffects() {
        return !this.getAllEffects().isEmpty();
    }

    /**
     * @return The color of the potion, or the given color when it has no visible effects.
     */
    public int getColorOr(int defaultColor) {
        if (this.tag.contains(PotionUtils.TAG_CUSTOM_POTION_COLOR, Tag.TAG_ANY_NUMERIC)) {
            return this.tag.getInt(PotionUtils.TAG_CUSTOM_POTION_COLOR);
        }
        List<MobEffectInstance> effects = this.getAllEffects();
        return effects.stream().anyMatch(MobEffectInstance::isVisible) ? PotionUtils.getColor(effects) : defaultColor;
    }
}
