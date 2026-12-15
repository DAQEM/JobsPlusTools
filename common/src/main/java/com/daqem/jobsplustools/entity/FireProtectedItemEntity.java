package com.daqem.jobsplustools.entity;

public interface FireProtectedItemEntity {

    /**
     * Makes the item entity immune to fire and lava for its first {@code ticks} ticks.
     */
    void jobsplustools$protectFromFire(int ticks);
}
