package com.kkdfg.Tacz_morelevel.entity.companion.ai;

import com.kkdfg.Tacz_morelevel.entity.companion.AbstractFriendEntity;
import com.kkdfg.Tacz_morelevel.entity.custom.BerserkWarMachineEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

/** 驯服且未坐下时优先打狂化战争机器，条件与 {@link CompanionAttackMonsterGoal} 相同。 */
public class CompanionAttackBerserkGoal extends NearestAttackableTargetGoal<BerserkWarMachineEntity> {
    private final AbstractFriendEntity companion;

    public CompanionAttackBerserkGoal(AbstractFriendEntity companion) {
        super(companion, BerserkWarMachineEntity.class, true);
        this.companion = companion;
    }

    @Override
    public boolean canUse() {
        return this.companion.isTame()
                && !this.companion.isOrderedToSit()
                && super.canUse();
    }
}
