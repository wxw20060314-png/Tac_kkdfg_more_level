package com.kkdfg.Tacz_morelevel.entity.custom.shoulder_cannon;

import com.kkdfg.Tacz_morelevel.entity.ai.GatlingShoulderCannonShootGoal;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/** 加特林肩炮：朝向同判罚者；持续开火时循环 spin，不逐发重播。 */
public class GatlingShoulderCannonEntity extends AbstractShoulderCannonEntity implements GeoEntity {

    public static final int FIRE_INTERVAL_TICKS = 1;
    public static final int PLAYER_TARGET_LOS_TTL_TICKS = 200;

    private static final EntityDataAccessor<Boolean> DATA_SPINNING =
            SynchedEntityData.defineId(GatlingShoulderCannonEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private UUID losTrackedId;
    private long lastLosGameTime;

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation SPIN = RawAnimation.begin().thenLoop("spin");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public GatlingShoulderCannonEntity(EntityType<? extends GatlingShoulderCannonEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SPINNING, false);
    }

    public boolean isSpinning() {
        return this.entityData.get(DATA_SPINNING);
    }

    public void setSpinning(boolean spinning) {
        if (this.isSpinning() != spinning) {
            this.entityData.set(DATA_SPINNING, spinning);
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new GatlingShoulderCannonShootGoal(this));
        super.registerGoals();
    }

    /** 玩家目标连续看不见超过 {@link #PLAYER_TARGET_LOS_TTL_TICKS} 则清空 lastHurt。 */
    public void tickPlayerTargetLos(LivingEntity host, LivingEntity target, boolean seen) {
        if (!(host instanceof Player player) || target == null) {
            return;
        }
        long now = this.level().getGameTime();
        UUID id = target.getUUID();
        if (!id.equals(this.losTrackedId)) {
            this.losTrackedId = id;
            this.lastLosGameTime = now;
        }
        if (seen) {
            this.lastLosGameTime = now;
            return;
        }
        if (now - this.lastLosGameTime < PLAYER_TARGET_LOS_TTL_TICKS) {
            return;
        }
        if (player.getLastHurtMob() == target) {
            player.setLastHurtMob(null);
        }
        if (player.getLastHurtByMob() == target) {
            player.setLastHurtByMob(null);
        }
        this.losTrackedId = null;
        this.setTarget(null);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle", 0, state -> state.setAndContinue(IDLE)));
        controllers.add(
                new AnimationController<>(
                        this,
                        "spin",
                        0,
                        state -> this.isSpinning() ? state.setAndContinue(SPIN) : PlayState.STOP));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
