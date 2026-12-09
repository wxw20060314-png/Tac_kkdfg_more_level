package com.kkdfg.Tacz_morelevel.entity.client.companion;

import com.kkdfg.Tacz_morelevel.api.TaczPlayerLikeMob;
import com.kkdfg.Tacz_morelevel.entity.client.PlayerLikeHostileModel;
import com.kkdfg.Tacz_morelevel.entity.companion.AbstractFriendlyCompanionEntity;
import net.minecraft.client.model.geom.ModelPart;

/**
 * 护航模型继承士兵模型。趴下持枪的手臂修正只走父类一次。
 * 陆上「指令停留」仍为站立 + 左手上举（乘客时不套用，见 {@link AbstractFriendlyCompanionEntity#shouldUseOrderedSitVisual()}）。
 */
public class CompanionPlayerLikeHostileModel<T extends AbstractFriendlyCompanionEntity & TaczPlayerLikeMob>
        extends PlayerLikeHostileModel<T> {

    public CompanionPlayerLikeHostileModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        if (!entity.isTaczCrawling() && entity.shouldUseOrderedSitVisual()) {
            this.crouching = false;
        }
    }

    @Override
    protected boolean shouldApplyCrawlGunArms(T entity) {
        return !entity.shouldUseOrderedSitVisual() && super.shouldApplyCrawlGunArms(entity);
    }

    @Override
    public void setupAnim(
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
        if (entity.shouldUseOrderedSitVisual()) {
            this.crouching = false;
            super.setupAnim(entity, 0.0F, 0.0F, ageInTicks, netHeadYaw, headPitch);
            this.leftArm.xRot = CompanionBoatSitPoseHelper.ORDERED_SIT_LEFT_ARM_X_ROT;
            this.leftArm.yRot = 0.0F;
            this.leftArm.zRot = 0.0F;
            this.leftSleeve.copyFrom(this.leftArm);
            return;
        }
        float swing = limbSwing;
        float swingAmount = limbSwingAmount;
        if (this.attackTime > 0.0F) {
            swing = 0.0F;
            swingAmount = 0.0F;
        }
        super.setupAnim(entity, swing, swingAmount, ageInTicks, netHeadYaw, headPitch);
    }
}
