package com.kkdfg.Tacz_morelevel.event;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.tacz.guns.api.event.server.AmmoHitBlockEvent;
import com.tacz.guns.config.common.AmmoConfig;
import com.tacz.guns.config.util.AmmoBlockConfigRead;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.network.message.ServerMessageBulletHitBlock;
import com.tacz.guns.util.EntityUtil;
import com.tacz.guns.util.TacHitResult;
import com.tacz.guns.util.block.BlockRayTrace;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 可穿透枪：子弹穿墙。名单见 {@link #GUNS}，当前为 {@code tacz:fn_evolys_legendary} 与 {@code tacz:m107_legendary}。
 *
 * <p>撞墙时取消原生销毁，再扫本 tick 碰撞点到 {@code position + deltaMovement} 的后半段。
 * 挡弹方块按 {@link #pierceCost}（{@code 2.5 × √硬度}）扣穿透；TaCZ 原生穿透方块不扣。
 * {@code DestroyGlass} 开启且玻璃可被打碎时不扣穿透。剩余穿透按小数记账。
 * 每成功穿过一块挡弹方块，伤害再减 {@code f / round(穿透 × 1.2)} 的基础伤害。
 *
 * <p>穿过去的格子用双 bool 看碰撞进出，进出各放一次与 TaCZ 相同的击中特效，间距至少
 * {@link #MIN_EFFECT_DISTANCE} 格。停弹那一面仍走原生 {@code onHitBlock}。
 */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PenetrableGunSkillEvents {

    private static final Logger LOGGER = LogManager.getLogger();
    public static final Set<ResourceLocation> GUNS =
            Set.of(
                    ResourceLocation.fromNamespaceAndPath("tacz", "fn_evolys_legendary"),
                    ResourceLocation.fromNamespaceAndPath("tacz", "m107_legendary"));
    private static final String TAG_PAID_BLOCK = "TaczMoreLevelPenetrableGunWallPos";
    private static final String TAG_LAST_EFFECT = "TaczMoreLevelPenetrableGunLastEffect";
    private static final String TAG_PIERCE_LEFT = "TaczMoreLevelPenetrableGunPierceLeft";
    private static final String TAG_PIERCE_INT = "TaczMoreLevelPenetrableGunPierceInt";
    private static final String TAG_WALL_F = "TaczMoreLevelPenetrableGunWallF";
    private static final String TAG_DAMAGE_DIVISOR = "TaczMoreLevelPenetrableGunDamageDivisor";
    private static final String TAG_SHOT_MULT = "TaczMoreLevelPenetrableGunShotMult";
    private static final float PIERCE_COST_FACTOR = 2.5F;
    private static final float DAMAGE_PIERCE_FACTOR = 1.2F;
    private static final float PIERCE_EPSILON = 1.0E-4F;
    private static final double MIN_ADVANCE = 1.0E-3D;
    private static final double EFFECT_STEP = 0.05D;
    private static final double MIN_EFFECT_DISTANCE = 0.8D;
    private static final int MAX_SCAN_STEPS = 64;
    private static final int MAX_EFFECT_STEPS = 4096;
    private static final ThreadLocal<Boolean> REENTRANT = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private static Field pierceField;
    private static Field shotDamageMultiplierField;
    private static Field igniteEntityField;
    private static Field igniteBlockField;
    private static Method onHitEntityMethod;
    private static Method onHitBlockMethod;
    private static Method projectileOnHitBlockMethod;
    private static Method sendBulletHitBlockEffectMethod;

    static {
        try {
            pierceField = EntityKineticBullet.class.getDeclaredField("pierce");
            pierceField.setAccessible(true);
            shotDamageMultiplierField =
                    EntityKineticBullet.class.getDeclaredField("shotDamageMultiplier");
            shotDamageMultiplierField.setAccessible(true);
            igniteEntityField = EntityKineticBullet.class.getDeclaredField("igniteEntity");
            igniteEntityField.setAccessible(true);
            igniteBlockField = EntityKineticBullet.class.getDeclaredField("igniteBlock");
            igniteBlockField.setAccessible(true);
            onHitEntityMethod =
                    EntityKineticBullet.class.getDeclaredMethod(
                            "onHitEntity", TacHitResult.class, Vec3.class, Vec3.class);
            onHitEntityMethod.setAccessible(true);
            onHitBlockMethod =
                    EntityKineticBullet.class.getDeclaredMethod(
                            "onHitBlock", BlockHitResult.class, Vec3.class, Vec3.class);
            onHitBlockMethod.setAccessible(true);
            projectileOnHitBlockMethod =
                    Projectile.class.getDeclaredMethod("onHitBlock", BlockHitResult.class);
            projectileOnHitBlockMethod.setAccessible(true);
            sendBulletHitBlockEffectMethod =
                    EntityKineticBullet.class.getDeclaredMethod(
                            "sendBulletHitBlockEffect",
                            ServerLevel.class,
                            ServerMessageBulletHitBlock.class,
                            Vec3.class,
                            net.minecraft.world.entity.Entity.class);
            sendBulletHitBlockEffectMethod.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            LOGGER.warn(
                    "[{}] TaCZ EntityKineticBullet pierce/hit methods not found; penetrable gun wall pierce will not apply.",
                    Tacz_MoreLevel.MOD_ID,
                    e);
            pierceField = null;
            shotDamageMultiplierField = null;
            onHitEntityMethod = null;
            onHitBlockMethod = null;
            projectileOnHitBlockMethod = null;
            sendBulletHitBlockEffectMethod = null;
        }
    }

    private PenetrableGunSkillEvents() {}

    @SubscribeEvent
    public static void onBulletJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()
                || pierceField == null
                || !(event.getEntity() instanceof EntityKineticBullet bullet)
                || bullet.getGunId() == null
                || !GUNS.contains(bullet.getGunId())) {
            return;
        }
        lockDamageState(bullet);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onAmmoHitBlock(AmmoHitBlockEvent event) {
        if (Boolean.TRUE.equals(REENTRANT.get())
                || event.isCanceled()
                || pierceField == null
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        EntityKineticBullet bullet = event.getAmmo();
        if (bullet == null
                || bullet.isRemoved()
                || bullet.getGunId() == null
                || !GUNS.contains(bullet.getGunId())) {
            return;
        }

        BlockHitResult hit = event.getHitResult();
        BlockPos hitPos = hit.getBlockPos();
        BlockState state = event.getState();
        boolean alreadyPaid = isPaidBlock(bullet, hitPos);
        float cost = alreadyPaid ? 0.0F : pierceCost(level, state, hitPos);
        float pierce = remainingPierce(bullet);
        if (pierce < 0.0F) {
            return;
        }
        if (cost > pierce + PIERCE_EPSILON) {
            return;
        }
        if (cost > 0.0F) {
            pierce -= cost;
            if (!setRemainingPierce(bullet, pierce)) {
                return;
            }
        }
        if (pierce <= PIERCE_EPSILON) {
            clearPaidBlock(bullet);
            return;
        }
        if (cost > 0.0F && !applyWallDamage(bullet, Math.round(cost))) {
            event.setCanceled(true);
            return;
        }

        destroyGlassIfNeeded(level, bullet, state, hitPos);
        markPaidBlock(bullet, hitPos);
        event.setCanceled(true);

        Vec3 tickStart = bullet.position();
        Vec3 tickEnd = tickStart.add(bullet.getDeltaMovement());
        Vec3 effectEnd = scanRemaining(level, bullet, hit, tickEnd);
        boolean stoppedOnBlock = bullet.isRemoved() && effectEnd != null;
        Vec3 scanEnd = effectEnd != null ? effectEnd : tickEnd;
        scanHitEffects(level, bullet, tickStart, scanEnd, stoppedOnBlock ? scanEnd : null);
    }

    /**
     * 挡弹方块费用：{@code 2.5 × √硬度} 四舍五入。空气、TaCZ 原生穿透方块、以及
     * {@code DestroyGlass} 可打碎的玻璃返回 0。硬度小于 0 的方块（基岩）视为穿不过。
     */
    public static int pierceCost(Level level, BlockState state, BlockPos pos) {
        if (state.isAir() || isNativePassthrough(state) || canDestroyGlass(level, state, pos)) {
            return 0;
        }
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0F) {
            return Integer.MAX_VALUE;
        }
        if (hardness == 0.0F) {
            return 0;
        }
        return Math.round(PIERCE_COST_FACTOR * (float) Math.sqrt(hardness));
    }

    public static boolean contains(ResourceLocation gunId) {
        return gunId != null && GUNS.contains(gunId);
    }

    /**
     * 射击用：眼到 {@code end} 沿途 {@link #pierceCost} 合计小于 {@code pierce} 则可穿过。
     * 扣到 0 会停在那一块上，所以合计必须严格小于穿透次数。
     */
    public static boolean canPenetrateLine(Level level, Vec3 start, Vec3 end, int pierce) {
        if (level == null || start == null || end == null || pierce <= 0) {
            return false;
        }
        if (start.distanceToSqr(end) < 1.0E-8D) {
            return true;
        }
        float[] spent = {0.0F};
        BlockHitResult hit =
                BlockGetter.traverseBlocks(
                        start,
                        end,
                        level,
                        (lvl, pos) -> {
                            BlockState state = lvl.getBlockState(pos);
                            float cost = pierceCost(level, state, pos);
                            if (cost <= 0.0F) {
                                return null;
                            }
                            BlockHitResult shapeHit =
                                    lvl.clipWithInteractionOverride(
                                            start, end, pos, state.getCollisionShape(lvl, pos), state);
                            if (shapeHit == null) {
                                return null;
                            }
                            spent[0] += cost;
                            if (spent[0] + PIERCE_EPSILON >= pierce) {
                                return shapeHit;
                            }
                            return null;
                        },
                        ignored -> null);
        return hit == null && spent[0] + PIERCE_EPSILON < pierce;
    }

    /** @return 停弹命中点；扫完本 tick 后半段则返回 {@code null} */
    private static Vec3 scanRemaining(
            ServerLevel level, EntityKineticBullet bullet, BlockHitResult firstHit, Vec3 tickEnd) {
        Vec3 cursor = exitPoint(level, firstHit, bullet.getDeltaMovement());
        for (int step = 0; step < MAX_SCAN_STEPS; step++) {
            if (bullet.isRemoved()) {
                return cursor;
            }
            if (cursor.distanceToSqr(tickEnd) <= MIN_ADVANCE * MIN_ADVANCE) {
                clearPaidBlock(bullet);
                return null;
            }

            BlockHitResult blockHit = rayTrace(level, bullet, cursor, tickEnd);
            Vec3 clipEnd =
                    blockHit.getType() == HitResult.Type.MISS ? tickEnd : blockHit.getLocation();
            if (blockHit.getType() != HitResult.Type.MISS) {
                BlockPos pos = blockHit.getBlockPos();
                BlockState state = level.getBlockState(pos);
                float pierce = remainingPierce(bullet);
                boolean alreadyPaid = isPaidBlock(bullet, pos);
                float cost = alreadyPaid ? 0.0F : pierceCost(level, state, pos);
                if (pierce < 0.0F || cost > pierce + PIERCE_EPSILON) {
                    if (!hitEntitiesOnSegment(bullet, cursor, clipEnd)) {
                        return clipEnd;
                    }
                    stopOnBlock(bullet, blockHit, cursor, clipEnd);
                    return blockHit.getLocation();
                }
                if (cost > 0.0F) {
                    pierce -= cost;
                    if (!setRemainingPierce(bullet, pierce)) {
                        if (!hitEntitiesOnSegment(bullet, cursor, clipEnd)) {
                            return clipEnd;
                        }
                        stopOnBlock(bullet, blockHit, cursor, clipEnd);
                        return blockHit.getLocation();
                    }
                }
                destroyGlassIfNeeded(level, bullet, state, pos);
                markPaidBlock(bullet, pos);
                if (pierce <= PIERCE_EPSILON) {
                    if (!hitEntitiesOnSegment(bullet, cursor, clipEnd)) {
                        return clipEnd;
                    }
                    stopOnBlock(bullet, blockHit, cursor, clipEnd);
                    return blockHit.getLocation();
                }
                if (cost > 0.0F && !applyWallDamage(bullet, Math.round(cost))) {
                    return cursor;
                }
            }
            if (!hitEntitiesOnSegment(bullet, cursor, clipEnd)) {
                return clipEnd;
            }
            if (blockHit.getType() == HitResult.Type.MISS) {
                clearPaidBlock(bullet);
                return null;
            }
            cursor = exitPoint(level, blockHit, bullet.getDeltaMovement());
        }
        bullet.discard();
        return cursor;
    }

    /**
     * 双 bool：上次采样、当前采样是否在挡弹碰撞里。false→true 为进入，true→false 为离开。
     * 真实停弹的那一面由原生 onHitBlock 播放，跳过重复特效。
     */
    private static void scanHitEffects(
            ServerLevel level,
            EntityKineticBullet bullet,
            Vec3 start,
            Vec3 end,
            Vec3 stopHit) {
        Vec3 delta = end.subtract(start);
        double length = delta.length();
        if (length < MIN_ADVANCE) {
            return;
        }
        Vec3 dir = delta.scale(1.0D / length);
        boolean lastColliding = isBlocking(level, start);
        Vec3 lastPoint = start;
        int steps = Math.min(MAX_EFFECT_STEPS, Math.max(1, (int) Math.ceil(length / EFFECT_STEP)));
        for (int i = 1; i <= steps; i++) {
            double traveled = Math.min(length, i * EFFECT_STEP);
            Vec3 point = i == steps ? end : start.add(dir.scale(traveled));
            boolean colliding = isBlocking(level, point);
            if (colliding != lastColliding) {
                boolean entering = colliding;
                if (!(stopHit != null
                        && entering
                        && point.distanceToSqr(stopHit) <= MIN_EFFECT_DISTANCE * MIN_EFFECT_DISTANCE)) {
                    emitHitEffect(level, bullet, lastPoint, point, entering);
                }
            }
            lastColliding = colliding;
            lastPoint = point;
        }
    }

    private static void emitHitEffect(
            ServerLevel level,
            EntityKineticBullet bullet,
            Vec3 from,
            Vec3 to,
            boolean entering) {
        Vec3 hitVec = entering ? to : from;
        if (!canEmitEffect(bullet, hitVec)) {
            return;
        }
        BlockPos blockPos = BlockPos.containing(entering ? to : from);
        BlockState state = level.getBlockState(blockPos);
        if (state.isAir() || isNativePassthrough(state) || canDestroyGlass(level, state, blockPos)) {
            BlockPos fallback = BlockPos.containing(entering ? from : to);
            BlockState fallbackState = level.getBlockState(fallback);
            if (fallbackState.isAir()
                    || isNativePassthrough(fallbackState)
                    || canDestroyGlass(level, fallbackState, fallback)) {
                return;
            }
            blockPos = fallback;
        }
        Direction face = faceDirection(from, to, entering);
        BlockHitResult hit = new BlockHitResult(hitVec, face, blockPos, false);
        applyHitEffectsWithoutDiscard(level, bullet, hit);
        rememberEffect(bullet, hitVec);
    }

    private static boolean canEmitEffect(EntityKineticBullet bullet, Vec3 hitVec) {
        CompoundTag data = bullet.getPersistentData();
        if (!data.contains(TAG_LAST_EFFECT)) {
            return true;
        }
        CompoundTag last = data.getCompound(TAG_LAST_EFFECT);
        Vec3 lastVec = new Vec3(last.getDouble("X"), last.getDouble("Y"), last.getDouble("Z"));
        return lastVec.distanceToSqr(hitVec) >= MIN_EFFECT_DISTANCE * MIN_EFFECT_DISTANCE;
    }

    private static void rememberEffect(EntityKineticBullet bullet, Vec3 hitVec) {
        CompoundTag last = new CompoundTag();
        last.putDouble("X", hitVec.x);
        last.putDouble("Y", hitVec.y);
        last.putDouble("Z", hitVec.z);
        bullet.getPersistentData().put(TAG_LAST_EFFECT, last);
    }

    private static Direction faceDirection(Vec3 from, Vec3 to, boolean entering) {
        Vec3 outward = entering ? from.subtract(to) : to.subtract(from);
        if (outward.lengthSqr() < 1.0E-12D) {
            return Direction.UP;
        }
        return Direction.getNearest(outward.x, outward.y, outward.z);
    }

    private static void applyHitEffectsWithoutDiscard(
            ServerLevel level, EntityKineticBullet bullet, BlockHitResult hit) {
        Vec3 hitVec = hit.getLocation();
        BlockPos pos = hit.getBlockPos();
        try {
            if (projectileOnHitBlockMethod != null) {
                projectileOnHitBlockMethod.invoke(bullet, hit);
            }
            boolean igniteEntity =
                    igniteEntityField != null && igniteEntityField.getBoolean(bullet);
            boolean igniteBlock = igniteBlockField != null && igniteBlockField.getBoolean(bullet);
            if (sendBulletHitBlockEffectMethod != null) {
                ServerMessageBulletHitBlock message =
                        new ServerMessageBulletHitBlock(
                                hitVec,
                                hit.getDirection(),
                                pos,
                                bullet.getAmmoId().toString(),
                                bullet.getGunId().toString(),
                                bullet.getGunDisplayId().toString(),
                                igniteEntity);
                sendBulletHitBlockEffectMethod.invoke(
                        null, level, message, hitVec, bullet.getOwner());
            }
            if (igniteBlock) {
                level.sendParticles(ParticleTypes.LAVA, hitVec.x, hitVec.y, hitVec.z, 1, 0, 0, 0, 0);
            }
            if (igniteBlock && AmmoConfig.IGNITE_BLOCK.get()) {
                BlockPos offsetPos = pos.relative(hit.getDirection());
                if (BaseFireBlock.canBePlacedAt(level, offsetPos, hit.getDirection())) {
                    BlockState fireState = BaseFireBlock.getState(level, offsetPos);
                    level.setBlock(offsetPos, fireState, Block.UPDATE_ALL_IMMEDIATE);
                    level.sendParticles(
                            ParticleTypes.LAVA,
                            hitVec.x - 1.0D + bullet.getRandom().nextDouble() * 2.0D,
                            hitVec.y,
                            hitVec.z - 1.0D + bullet.getRandom().nextDouble() * 2.0D,
                            4,
                            0,
                            0,
                            0,
                            0);
                }
            }
        } catch (ReflectiveOperationException e) {
            LOGGER.warn(
                    "[{}] Penetrable gun could not apply block hit effects",
                    Tacz_MoreLevel.MOD_ID,
                    e);
        }
    }

    private static boolean isBlocking(Level level, Vec3 point) {
        BlockPos pos = BlockPos.containing(point);
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || isNativePassthrough(state) || canDestroyGlass(level, state, pos)) {
            return false;
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        if (shape.isEmpty()) {
            return false;
        }
        return insideShape(shape, pos, point);
    }

    /** @return false if the bullet was discarded after an entity hit */
    private static boolean hitEntitiesOnSegment(EntityKineticBullet bullet, Vec3 start, Vec3 end) {
        float pierce = remainingPierce(bullet);
        if (pierce < 0.0F) {
            return false;
        }
        List<EntityKineticBullet.EntityResult> hits;
        if (pierce <= 1.0F + PIERCE_EPSILON) {
            EntityKineticBullet.EntityResult closest = EntityUtil.findEntityOnPath(bullet, start, end);
            hits = closest == null ? List.of() : List.of(closest);
        } else {
            hits = new ArrayList<>(EntityUtil.findEntitiesOnPath(bullet, start, end));
            hits.sort(Comparator.comparingDouble(result -> result.getHitPos().distanceToSqr(start)));
        }
        for (EntityKineticBullet.EntityResult result : hits) {
            invokeOnHitEntity(bullet, result, start, end);
            pierce = remainingPierce(bullet) - 1.0F;
            if (!setRemainingPierce(bullet, pierce) || pierce < 1.0F - PIERCE_EPSILON) {
                bullet.discard();
                return false;
            }
        }
        return !bullet.isRemoved();
    }

    private static void stopOnBlock(
            EntityKineticBullet bullet, BlockHitResult hit, Vec3 start, Vec3 end) {
        clearPaidBlock(bullet);
        if (onHitBlockMethod == null) {
            bullet.discard();
            return;
        }
        REENTRANT.set(Boolean.TRUE);
        try {
            onHitBlockMethod.invoke(bullet, hit, start, end);
        } catch (ReflectiveOperationException e) {
            LOGGER.warn(
                    "[{}] Penetrable gun wall pierce could not invoke onHitBlock",
                    Tacz_MoreLevel.MOD_ID,
                    e);
            bullet.discard();
        } finally {
            REENTRANT.set(Boolean.FALSE);
        }
    }

    private static void invokeOnHitEntity(
            EntityKineticBullet bullet, EntityKineticBullet.EntityResult result, Vec3 start, Vec3 end) {
        if (onHitEntityMethod == null) {
            return;
        }
        try {
            onHitEntityMethod.invoke(bullet, new TacHitResult(result), start, end);
        } catch (ReflectiveOperationException e) {
            LOGGER.warn(
                    "[{}] Penetrable gun wall pierce could not invoke onHitEntity",
                    Tacz_MoreLevel.MOD_ID,
                    e);
        }
    }

    private static BlockHitResult rayTrace(
            Level level, EntityKineticBullet bullet, Vec3 start, Vec3 end) {
        return BlockRayTrace.rayTraceBlocks(
                level,
                new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, bullet));
    }

    private static Vec3 exitPoint(Level level, BlockHitResult hit, Vec3 movement) {
        Vec3 dir = movement.normalize();
        if (dir.lengthSqr() < 1.0E-12D) {
            return hit.getLocation();
        }
        BlockPos pos = hit.getBlockPos();
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        Vec3 point = hit.getLocation().add(dir.scale(MIN_ADVANCE));
        if (shape.isEmpty()) {
            return point;
        }
        for (int i = 0; i < 256; i++) {
            if (!insideShape(shape, pos, point)) {
                return point;
            }
            point = point.add(dir.scale(MIN_ADVANCE));
        }
        return point;
    }

    private static boolean insideShape(VoxelShape shape, BlockPos pos, Vec3 point) {
        for (AABB box : shape.toAabbs()) {
            if (box.move(pos).inflate(1.0E-6D).contains(point)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isNativePassthrough(BlockState state) {
        return state.is(ModBlocks.BULLET_IGNORE_BLOCKS) || AmmoBlockConfigRead.canPassThrough(state);
    }

    private static boolean canDestroyGlass(Level level, BlockState state, BlockPos pos) {
        if (!AmmoConfig.DESTROY_GLASS.get()) {
            return false;
        }
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0F || hardness > AmmoConfig.DESTROY_BLOCK_HARDNESS_THRESHOLD.get()) {
            return false;
        }
        return AmmoBlockConfigRead.canDestroy(state);
    }

    private static void destroyGlassIfNeeded(
            Level level, EntityKineticBullet bullet, BlockState state, BlockPos pos) {
        if (canDestroyGlass(level, state, pos) && !level.getBlockState(pos).isAir()) {
            level.destroyBlock(pos, false, bullet.getOwner());
        }
    }

    private static int getPierce(EntityKineticBullet bullet) {
        try {
            return pierceField.getInt(bullet);
        } catch (IllegalAccessException e) {
            LOGGER.warn("[{}] Could not read bullet pierce", Tacz_MoreLevel.MOD_ID, e);
            return -1;
        }
    }

    private static boolean setPierce(EntityKineticBullet bullet, int pierce) {
        try {
            pierceField.setInt(bullet, pierce);
            return true;
        } catch (IllegalAccessException e) {
            LOGGER.warn("[{}] Could not write bullet pierce", Tacz_MoreLevel.MOD_ID, e);
            return false;
        }
    }

    private static float remainingPierce(EntityKineticBullet bullet) {
        CompoundTag data = bullet.getPersistentData();
        int pierce = getPierce(bullet);
        if (pierce < 0) {
            return -1.0F;
        }
        if (!data.contains(TAG_PIERCE_LEFT)) {
            data.putFloat(TAG_PIERCE_LEFT, pierce);
            data.putInt(TAG_PIERCE_INT, pierce);
            return pierce;
        }
        float left = data.getFloat(TAG_PIERCE_LEFT);
        int lastInt = data.contains(TAG_PIERCE_INT) ? data.getInt(TAG_PIERCE_INT) : pierce;
        if (pierce < lastInt) {
            left -= lastInt - pierce;
            data.putFloat(TAG_PIERCE_LEFT, Math.max(left, 0.0F));
        }
        data.putInt(TAG_PIERCE_INT, pierce);
        return Math.max(left, 0.0F);
    }

    private static boolean setRemainingPierce(EntityKineticBullet bullet, float pierce) {
        float left = Math.max(pierce, 0.0F);
        CompoundTag data = bullet.getPersistentData();
        data.putFloat(TAG_PIERCE_LEFT, left);
        int asInt = left <= PIERCE_EPSILON ? 0 : Math.max(1, (int) Math.ceil(left - PIERCE_EPSILON));
        data.putInt(TAG_PIERCE_INT, asInt);
        return setPierce(bullet, asInt);
    }

    private static void lockDamageState(EntityKineticBullet bullet) {
        CompoundTag data = bullet.getPersistentData();
        if (data.contains(TAG_DAMAGE_DIVISOR)) {
            return;
        }
        int pierce = getPierce(bullet);
        if (pierce < 1) {
            pierce = 1;
        }
        data.putInt(TAG_DAMAGE_DIVISOR, Math.max(1, Math.round(pierce * DAMAGE_PIERCE_FACTOR)));
        data.putFloat(TAG_SHOT_MULT, getShotDamageMultiplier(bullet));
        data.putInt(TAG_WALL_F, 0);
    }

    /** @return false if damage is gone and the bullet was discarded */
    private static boolean applyWallDamage(EntityKineticBullet bullet, int cost) {
        if (cost <= 0 || bullet.isRemoved()) {
            return !bullet.isRemoved();
        }
        lockDamageState(bullet);
        CompoundTag data = bullet.getPersistentData();
        int spent = data.getInt(TAG_WALL_F) + cost;
        data.putInt(TAG_WALL_F, spent);
        int divisor = Math.max(1, data.getInt(TAG_DAMAGE_DIVISOR));
        float factor = 1.0F - (float) spent / (float) divisor;
        float initial = data.getFloat(TAG_SHOT_MULT);
        bullet.setShotDamageMultiplier(initial * Math.max(factor, 0.0F));
        if (factor <= PIERCE_EPSILON) {
            bullet.discard();
            return false;
        }
        return true;
    }

    private static float getShotDamageMultiplier(EntityKineticBullet bullet) {
        if (shotDamageMultiplierField == null) {
            return 1.0F;
        }
        try {
            return shotDamageMultiplierField.getFloat(bullet);
        } catch (IllegalAccessException e) {
            LOGGER.warn("[{}] Could not read bullet shotDamageMultiplier", Tacz_MoreLevel.MOD_ID, e);
            return 1.0F;
        }
    }

    private static boolean isPaidBlock(EntityKineticBullet bullet, BlockPos pos) {
        return bullet.getPersistentData().contains(TAG_PAID_BLOCK)
                && bullet.getPersistentData().getLong(TAG_PAID_BLOCK) == pos.asLong();
    }

    private static void markPaidBlock(EntityKineticBullet bullet, BlockPos pos) {
        bullet.getPersistentData().putLong(TAG_PAID_BLOCK, pos.asLong());
    }

    private static void clearPaidBlock(EntityKineticBullet bullet) {
        bullet.getPersistentData().remove(TAG_PAID_BLOCK);
    }
}
