package com.kkdfg.Tacz_morelevel.entity.ai.war_machine;

import com.kkdfg.Tacz_morelevel.entity.custom.BerserkWarMachineEntity;
import com.kkdfg.Tacz_morelevel.entity.custom.shoulder_cannon.AbstractShoulderCannonEntity;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 狂化战争机器自己补目标：没有目标时，每 7 刻在以自身为中心的 30×30×4 碰撞箱里找严格看得见的生物。
 * 不进仇恨选择器。已有目标就不进，设上之后也不清。
 */
public final class BerserkForwardScanGoal extends Goal {

    /** 碰撞箱全尺寸：水平 30、高 4，中心在本体碰撞箱中心。 */
    private static final double BOX_WIDTH = 30.0D;
    private static final double BOX_HEIGHT = 4.0D;
    private static final int INTERVAL_TICKS = 7;

    private final BerserkWarMachineEntity mob;

    public BerserkForwardScanGoal(BerserkWarMachineEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.noneOf(Flag.class));
    }

    @Override
    public boolean canUse() {
        return !this.mob.level().isClientSide() && this.mob.getTarget() == null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void tick() {
        if (this.mob.tickCount % INTERVAL_TICKS != 0) {
            return;
        }
        LivingEntity found = this.findScanMob();
        if (found != null) {
            this.mob.setTarget(found);
        }
    }

    @Nullable
    private LivingEntity findScanMob() {
        AABB area = this.scanArea();
        List<Mob> list = this.mob.level().getEntitiesOfClass(Mob.class, area, LivingEntity::isAlive);
        LivingEntity best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (Mob candidate : list) {
            if (!this.isScanTarget(candidate)) {
                continue;
            }
            double distSq = this.mob.distanceToSqr(candidate);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = candidate;
            }
        }
        return best;
    }

    private boolean isScanTarget(LivingEntity candidate) {
        if (candidate == this.mob
                || !candidate.isAlive()
                || candidate instanceof BerserkWarMachineEntity
                || candidate instanceof AbstractShoulderCannonEntity) {
            return false;
        }
        if (!this.scanArea().intersects(candidate.getBoundingBox())) {
            return false;
        }
        return WarMachineGunSight.hasStrictLineOfSight(this.mob, candidate);
    }

    /** 以本体碰撞箱中心为中心，宽 30、高 4、深 30。 */
    private AABB scanArea() {
        Vec3 center = this.mob.getBoundingBox().getCenter();
        double halfX = BOX_WIDTH / 2.0D;
        double halfY = BOX_HEIGHT / 2.0D;
        double halfZ = BOX_WIDTH / 2.0D;
        return new AABB(
                center.x - halfX,
                center.y - halfY,
                center.z - halfZ,
                center.x + halfX,
                center.y + halfY,
                center.z + halfZ);
    }
}
