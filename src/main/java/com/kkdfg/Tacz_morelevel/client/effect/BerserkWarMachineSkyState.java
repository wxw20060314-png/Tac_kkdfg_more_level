package com.kkdfg.Tacz_morelevel.client.effect;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Client-thread state shared by sky and fog rendering. */
final class BerserkWarMachineSkyState {
    private final Set<UUID> activeBosses = new HashSet<>();
    private float previousIntensity;
    private float intensity;

    void setActive(UUID bossId, boolean active) {
        if (active) {
            this.activeBosses.add(bossId);
        } else {
            this.activeBosses.remove(bossId);
        }
    }

    void tick() {
        this.previousIntensity = this.intensity;
        if (this.activeBosses.isEmpty()) {
            this.intensity = Math.max(0.0F, this.intensity - 0.025F);
        } else {
            this.intensity = Math.min(1.0F, this.intensity + 0.05F);
        }
    }

    float intensity(float partialTick) {
        float partial = Math.max(0.0F, Math.min(1.0F, partialTick));
        return this.previousIntensity + (this.intensity - this.previousIntensity) * partial;
    }

    void clear() {
        this.activeBosses.clear();
        this.previousIntensity = 0.0F;
        this.intensity = 0.0F;
    }
}
