package com.kkdfg.Tacz_morelevel.integration.tacz;

import com.kkdfg.Tacz_morelevel.entity.ai.MobGunPlayerLikeAimHelper;
import com.kkdfg.Tacz_morelevel.entity.custom.shoulder_cannon.AbstractShoulderCannonEntity;
import com.mojang.logging.LogUtils;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.GunProperties;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.config.common.AmmoConfig;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.sound.SoundManager;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/** 加特林肩炮：借用传说加特林的枪数据，有目标才打；不改子弹数值。 */
public final class GatlingShoulderCannonShoot {

    public static final ResourceLocation MINIGUN_GUN_ID =
            ResourceLocation.fromNamespaceAndPath("tacz", "minigun_legendary");

    /** 枪口在眼睛沿视线前方的距离。 */
    public static final double MUZZLE_FORWARD = 0.7D;

    private static final Logger LOGGER = LogUtils.getLogger();

    private GatlingShoulderCannonShoot() {}

    @Nullable
    public static LivingEntity resolveTarget(AbstractShoulderCannonEntity cannon, LivingEntity host) {
        if (host == null || !host.isAlive()) {
            return null;
        }
        if (host instanceof Player player) {
            LivingEntity attacked = player.getLastHurtMob();
            LivingEntity attacker = player.getLastHurtByMob();
            boolean attackedOk = cannon.isValidCombatTarget(host, attacked);
            boolean attackerOk = cannon.isValidCombatTarget(host, attacker);
            if (attackedOk && attackerOk) {
                return player.getLastHurtMobTimestamp() >= player.getLastHurtByMobTimestamp()
                        ? attacked
                        : attacker;
            }
            if (attackedOk) {
                return attacked;
            }
            if (attackerOk) {
                return attacker;
            }
            return null;
        }
        if (host instanceof Mob mob) {
            LivingEntity hate = mob.getTarget();
            return cannon.isValidCombatTarget(host, hate) ? hate : null;
        }
        LivingEntity lastBy = host.getLastHurtByMob();
        return cannon.isValidCombatTarget(host, lastBy) ? lastBy : null;
    }

    public static boolean canSee(AbstractShoulderCannonEntity cannon, LivingEntity target) {
        return MobGunPlayerLikeAimHelper.hasCombatLineOfSight(cannon, target);
    }

    public static void tryFire(AbstractShoulderCannonEntity cannon, LivingEntity host) {
        if (cannon.level().isClientSide() || host == null || !host.isAlive()) {
            return;
        }
        LivingEntity target = resolveTarget(cannon, host);
        if (target == null || !canSee(cannon, target)) {
            return;
        }
        try {
            fireOnce(cannon, host, target);
        } catch (RuntimeException ex) {
            LOGGER.error("Gatling shoulder cannon failed to fire", ex);
        }
    }

    private static void fireOnce(
            AbstractShoulderCannonEntity cannon, LivingEntity host, LivingEntity target) {
        Level level = cannon.level();
        Optional<CommonGunIndex> indexOpt = TimelessAPI.getCommonGunIndex(MINIGUN_GUN_ID);
        if (indexOpt.isEmpty()) {
            return;
        }
        GunData gunData = indexOpt.get().getGunData();
        if (gunData == null) {
            return;
        }
        BulletData bulletData = gunData.getBulletData();
        ResourceLocation ammoId = gunData.getAmmoId();
        if (bulletData == null || ammoId == null) {
            return;
        }
        MobGunPlayerLikeAimHelper.applyPlayerLikeView(cannon, target);
        cannon.yBodyRot = cannon.getYRot();
        Vec3 from = cannon.getEyePosition();
        Vec3 dir = cannon.getLookAngle();
        if (dir.lengthSqr() < 1.0E-8D) {
            return;
        }
        dir = dir.normalize();
        EntityKineticBullet bullet =
                cannon.createShoulderBullet(host, MINIGUN_GUN_ID, gunData, bulletData);
        if (bullet == null) {
            return;
        }
        double x = from.x + dir.x * 0.35D;
        double y = from.y + dir.y * 0.35D;
        double z = from.z + dir.z * 0.35D;
        bullet.setPos(x, y, z);
        float cachedSpeed =
                IGunOperator.fromLivingEntity(cannon)
                        .getCacheProperty()
                        .getCache(GunProperties.AMMO_SPEED);
        float shootSpeed =
                net.minecraft.util.Mth.clamp(
                        (float) (cachedSpeed * AmmoConfig.GLOBAL_BULLET_SPEED_MODIFIER.get()) / 20.0F,
                        0.0F,
                        Float.MAX_VALUE);
        bullet.shoot(dir.x, dir.y, dir.z, shootSpeed, 0.35F);
        if (!level.addFreshEntity(bullet)) {
            return;
        }
        Vec3 muzzle = from.add(dir.scale(MUZZLE_FORWARD));
        spawnMuzzleSmoke(level, muzzle, dir);
        SoundManager.sendSoundToNearby(
                cannon,
                64,
                MINIGUN_GUN_ID,
                DefaultAssets.DEFAULT_GUN_DISPLAY_ID,
                SoundManager.SHOOT_3P_SOUND,
                0.8F,
                0.9F + cannon.getRandom().nextFloat() * 0.125F);
    }

    /** 枪口那一点的烟雾，沿视线往前飘。 */
    private static void spawnMuzzleSmoke(Level level, Vec3 muzzle, Vec3 dir) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        server.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                muzzle.x,
                muzzle.y,
                muzzle.z,
                2,
                dir.x * 0.02D,
                dir.y * 0.02D,
                dir.z * 0.02D,
                0.01D);
    }
}
