package com.kkdfg.Tacz_morelevel.entity.ai;

import com.kkdfg.Tacz_morelevel.entity.custom.shoulder_cannon.GatlingShoulderCannonEntity;
import com.kkdfg.Tacz_morelevel.integration.tacz.GatlingShoulderCannonShoot;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** 宿主有交战目标时炮口朝向，看得见则每 tick 打一发，并保持转管。 */
public final class GatlingShoulderCannonShootGoal extends Goal {

    private final GatlingShoulderCannonEntity cannon;

    public GatlingShoulderCannonShootGoal(GatlingShoulderCannonEntity cannon) {
        this.cannon = cannon;
        this.setFlags(EnumSet.of(Flag.LOOK, Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        return this.resolve() != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.resolve() != null;
    }

    @Override
    public void stop() {
        this.cannon.setTarget(null);
        this.cannon.setSpinning(false);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity host = this.cannon.getHost();
        LivingEntity target = this.resolve();
        if (host == null || target == null) {
            this.cannon.setSpinning(false);
            return;
        }
        this.cannon.setTarget(target);
        MobGunPlayerLikeAimHelper.applyPlayerLikeView(this.cannon, target);
        this.cannon.yBodyRot = this.cannon.getYRot();
        boolean seen = GatlingShoulderCannonShoot.canSee(this.cannon, target);
        this.cannon.tickPlayerTargetLos(host, target, seen);
        this.cannon.setSpinning(seen);
        if (!seen) {
            return;
        }
        if (this.cannon.tickCount == 0
                || this.cannon.tickCount % GatlingShoulderCannonEntity.FIRE_INTERVAL_TICKS != 0) {
            return;
        }
        GatlingShoulderCannonShoot.tryFire(this.cannon, host);
    }

    private LivingEntity resolve() {
        LivingEntity host = this.cannon.getHost();
        if (host == null) {
            return null;
        }
        return GatlingShoulderCannonShoot.resolveTarget(this.cannon, host);
    }
}
