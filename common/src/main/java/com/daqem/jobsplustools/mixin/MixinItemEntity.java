package com.daqem.jobsplustools.mixin;

import com.daqem.jobsplustools.entity.FireProtectedItemEntity;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEntity.class)
public abstract class MixinItemEntity extends Entity implements FireProtectedItemEntity {

    @Unique
    private int jobsplustools$fireProtectionTicks;

    private MixinItemEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void jobsplustools$protectFromFire(int ticks) {
        this.jobsplustools$fireProtectionTicks = ticks;
    }

    @ModifyReturnValue(method = "fireImmune", at = @At("RETURN"))
    private boolean jobsplustools$fireImmune(boolean original) {
        return original || this.tickCount < this.jobsplustools$fireProtectionTicks;
    }
}
