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
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Resolve wall entries and TaCZ entity hits along the remaining tick trajectory. */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PenetrableGunSkillEvents {

    private static final Logger LOGGER = LogManager.getLogger();
    public static final Set<ResourceLocation> GUNS =
            Set.of(
                    ResourceLocation.fromNamespaceAndPath("tacz", "fn_evolys_legendary"),
                    ResourceLocation.fromNamespaceAndPath("tacz", "m107_legendary"));
    private static final String TAG_PIERCE_LEFT = "TaczMoreLevelPenetrableGunPierceLeft";
    private static final String TAG_PIERCE_INT = "TaczMoreLevelPenetrableGunPierceInt";
    private static final String TAG_WALL_F = "TaczMoreLevelPenetrableGunWallF";
    private static final String TAG_DAMAGE_DIVISOR = "TaczMoreLevelPenetrableGunDamageDivisor";
    private static final String TAG_SHOT_MULT = "TaczMoreLevelPenetrableGunShotMult";
    private static final int PIERCE_COST = 2;
    private static final float DAMAGE_PIERCE_FACTOR = 1.2F;
    private static final float PIERCE_EPSILON = 1.0E-4F;
    private static final double EPSILON = 1.0E-7D;

    private static Field pierceField;
    private static Field shotDamageMultiplierField;
    private static Field igniteEntityField;
    private static Field igniteBlockField;
    private static Method onHitEntityMethod;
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
        if (event.isCanceled()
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

        BlockHitResult first = event.getHitResult();
        Vec3 start = bullet.position();
        Vec3 movement = bullet.getDeltaMovement();
        double length = movement.length();
        float pierce = remainingPierce(bullet);
        if (length <= EPSILON || pierce <= 0) {
            return;
        }
        lockDamageState(bullet);
        CompoundTag data = bullet.getPersistentData();
        int previousCost = data.getInt(TAG_WALL_F);
        int divisor = data.getInt(TAG_DAMAGE_DIVISOR);
        float initialMultiplier = data.getFloat(TAG_SHOT_MULT);
        Ray ray = new Ray(start, start.add(movement), movement.normalize(), length);
        Prediction path = traceBlocks(level, bullet, ray, pierce, previousCost, divisor);
        if (path.spans.isEmpty() && path.walls.isEmpty()) {
            return;
        }

        // TaCZ already tested the segment before the original impact.
        Vec3 from = first.getLocation();
        Vec3 to = path.limit;
        List<EntityKineticBullet.EntityResult> entities = new ArrayList<>();
        if (to.subtract(from).dot(ray.dir) > EPSILON) {
            entities.addAll(EntityUtil.findEntitiesOnPath(bullet, from, to));
            entities.sort(Comparator.comparingDouble(hit -> ray.distance(hit.getHitPos())));
        }
        Plan plan = resolve(ray, path.walls, entities, pierce, previousCost);
        event.setCanceled(true);
        execute(level, bullet, ray, path, plan, initialMultiplier, divisor);
    }

    /**
     * 挡弹方块费用：固定 {@link #PIERCE_COST}。空气、TaCZ 原生穿透方块、以及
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
        return PIERCE_COST;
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

    private record Ray(Vec3 start, Vec3 end, Vec3 dir, double length) {
        double distance(Vec3 point) {
            return point.subtract(start).dot(dir);
        }
    }

    // Distances can extend beyond this tick. Only entries in [0, length) consume pierce.
    private record Span(BlockHitResult entry, BlockHitResult exit, double begin, double finish) {}

    private record Wall(Span span, BlockState state, float pierceLeft, int cumulativeCost) {}

    private static final class Prediction {
        final List<Span> spans = new ArrayList<>();
        final List<Wall> walls = new ArrayList<>();
        Vec3 limit;

        Prediction(Vec3 end) {
            limit = end;
        }
    }

    private static Prediction traceBlocks(ServerLevel level, EntityKineticBullet bullet, Ray ray,
                                          float pierce, int previousCost, int divisor) {
        Prediction path = new Prediction(ray.end);
        ClipContext context = new ClipContext(ray.start, ray.end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, bullet);
        // Both clip origins must be outside the box, even when a tick starts or ends inside.
        Vec3 before = ray.start.subtract(ray.dir.scale(4));
        Vec3 after = ray.end.add(ray.dir.scale(4));
        // Include the two neighbouring faces when a tick splits a continuous wall exactly at a seam.
        Vec3 margin = ray.dir.scale(EPSILON * 2);
        BlockGetter.traverseBlocks(ray.start.subtract(margin), ray.end.add(margin), level, (world, cursor) -> {
            BlockState state = world.getBlockState(cursor);
            if (state.isAir() || isNativePassthrough(state)) {
                return null;
            }
            VoxelShape shape = context.getBlockShape(state, world, cursor);
            if (shape.isEmpty()) {
                return null;
            }
            BlockPos pos = cursor.immutable();
            Span earliest = null;
            boolean glass = canDestroyGlass(world, state, pos);
            for (AABB box : shape.toAabbs()) {
                List<AABB> single = List.of(box);
                BlockHitResult in = AABB.clip(single, before, after, pos);
                BlockHitResult out = AABB.clip(single, after, before, pos);
                if (in == null || out == null) {
                    continue;
                }
                double begin = ray.distance(in.getLocation());
                double finish = ray.distance(out.getLocation());
                if (finish <= begin + EPSILON || finish < -EPSILON || begin > ray.length + EPSILON) {
                    continue;
                }
                Span span = new Span(in, out, begin, finish);
                if (!glass) {
                    path.spans.add(span);
                }
                // A neighbouring box only touching the tick boundary can hide a face, never cost pierce.
                if (finish <= EPSILON || begin >= ray.length - EPSILON) {
                    continue;
                }
                if (earliest == null || begin < earliest.begin) {
                    earliest = span;
                }
            }
            // A shape already occupied at tick start has no new entry.
            if (earliest == null || earliest.begin < -EPSILON) {
                return null;
            }
            int cost = pierceCost(world, state, pos);
            Wall last = path.walls.isEmpty() ? null : path.walls.get(path.walls.size() - 1);
            float left = (last == null ? pierce : last.pierceLeft) - cost;
            int spent = last == null ? previousCost : last.cumulativeCost;
            // Unbreakable blocks use Integer.MAX_VALUE. Never add that sentinel to the prefix.
            if (left > PIERCE_EPSILON) {
                spent += cost;
            }
            if (spent >= divisor) {
                left = 0;
            }
            path.walls.add(new Wall(earliest, state, left, spent));
            if (left <= PIERCE_EPSILON) {
                path.limit = earliest.entry.getLocation();
                return earliest.entry;
            }
            return null;
        }, ignored -> null);
        path.spans.sort(Comparator.comparingDouble(Span::begin));
        return path;
    }

    private record Impact(Wall wall, EntityKineticBullet.EntityResult target, int cost, double distance) {}

    private record Plan(List<Impact> impacts, float remaining, int cumulativeCost) {}

    private static Plan resolve(Ray ray, List<Wall> walls, List<EntityKineticBullet.EntityResult> entities,
                                float pierce, int previousCost) {
        List<Impact> impacts = new ArrayList<>();
        int block = 0;
        int entity = 0;
        int spent = previousCost;
        float left = pierce;
        while (left > PIERCE_EPSILON && (block < walls.size() || entity < entities.size())) {
            double nextEntity = entity < entities.size()
                    ? ray.distance(entities.get(entity).getHitPos()) : Double.POSITIVE_INFINITY;
            if (block < walls.size() && walls.get(block).span.begin <= nextEntity + EPSILON) {
                Wall wall = walls.get(block++);
                left = wall.pierceLeft - entity;
                spent = wall.cumulativeCost;
                impacts.add(new Impact(wall, null, spent, wall.span.begin));
            } else {
                impacts.add(new Impact(null, entities.get(entity++), spent, nextEntity));
                left -= 1;
            }
        }
        return new Plan(impacts, left, spent);
    }

    private static void execute(ServerLevel level, EntityKineticBullet bullet, Ray ray, Prediction path,
                                Plan plan, float initialMultiplier, int divisor) {
        boolean stopped = plan.remaining <= PIERCE_EPSILON;
        double stop = stopped ? plan.impacts.get(plan.impacts.size() - 1).distance : ray.length;
        int appliedCost = bullet.getPersistentData().getInt(TAG_WALL_F);
        for (Impact impact : plan.impacts) {
            if (impact.wall != null) {
                BlockHitResult entry = impact.wall.span.entry;
                BlockPos pos = entry.getBlockPos();
                BlockState state = level.getBlockState(pos);
                if (state == impact.wall.state) {
                    state.onProjectileHit(level, state, entry, bullet);
                    destroyGlassIfNeeded(level, bullet, state, pos);
                }
            } else if (impact.target.getEntity().isAlive()) {
                if (appliedCost != impact.cost) {
                    bullet.setShotDamageMultiplier(initialMultiplier * (1.0F - (float) impact.cost / divisor));
                    appliedCost = impact.cost;
                }
                invokeOnHitEntity(bullet, impact.target, ray.start, path.limit);
            }
            if (bullet.isRemoved()) {
                stopped = true;
                stop = impact.distance;
                break;
            }
        }
        emitSurfaces(level, bullet, path.spans, stop, stopped);
        if (stopped) {
            if (!bullet.isRemoved()) {
                bullet.discard();
            }
            return;
        }
        if (appliedCost != plan.cumulativeCost) {
            bullet.setShotDamageMultiplier(initialMultiplier * (1.0F - (float) plan.cumulativeCost / divisor));
        }
        bullet.getPersistentData().putInt(TAG_WALL_F, plan.cumulativeCost);
        if (!setRemainingPierce(bullet, plan.remaining)) {
            bullet.discard();
        }
    }

    // Merge touching boxes for visuals only. Every entered block still has its own cost.
    private static void emitSurfaces(ServerLevel level, EntityKineticBullet bullet, List<Span> spans,
                                     double stop, boolean stopped) {
        Span outer = null;
        for (Span span : spans) {
            if (span.begin > stop + EPSILON) {
                break;
            }
            if (outer == null || span.begin > outer.finish + EPSILON) {
                if (outer != null && outer.finish > EPSILON) {
                    applyHitEffectsWithoutDiscard(level, bullet, outer.exit);
                }
                if (span.begin >= -EPSILON && (stopped || span.begin < stop - EPSILON)) {
                    applyHitEffectsWithoutDiscard(level, bullet, span.entry);
                }
            }
            if (outer == null || span.finish > outer.finish) {
                outer = span;
            }
        }
        if (outer != null && outer.finish > EPSILON && (outer.finish < stop - EPSILON
                || (!stopped && outer.finish <= stop + EPSILON))) {
            applyHitEffectsWithoutDiscard(level, bullet, outer.exit);
        }
    }

    private static void applyHitEffectsWithoutDiscard(
            ServerLevel level, EntityKineticBullet bullet, BlockHitResult hit) {
        Vec3 hitVec = hit.getLocation();
        BlockPos pos = hit.getBlockPos();
        try {
            Vec3 smoke = hitVec.add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.06D));
            level.sendParticles(ParticleTypes.SMOKE, smoke.x, smoke.y, smoke.z, 4, 0.04, 0.04, 0.04, 0.02);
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

}
