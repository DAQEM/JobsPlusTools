package com.daqem.jobsplustools.item.component;

import com.daqem.jobsplustools.JobsPlusTools;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * Extra data of an item stack, such as the selected mode of a tool. Minecraft 1.20.1 has no data components, so the
 * data is in the tag of the stack, under the id of the component.
 * <p>
 * An item can have a default value. A stack without the tag, or with an invalid one, has the default value of its item,
 * and a stack that is set to the default value has no tag.
 */
public final class ItemComponentType<T> {

    private final String key;
    private final Codec<T> codec;
    private final Map<Item, T> defaultValues = new IdentityHashMap<>();

    public ItemComponentType(String id, Codec<T> codec) {
        this.key = JobsPlusTools.API.getId(id).toString();
        this.codec = codec;
    }

    /**
     * Sets the default value of an item. Must be called before any stack of the item is used.
     *
     * @return The item, for chaining.
     */
    public <I extends Item> I withDefault(@NotNull I item, @NotNull T defaultValue) {
        this.defaultValues.put(item, defaultValue);
        return item;
    }

    @Nullable
    public T getDefault(@NotNull Item item) {
        return this.defaultValues.get(item);
    }

    @Nullable
    public T get(@NotNull ItemStack itemStack) {
        CompoundTag tag = itemStack.getTag();
        if (tag != null && tag.contains(this.key)) {
            Optional<T> value = this.codec.parse(NbtOps.INSTANCE, tag.get(this.key)).result();
            if (value.isPresent()) {
                return value.get();
            }
        }
        return this.getDefault(itemStack.getItem());
    }

    public boolean has(@NotNull ItemStack itemStack) {
        return this.get(itemStack) != null;
    }

    @NotNull
    public T getOrDefault(@NotNull ItemStack itemStack, @NotNull T fallback) {
        T value = this.get(itemStack);
        return value != null ? value : fallback;
    }

    public void set(@NotNull ItemStack itemStack, @NotNull T value) {
        if (value.equals(this.getDefault(itemStack.getItem()))) {
            itemStack.removeTagKey(this.key);
            return;
        }
        this.codec.encodeStart(NbtOps.INSTANCE, value)
                .resultOrPartial(error -> JobsPlusTools.API.LOGGER.error("Could not save {} of {}: {}", this.key, itemStack, error))
                .ifPresent(tag -> itemStack.addTagElement(this.key, tag));
    }

    public void update(@NotNull ItemStack itemStack, @NotNull T fallback, @NotNull UnaryOperator<T> operator) {
        this.set(itemStack, operator.apply(this.getOrDefault(itemStack, fallback)));
    }
}
