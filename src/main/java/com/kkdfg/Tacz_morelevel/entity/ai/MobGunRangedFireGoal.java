package com.kkdfg.Tacz_morelevel.entity.ai;

import com.kkdfg.Tacz_morelevel.entity.custom.BombBabyEntity;
import com.kkdfg.Tacz_morelevel.entity.custom.WarMachineCombat;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import java.util.EnumSet;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.RangedAttackMob;

/**
 * 通用枪械射击 Goal：仅占 {@link Flag#LOOK}；走位由 {@link MobGunRangedMoveGoal} 等负责。
 * <p>节奏：默认近战腰射可连发、中远距点射；{@code tapFireRhythm} 时近战也走点射间隔（难民）。
 * <p>通视记忆：上限 40，断视每拍 −4，视线翻转不清零。中远距开枪仍要攒够 {@code seeTimeToShoot}。
 * <p>有目标就每拍阻尼瞄准。头、身、脚都不通时仍朝眼睛转。看见与否只决定开枪。
 */
public class MobGunRangedFireGoal<T extends Mob & RangedAttackMob> extends Goal
        implements MobGunSoldierRangedGoal {

    /** 通视记忆上限。 */
    private static final int SEE_TIME_MAX = 40;
    /** 看不见时每拍减去的通视记忆。 */
    private static final int SEE_TIME_DECAY = 4;

    /** 二阶阻尼拉力。现有构造都传这个，具体兵种以后再接。 */
    public static final float DEFAULT_AIM_K = 0.45F;
    /** 二阶阻尼速度保留。同一次瞄准保持构造时传入的值。 */
    public static final float DEFAULT_AIM_D = 0.25F;

    private final T mob;
    private final float attackRadiusSqr;
    private final double meleeDistSq;
    private int attackIntervalMin;
    private final int seeTimeToShoot;
    private final GunCombatSight sight;
    private final boolean tapFireRhythm;
    @Nullable private final Predicate<T> extraCanUse;
    private final float aimK;
    private final float aimD;

    private int attackTime;
    private int seeTime;
    @Nullable private LivingEntity trackedTarget;
    /** Goal 私有的步进历史；每轮启动、停止或换目标时从实际朝向重新开始。 */
    private final MobGunPlayerLikeAimHelper.SteppedAimState aimState =
            new MobGunPlayerLikeAimHelper.SteppedAimState();

    public MobGunRangedFireGoal(
            T mob,
            float attackRadius,
            float meleeLinearFracOfRadius,
            int attackIntervalMin,
            int seeTimeToShoot) {
        this(
                mob,
                attackRadius,
                meleeLinearFracOfRadius,
                attackIntervalMin,
                seeTimeToShoot,
                GunCombatSight.COMBAT,
                false,
                null);
    }

    public MobGunRangedFireGoal(
            T mob,
            float attackRadius,
            float meleeLinearFracOfRadius,
            int attackIntervalMin,
            int seeTimeToShoot,
            GunCombatSight sight) {
        this(
                mob,
                attackRadius,
                meleeLinearFracOfRadius,
                attackIntervalMin,
                seeTimeToShoot,
                sight,
                false,
                null);
    }

    public MobGunRangedFireGoal(
            T mob,
            float attackRadius,
            float meleeLinearFracOfRadius,
            int attackIntervalMin,
            int seeTimeToShoot,
            GunCombatSight sight,
            float aimK,
            float aimD) {
        this(
                mob,
                attackRadius,
                meleeLinearFracOfRadius,
                attackIntervalMin,
                seeTimeToShoot,
                sight,
                false,
                null,
                aimK,
                aimD);
    }

    public MobGunRangedFireGoal(
            T mob,
            float attackRadius,
            float meleeLinearFracOfRadius,
            int attackIntervalMin,
            int seeTimeToShoot,
            GunCombatSight sight,
            boolean tapFireRhythm,
            float aimK,
            float aimD) {
        this(
                mob,
                attackRadius,
                meleeLinearFracOfRadius,
                attackIntervalMin,
                seeTimeToShoot,
                sight,
                tapFireRhythm,
                null,
                aimK,
                aimD);
    }

    public MobGunRangedFireGoal(
            T mob,
            float attackRadius,
            float meleeLinearFracOfRadius,
            int attackIntervalMin,
            int seeTimeToShoot,
            GunCombatSight sight,
            boolean tapFireRhythm) {
        this(
                mob,
                attackRadius,
                meleeLinearFracOfRadius,
                attackIntervalMin,
                seeTimeToShoot,
                sight,
                tapFireRhythm,
                null);
    }

    public MobGunRangedFireGoal(
            T mob,
            float attackRadius,
            float meleeLinearFracOfRadius,
            int attackIntervalMin,
            int seeTimeToShoot,
            GunCombatSight sight,
            boolean tapFireRhythm,
            @Nullable Predicate<T> extraCanUse) {
        this(
                mob,
                attackRadius,
                meleeLinearFracOfRadius,
                attackIntervalMin,
                seeTimeToShoot,
                sight,
                tapFireRhythm,
                extraCanUse,
                DEFAULT_AIM_K,
                DEFAULT_AIM_D);
    }

    public MobGunRangedFireGoal(
            T mob,
            float attackRadius,
            float meleeLinearFracOfRadius,
            int attackIntervalMin,
            int seeTimeToShoot,
            GunCombatSight sight,
            boolean tapFireRhythm,
            @Nullable Predicate<T> extraCanUse,
            float aimK,
            float aimD) {
        this.mob = mob;
        this.attackRadiusSqr = attackRadius * attackRadius;
        float f = Mth.clamp(meleeLinearFracOfRadius, 0.05F, 1.0F);
        double meleeR = attackRadius * f;
        this.meleeDistSq = meleeR * meleeR;
        this.attackIntervalMin = attackIntervalMin;
        this.seeTimeToShoot = seeTimeToShoot;
        this.sight = sight != null ? sight : GunCombatSight.COMBAT;
        this.tapFireRhythm = tapFireRhythm;
        this.extraCanUse = extraCanUse;
        this.aimK = aimK;
        this.aimD = aimD;
        this.setFlags(EnumSet.of(Flag.LOOK));
    }

    protected T mob() {
        return this.mob;
    }

    protected GunCombatSight sight() {
        return this.sight;
    }

    protected boolean hasGunLineOfSight(LivingEntity target) {
        if (this.sight == GunCombatSight.BLAST && this.mob instanceof BombBabyEntity baby) {
            return baby.hasBlastGunSight();
        }
        if (this.sight == GunCombatSight.WAR_STRICT && this.mob instanceof WarMachineCombat warMachine) {
            return warMachine.hasStrictGunSight();
        }
        return this.sight.hasLineOfSight(this.mob, target);
    }

    @Override
    public void setMinAttackInterval(int attackCooldown) {
        this.attackIntervalMin = attackCooldown;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive() || !IGun.mainHandHoldGun(this.mob)) {
            return false;
        }
        return this.extraCanUse == null || this.extraCanUse.test(this.mob);
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.resetAim();
        this.mob.setAggressive(true);
        this.attackTime = this.attackIntervalMin / 2;
        if (!this.mob.level().isClientSide()) {
            IGunOperator op = IGunOperator.fromLivingEntity(this.mob);
            op.initialData();
            op.draw(this.mob::getMainHandItem);
        }
    }

    @Override
    public void stop() {
        this.resetAim();
        this.attackTime = 0;
        this.mob.setAggressive(false);
        if (!this.mob.level().isClientSide()) {
            IGunOperator.fromLivingEntity(this.mob).aim(false);
        }
    }

    /** 进入、退出、失去目标时清掉看见记忆和阻尼速度。 */
    private void resetAim() {
        this.seeTime = 0;
        this.trackedTarget = null;
        this.aimState.reset();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            this.resetAim();
            return;
        }
        this.mob.setSprinting(false);
        double distSqr = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
        boolean hasLineOfSight = this.hasGunLineOfSight(target);
        if (this.trackedTarget != target) {
            this.seeTime = 0;
            this.aimState.reset();
            this.trackedTarget = target;
        }
        if (hasLineOfSight) {
            this.seeTime = Math.min(this.seeTime + 1, SEE_TIME_MAX);
        } else {
            this.seeTime = Math.max(this.seeTime - SEE_TIME_DECAY, 0);
        }
        MobGunPlayerLikeAimHelper.applySteppedPlayerLikeView(
                this.mob, target, this.aimState, this.aimK, this.aimD);
        if (this.mob.level().isClientSide()) {
            return;
        }
        IGunOperator op = IGunOperator.fromLivingEntity(this.mob);
        if (op.getSynReloadState().getStateType().isReloading()) {
            op.aim(false);
            return;
        }
        boolean inAttackRing = hasLineOfSight && distSqr <= (double) this.attackRadiusSqr;
        boolean meleeBand = inAttackRing && distSqr <= this.meleeDistSq;
        boolean midLongBand = inAttackRing && distSqr > this.meleeDistSq;
        if (midLongBand) {
            op.aim(true);
        } else {
            op.aim(false);
        }
        if (this.tapFireRhythm) {
            if (this.attackTime > 0) {
                --this.attackTime;
            }
        } else if (meleeBand) {
            this.attackTime = 0;
        } else if (this.attackTime > 0) {
            --this.attackTime;
        }
        boolean taczReady = op.getSynDrawCoolDown() == 0L && !op.getSynIsBolting();
        if (this.tapFireRhythm) {
            boolean meleeShotOk = meleeBand && this.attackTime == 0 && taczReady && this.seeTime >= 1;
            boolean midLongShotOk =
                    midLongBand
                            && this.attackTime == 0
                            && taczReady
                            && this.seeTime >= this.seeTimeToShoot;
            if (meleeShotOk || midLongShotOk) {
                this.mob.performRangedAttack(target, 1.0F);
                this.attackTime = this.attackIntervalMin;
            }
            return;
        }
        boolean meleeShotOk = meleeBand && taczReady && this.seeTime >= 1;
        boolean midLongShotOk =
                midLongBand && this.attackTime == 0 && taczReady && this.seeTime >= this.seeTimeToShoot;
        if (meleeShotOk) {
            this.mob.performRangedAttack(target, 1.0F);
        } else if (midLongShotOk) {
            this.mob.performRangedAttack(target, 1.0F);
            this.attackTime = this.attackIntervalMin;
        }
    }

}
