package com.kkdfg.Tacz_morelevel.entity.ai;

import com.kkdfg.Tacz_morelevel.api.TaczCrawlCapableMob;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 持枪战斗时的视角与 {@link net.minecraft.world.entity.player.Player} 对齐：
 * 提供即时瞄准和带自身移动补偿的步进瞄准；躯干随移动方向缓跟（受 {@link #MAX_HEAD_BODY_YAW_DEG}° 限制）。
 * 非交火时由实现 {@link com.kkdfg.Tacz_morelevel.api.PlayerLikeHeadBodyYawMob} 的实体每 tick 调用
 * {@link #tickHeadTurnBodyFollow} 保持同一限制。
 *
 * <p>交火瞄点：头（眼）→ 身中 → 脚，用 {@link SoldierGunPassthroughSight} 射线判定；
 * 索敌仍用眼对眼 {@link SoldierGunPassthroughSight#hasLineOfSight}。
 */
public final class MobGunPlayerLikeAimHelper {

    /** 头相对躯干的最大水平偏角（度）；躯干相对头同理。 */
    public static final float MAX_HEAD_BODY_YAW_DEG = 45.0F;
    /** 与原版 {@link net.minecraft.world.entity.LivingEntity#tickHeadTurn} 一致。 */
    private static final float BODY_FOLLOW_MOVE_FACTOR = 0.3F;
    /** 与原版 {@link net.minecraft.world.entity.LivingEntity#tickHeadTurn} 大角度跟进一致。 */
    private static final float BODY_CATCHUP_DEG_PER_TICK = 50.0F;
    private static final double MIN_MOVE_DELTA_SQ = 0.0025000002D;
    private static final double FOOT_AIM_Y_OFFSET = 0.1D;
    /** 肩炮只瞄准：拉力、速度保留。不加每拍抖动。 */
    public static final float FIXED_AIM_K = 0.9F;
    public static final float FIXED_AIM_D = 0.15F;
    /** 基础拉力每 tick 的抖动幅度。 */
    private static final float AIM_K_JITTER = 0.03F;
    /** 速度保留每 tick 的抖动幅度。 */
    private static final float AIM_D_JITTER = 0.02F;
    /** 剩余 yaw 大于此值时不转 pitch，并把 pitch 速度归零。 */
    private static final float PITCH_UNLOCK_YAW_DEG = 60.0F;
    /** 状态 3：头相对目标允许的水平夹角。超出则改朝这个边界靠。 */
    private static final float MOVE_AIM_YAW_LIMIT_DEG = 55.0F;

    /** 每个射击 Goal 持有自己的实例，不与肩炮、投掷或其他实体共享历史。 */
    public static final class SteppedAimState {
        private LivingEntity lastTarget;
        private Level lastLevel;
        private Vec3 lastAimPoint;
        private int lastTick = Integer.MIN_VALUE;
        private float yawError;
        private float pitchError;
        private float yawVelocity;
        private float pitchVelocity;

        public void reset() {
            lastTarget = null;
            lastLevel = null;
            lastAimPoint = null;
            lastTick = Integer.MIN_VALUE;
            yawError = 0.0F;
            pitchError = 0.0F;
            yawVelocity = 0.0F;
            pitchVelocity = 0.0F;
        }

        /** 上一拍记下的瞄点。没有时为空。 */
        public Vec3 storedAimPoint() {
            return this.lastAimPoint;
        }

        /** 丢掉预存瞄点，并清掉阻尼角速度。 */
        public void clearStoredAim() {
            this.lastAimPoint = null;
            this.yawError = 0.0F;
            this.pitchError = 0.0F;
            this.yawVelocity = 0.0F;
            this.pitchVelocity = 0.0F;
        }
    }


    private MobGunPlayerLikeAimHelper() {}

    /**
     * 交火可见点：优先眼，其次身中，再次脚；均不通则 empty。
     * 射击 Goal 的 LOS 应使用 {@link #hasCombatLineOfSight}，与瞄准同源。
     */
    public static Optional<Vec3> findAimPoint(LivingEntity shooter, LivingEntity target) {
        if (shooter == null || target == null || !target.isAlive()) {
            return Optional.empty();
        }
        if (shooter.level() != target.level()) {
            return Optional.empty();
        }
        Vec3 head = target.getEyePosition(1.0F);
        if (SoldierGunPassthroughSight.hasPassthroughLineFromEye(shooter, head)) {
            return Optional.of(head);
        }
        Vec3 body = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        if (SoldierGunPassthroughSight.hasPassthroughLineFromEye(shooter, body)) {
            return Optional.of(body);
        }
        Vec3 foot =
                new Vec3(
                        target.getX(),
                        target.getBoundingBox().minY + FOOT_AIM_Y_OFFSET,
                        target.getZ());
        if (SoldierGunPassthroughSight.hasPassthroughLineFromEye(shooter, foot)) {
            return Optional.of(foot);
        }
        return Optional.empty();
    }

    /** 交火是否看见（头/身/脚任一点通）。 */
    public static boolean hasCombatLineOfSight(LivingEntity shooter, LivingEntity target) {
        return findAimPoint(shooter, target).isPresent();
    }

    /**
     * 每 tick 调用：头/朝向对准目标可打点（无通点时仍朝眼睛转头）；躯干在
     * {@link #tickHeadTurnBodyFollow} 中按位移更新（避免早于 moveControl）。
     */
    public static void applyPlayerLikeView(LivingEntity shooter, LivingEntity target) {
        Vec3 aim = findAimPoint(shooter, target).orElseGet(() -> target.getEyePosition(1.0F));
        float aimYaw = computeYawToward(shooter, aim);
        float aimPitch = computePitchToward(shooter, aim);
        shooter.setYRot(aimYaw);
        shooter.setYHeadRot(aimYaw);
        shooter.setXRot(aimPitch);
        if (shooter instanceof TaczCrawlCapableMob crawl && crawl.isTaczCrawling()) {
            shooter.yBodyRot = aimYaw;
        }
    }

    /**
     * 只供接入步进模式的射击 Goal 调用；原来的两参数即时瞄准入口保持不变。
     * 先用上一瞄点重算参考角，再减去上次剩余误差以补偿自身位移。
     * 然后各轴 {@code velocity = velocity * aimD + error * aimK}，再加到当前角上。
     * Yaw、Pitch 速度分开记。同一目标变向时保留速度；换目标时清零。
     * 剩余 yaw 大于 60° 时不转 pitch，并把 pitch 速度归零。
     */
    public static void applySteppedPlayerLikeView(
            LivingEntity shooter, LivingEntity target, SteppedAimState state, float aimK, float aimD) {
        if (shooter == null || target == null || !target.isAlive() || shooter.level() != target.level()) {
            state.reset();
            return;
        }
        if (state.lastTarget != target) {
            state.yawVelocity = 0.0F;
            state.pitchVelocity = 0.0F;
        }
        Vec3 aim = findAimPoint(shooter, target).orElseGet(() -> target.getEyePosition(1.0F));
        applySteppedAim(shooter, aim, state, aimK, aimD);
        state.lastTarget = target;
    }

    /**
     * 阻尼转向给定世界坐标，并把该坐标记成下一拍回正用的预存点。
     * 不自己选头、身、脚。
     */
    public static void applySteppedAim(
            LivingEntity shooter, Vec3 aim, SteppedAimState state, float aimK, float aimD) {
        if (shooter == null || aim == null) {
            return;
        }
        int tick = shooter.tickCount;
        Level level = shooter.level();
        if (state.lastLevel == level && state.lastTick == tick) {
            return;
        }
        boolean hasHistory = state.lastAimPoint != null && state.lastLevel == level && state.lastTick == tick - 1;
        float targetYaw = computeYawToward(shooter, aim);
        float targetPitch = computePitchToward(shooter, aim);
        float yaw = shooter.yHeadRot;
        float pitch = shooter.getXRot();
        if (hasHistory) {
            Vec3 eye = shooter.getEyePosition(1.0F);
            double oldDx = state.lastAimPoint.x - eye.x;
            double oldDz = state.lastAimPoint.z - eye.z;
            double newDx = aim.x - eye.x;
            double newDz = aim.z - eye.z;
            if (oldDx * oldDx + oldDz * oldDz >= 1.0E-8D
                    && newDx * newDx + newDz * newDz >= 1.0E-8D) {
                float referenceYaw = computeYawToward(shooter, state.lastAimPoint);
                float compensatedYaw = referenceYaw - state.yawError;
                yaw += Mth.wrapDegrees(compensatedYaw - yaw);
            }
        }
        float actualK = aimK + shooter.getRandom().nextFloat() * (AIM_K_JITTER * 2.0F) - AIM_K_JITTER;
        float actualD = aimD + shooter.getRandom().nextFloat() * (AIM_D_JITTER * 2.0F) - AIM_D_JITTER;
        float yawError = Mth.wrapDegrees(targetYaw - yaw);
        state.yawVelocity = state.yawVelocity * actualD + yawError * actualK;
        yaw = Mth.wrapDegrees(yaw + state.yawVelocity);
        float remainingYaw = Mth.wrapDegrees(targetYaw - yaw);
        if (Math.abs(remainingYaw) > PITCH_UNLOCK_YAW_DEG) {
            state.pitchVelocity = 0.0F;
        } else {
            if (hasHistory) {
                pitch = Mth.clamp(
                        computePitchToward(shooter, state.lastAimPoint) - state.pitchError, -90.0F, 90.0F);
            }
            float pitchBefore = pitch;
            state.pitchVelocity = state.pitchVelocity * actualD + (targetPitch - pitch) * actualK;
            pitch = Mth.clamp(pitch + state.pitchVelocity, -90.0F, 90.0F);
            if (pitch != pitchBefore + state.pitchVelocity) {
                state.pitchVelocity = pitch - pitchBefore;
            }
        }
        shooter.setYHeadRot(yaw);
        shooter.setXRot(pitch);
        if (shooter instanceof TaczCrawlCapableMob crawl && crawl.isTaczCrawling()) {
            shooter.yBodyRot = yaw;
        }
        state.yawError = remainingYaw;
        state.pitchError = targetPitch - pitch;
        state.lastAimPoint = aim;
        state.lastLevel = level;
        state.lastTick = tick;
    }

    /**
     * 状态 3：头朝逻辑朝向每拍最多转 3 度。骑着生物时用直接坐骑的逻辑朝向，不再往下找。
     * 这一步离目标超过 {@link #MOVE_AIM_YAW_LIMIT_DEG} 时，改为朝该边界靠，仍最多 3 度。
     * pitch 每拍最多向 0 收 3 度。不写逻辑朝向。
     */
    public static void faceMovement(LivingEntity shooter, @Nullable LivingEntity target) {
        if (shooter == null) {
            return;
        }
        float logical = shooter.getYRot();
        if (shooter.getVehicle() instanceof LivingEntity mount) {
            logical = mount.getYRot();
        }
        float head = shooter.yHeadRot;
        float yawStep = Mth.clamp(Mth.wrapDegrees(logical - head), -3.0F, 3.0F);
        float yaw = Mth.wrapDegrees(head + yawStep);
        if (target != null && target.isAlive() && shooter.level() == target.level()) {
            float targetYaw = computeYawToward(shooter, target);
            float offset = Mth.wrapDegrees(yaw - targetYaw);
            if (offset > MOVE_AIM_YAW_LIMIT_DEG || offset < -MOVE_AIM_YAW_LIMIT_DEG) {
                float edge = Mth.wrapDegrees(
                        targetYaw + Mth.clamp(offset, -MOVE_AIM_YAW_LIMIT_DEG, MOVE_AIM_YAW_LIMIT_DEG));
                float edgeStep = Mth.clamp(Mth.wrapDegrees(edge - head), -3.0F, 3.0F);
                yaw = Mth.wrapDegrees(head + edgeStep);
            }
        }
        float pitch = shooter.getXRot() + Mth.clamp(0.0F - shooter.getXRot(), -3.0F, 3.0F);
        shooter.setYHeadRot(yaw);
        shooter.setXRot(Mth.clamp(pitch, -90.0F, 90.0F));
        if (shooter instanceof TaczCrawlCapableMob crawl && crawl.isTaczCrawling()) {
            shooter.yBodyRot = yaw;
        }
    }

    /**
     * 只转朝向，不补偿自身位移。Yaw、Pitch 都每拍阻尼；换目标时两轴速度清零。
     */
    public static void applyFixedAim(
            LivingEntity shooter, LivingEntity target, SteppedAimState state, float aimK, float aimD) {
        if (shooter == null || target == null || !target.isAlive() || shooter.level() != target.level()) {
            state.reset();
            return;
        }
        int tick = shooter.tickCount;
        Level level = shooter.level();
        if (state.lastLevel == level && state.lastTick == tick) {
            return;
        }
        if (state.lastTarget != target) {
            state.yawVelocity = 0.0F;
            state.pitchVelocity = 0.0F;
        }
        Vec3 aim = findAimPoint(shooter, target).orElseGet(() -> target.getEyePosition(1.0F));
        float targetYaw = computeYawToward(shooter, aim);
        float targetPitch = computePitchToward(shooter, aim);
        float yaw = shooter.getYRot();
        float pitch = shooter.getXRot();
        float yawError = Mth.wrapDegrees(targetYaw - yaw);
        state.yawVelocity = state.yawVelocity * aimD + yawError * aimK;
        yaw = Mth.wrapDegrees(yaw + state.yawVelocity);
        float pitchBefore = pitch;
        state.pitchVelocity = state.pitchVelocity * aimD + (targetPitch - pitch) * aimK;
        pitch = Mth.clamp(pitch + state.pitchVelocity, -90.0F, 90.0F);
        if (pitch != pitchBefore + state.pitchVelocity) {
            state.pitchVelocity = pitch - pitchBefore;
        }
        shooter.setYRot(yaw);
        shooter.setYHeadRot(yaw);
        shooter.setXRot(pitch);
        state.lastTarget = target;
        state.lastLevel = level;
        state.lastTick = tick;
    }

    /**
     * 在 {@link net.minecraft.world.entity.LivingEntity} 位移与 moveControl 之后调用：
     * 横移/追击时躯干朝移动方向缓跟，并 clamp 在 {@code headYaw ± MAX} 内。
     */
    public static void tickHeadTurnBodyFollow(LivingEntity entity, float headYaw) {
        if (entity instanceof TaczCrawlCapableMob crawl && crawl.isTaczCrawling()) {
            entity.yBodyRot = headYaw;
            return;
        }
        float moveYaw = computeMovementYaw(entity);
        if (!Float.isNaN(moveYaw)) {
            syncBodyYawTowardMovement(entity, headYaw, moveYaw);
        } else {
            syncBodyYawToHead(entity, headYaw);
        }
    }

    /**
     * 保证 {@code yBodyRot} 落在 {@code headYaw ± MAX} 内；已超出时每 tick 最多跟进
     * {@link #BODY_CATCHUP_DEG_PER_TICK}°，直到回到允许范围。
     */
    public static void syncBodyYawToHead(LivingEntity entity, float headYaw) {
        float offset = Mth.wrapDegrees(headYaw - entity.yBodyRot);
        if (offset > MAX_HEAD_BODY_YAW_DEG) {
            float targetBody = Mth.wrapDegrees(headYaw - MAX_HEAD_BODY_YAW_DEG);
            entity.yBodyRot = stepBodyYawToward(entity.yBodyRot, targetBody);
        } else if (offset < -MAX_HEAD_BODY_YAW_DEG) {
            float targetBody = Mth.wrapDegrees(headYaw + MAX_HEAD_BODY_YAW_DEG);
            entity.yBodyRot = stepBodyYawToward(entity.yBodyRot, targetBody);
        }
    }

    /**
     * 躯干朝 {@code moveYaw} 缓跟，但相对 {@code headYaw} 不超过 {@link #MAX_HEAD_BODY_YAW_DEG}。
     */
    public static void syncBodyYawTowardMovement(LivingEntity entity, float headYaw, float moveYaw) {
        float offset = Mth.clamp(Mth.wrapDegrees(moveYaw - headYaw), -MAX_HEAD_BODY_YAW_DEG, MAX_HEAD_BODY_YAW_DEG);
        float desiredBody = Mth.wrapDegrees(headYaw + offset);
        float delta = Mth.wrapDegrees(desiredBody - entity.yBodyRot);
        entity.yBodyRot = Mth.wrapDegrees(entity.yBodyRot + delta * BODY_FOLLOW_MOVE_FACTOR);
        syncBodyYawToHead(entity, headYaw);
    }

    /**
     * @return 本 tick 水平位移方向（度）；无显著位移时 {@link Float#NaN}
     */
    public static float computeMovementYaw(LivingEntity entity) {
        double dx = entity.getX() - entity.xo;
        double dz = entity.getZ() - entity.zo;
        if (dx * dx + dz * dz < MIN_MOVE_DELTA_SQ) {
            return Float.NaN;
        }
        float moveYaw = Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG - 90.0F));
        float diff = Math.abs(Mth.wrapDegrees(entity.getYRot() - moveYaw));
        if (diff > 95.0F && diff < 265.0F) {
            moveYaw = Mth.wrapDegrees(moveYaw - 180.0F);
        }
        return moveYaw;
    }

    private static float stepBodyYawToward(float current, float target) {
        float delta = Mth.wrapDegrees(target - current);
        if (Math.abs(delta) <= BODY_CATCHUP_DEG_PER_TICK) {
            return target;
        }
        return Mth.wrapDegrees(current + Math.signum(delta) * BODY_CATCHUP_DEG_PER_TICK);
    }

    public static float computeYawToward(LivingEntity shooter, LivingEntity target) {
        return computeYawToward(
                shooter, findAimPoint(shooter, target).orElseGet(() -> target.getEyePosition(1.0F)));
    }

    public static float computePitchToward(LivingEntity shooter, LivingEntity target) {
        return computePitchToward(
                shooter, findAimPoint(shooter, target).orElseGet(() -> target.getEyePosition(1.0F)));
    }

    public static float computeYawToward(LivingEntity shooter, Vec3 aim) {
        Vec3 eye = shooter.getEyePosition(1.0F);
        double dx = aim.x - eye.x;
        double dz = aim.z - eye.z;
        if (dx * dx + dz * dz < 1.0E-8D) {
            return shooter.getYRot();
        }
        return Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG - 90.0F));
    }

    public static float computePitchToward(LivingEntity shooter, Vec3 aim) {
        Vec3 eye = shooter.getEyePosition(1.0F);
        double dx = aim.x - eye.x;
        double dy = aim.y - eye.y;
        double dz = aim.z - eye.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        if (horiz < 1.0E-4D && Math.abs(dy) < 1.0E-4D) {
            return shooter.getXRot();
        }
        float xRot = (float) (-Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG);
        return Mth.clamp(Mth.wrapDegrees(xRot), -90.0F, 90.0F);
    }
}
