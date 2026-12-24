package com.kkdfg.Tacz_morelevel.entity.ai;

import com.kkdfg.Tacz_morelevel.event.PenetrableGunSkillEvents;
import com.tacz.guns.api.GunProperties;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * 穿透枪射击 Goal：主手在 {@link PenetrableGunSkillEvents#GUNS} 里时，
 * {@link #hasGunLineOfSight} 用 {@link PenetrableGunSkillEvents#pierceCost} 判断能否打到目标。
 * 其它枪仍走原来的看见判定。
 */
public class MobGunPenetrableFireGoal<T extends Mob & RangedAttackMob> extends MobGunRangedFireGoal<T> {

    private static final double FOOT_AIM_Y_OFFSET = 0.1D;

    public MobGunPenetrableFireGoal(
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
        super(
                mob,
                attackRadius,
                meleeLinearFracOfRadius,
                attackIntervalMin,
                seeTimeToShoot,
                sight,
                tapFireRhythm,
                extraCanUse,
                aimK,
                aimD);
    }

    @Override
    protected boolean hasGunLineOfSight(LivingEntity target) {
        ItemStack stack = this.mob().getMainHandItem();
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null || !PenetrableGunSkillEvents.contains(gun.getGunId(stack))) {
            return super.hasGunLineOfSight(target);
        }
        return canPenetrateTarget(this.mob(), target, readPierce(this.mob(), stack, gun));
    }

    private static boolean canPenetrateTarget(LivingEntity shooter, LivingEntity target, int pierce) {
        if (shooter.level() != target.level()) {
            return false;
        }
        Vec3 start = shooter.getEyePosition(1.0F);
        if (PenetrableGunSkillEvents.canPenetrateLine(
                shooter.level(), start, target.getEyePosition(1.0F), pierce)) {
            return true;
        }
        Vec3 body = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        if (PenetrableGunSkillEvents.canPenetrateLine(shooter.level(), start, body, pierce)) {
            return true;
        }
        Vec3 foot =
                new Vec3(
                        target.getX(),
                        target.getBoundingBox().minY + FOOT_AIM_Y_OFFSET,
                        target.getZ());
        return PenetrableGunSkillEvents.canPenetrateLine(shooter.level(), start, foot, pierce);
    }

    private static int readPierce(LivingEntity shooter, ItemStack stack, IGun gun) {
        AttachmentCacheProperty cache = IGunOperator.fromLivingEntity(shooter).getCacheProperty();
        if (cache != null) {
            Integer cached = cache.getCache(GunProperties.PIERCE);
            if (cached != null) {
                return Math.max(cached, 1);
            }
        }
        return TimelessAPI.getCommonGunIndex(gun.getGunId(stack))
                .map(index -> pierceFromGunData(index.getGunData()))
                .orElse(1);
    }

    private static int pierceFromGunData(GunData gunData) {
        if (gunData == null) {
            return 1;
        }
        BulletData bullet = gunData.getBulletData();
        if (bullet == null) {
            return 1;
        }
        return Math.max(bullet.getPierce(), 1);
    }
}
