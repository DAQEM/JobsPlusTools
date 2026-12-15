package com.daqem.jobsplustools.entity;

import com.daqem.jobsplustools.item.FishingRodItem;
import com.daqem.jobsplustools.player.JobsPlusToolsPlayer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class JobsPlusToolsFishingHook extends FishingHook {

    /**
     * Synced, as the client moves the bobber itself and has to know whether it floats in lava.
     */
    private static final EntityDataAccessor<Boolean> DATA_CAN_FISH_IN_LAVA = SynchedEntityData.defineId(JobsPlusToolsFishingHook.class, EntityDataSerializers.BOOLEAN);

    public JobsPlusToolsFishingHook(Player player, Level level, int luck, int lure, boolean canFishInLava, int hookIndex, int totalHooks) {
        super(JobsPlusToolsEntityTypes.FISHING_HOOK.get(), level, luck, lure);
        this.setOwner(player);
        this.getEntityData().set(DATA_CAN_FISH_IN_LAVA, canFishInLava);

        float playerPitch = player.getXRot();
        float playerYaw = player.getYRot();

        if (totalHooks > 1) {
            float spreadWidth = (totalHooks - 1) * 15.0F;

            float startAngle = -spreadWidth / 2.0F;

            float yawOffset = startAngle + (hookIndex * 15.0F);

            playerYaw += yawOffset;
        }

        float yawCos = Mth.cos(-playerYaw * (float) (Math.PI / 180.0) - (float) Math.PI);
        float yawSin = Mth.sin(-playerYaw * (float) (Math.PI / 180.0) - (float) Math.PI);

        float pitchCos = -Mth.cos(-playerPitch * (float) (Math.PI / 180.0));
        float pitchSin = Mth.sin(-playerPitch * (float) (Math.PI / 180.0));

        double spawnX = player.getX() - yawSin * 0.3;
        double spawnY = player.getEyeY();
        double spawnZ = player.getZ() - yawCos * 0.3;

        this.moveTo(spawnX, spawnY, spawnZ, playerYaw, playerPitch);

        Vec3 velocity = new Vec3(-yawSin, Math.clamp(-(pitchSin / pitchCos), -5.0F, 5.0F), -yawCos);
        double vectorLength = velocity.length();

        velocity = velocity.multiply(
                0.6 / vectorLength + this.random.triangle(0.5, 0.0103365),
                0.6 / vectorLength + this.random.triangle(0.5, 0.0103365),
                0.6 / vectorLength + this.random.triangle(0.5, 0.0103365)
        );

        this.setDeltaMovement(velocity);

        this.setYRot((float)(Mth.atan2(velocity.x, velocity.z) * 180.0F / (float)Math.PI));
        this.setXRot((float)(Mth.atan2(velocity.y, velocity.horizontalDistance()) * 180.0F / (float)Math.PI));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    public JobsPlusToolsFishingHook(EntityType<JobsPlusToolsFishingHook> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CAN_FISH_IN_LAVA, false);
    }

    public void jobsplustools$updateOwnerInfo(@Nullable FishingHook fishingHook) {
        JobsPlusToolsPlayer player = this.getJobsPlusToolsPlayerOwner();
        if (player != null) {
            if (fishingHook != null) {
                player.jobsplustools$addFishingHook(this);
                if (this.level().isClientSide()) {
                    // The client shows the cast model of the rod while Player#fishing is set
                    this.getPlayerOwner().fishing = this;
                }
            }
        }
    }

    private void removeFromOwner() {
        JobsPlusToolsPlayer player = this.getJobsPlusToolsPlayerOwner();
        if (player != null) {
            player.jobsplustools$removeFishingHook(this);
            Player owner = this.getPlayerOwner();
            if (owner.fishing == this) {
                List<JobsPlusToolsFishingHook> remainingHooks = player.jobsplustools$getFishingHooks();
                owner.fishing = remainingHooks.isEmpty() ? null : remainingHooks.getLast();
            }
        }
    }

    @Override
    public void onClientRemoval() {
        this.removeFromOwner();
    }

    @Override
    public void remove(@NotNull RemovalReason removalReason) {
        this.removeFromOwner();
        super.remove(removalReason);
    }

    public boolean canFishInLava() {
        return this.getEntityData().get(DATA_CAN_FISH_IN_LAVA);
    }

    @Override
    public boolean fireImmune() {
        return this.canFishInLava() || super.fireImmune();
    }

    @Nullable
    public JobsPlusToolsPlayer getJobsPlusToolsPlayerOwner() {
        return this.getOwner() instanceof JobsPlusToolsPlayer player ? player : null;
    }


    public boolean jobsplustools$shouldStopFishing(Player player) {
        if (!player.isRemoved() && player.isAlive()) {
            ItemStack itemStack = player.getMainHandItem();
            ItemStack itemStack2 = player.getOffhandItem();
            boolean bl = itemStack.getItem() instanceof FishingRodItem;
            boolean bl2 = itemStack2.getItem() instanceof FishingRodItem;
            if ((bl || bl2) && this.distanceToSqr(player) <= (double) 1024.0F) {
                return false;
            }
        }

        this.discard();
        return true;
    }
}
