package com.kkdfg.Tacz_morelevel.entity.client.companion;

import com.kkdfg.Tacz_morelevel.api.TaczPlayerLikeMob;
import com.kkdfg.Tacz_morelevel.entity.client.PlayerLikeHostileRenderer;
import com.kkdfg.Tacz_morelevel.entity.companion.AbstractFriendlyCompanionEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 护航渲染走 {@link PlayerLikeHostileRenderer}：缩放、盔甲层、持枪层和趴下旋转都在父类。
 * 这里只保留停留举手，以及近战挥击时清掉持枪手臂姿态。
 */
public abstract class CompanionPlayerLikeHostileRenderer<
                T extends AbstractFriendlyCompanionEntity & TaczPlayerLikeMob, M extends CompanionPlayerLikeHostileModel<T>>
        extends PlayerLikeHostileRenderer<T> {

    protected CompanionPlayerLikeHostileRenderer(
            EntityRendererProvider.Context context, M model, float shadowRadius, boolean slimArms) {
        super(context, model, shadowRadius, slimArms);
    }

    @Override
    protected void setModelProperties(T entity) {
        if (entity.shouldUseOrderedSitVisual()) {
            HumanoidModel.ArmPose mainPose = getArmPose(entity, InteractionHand.MAIN_HAND);
            HumanoidModel<?> model = this.getModel();
            if (entity.getMainArm() == HumanoidArm.RIGHT) {
                model.rightArmPose = mainPose;
                model.leftArmPose = HumanoidModel.ArmPose.EMPTY;
            } else {
                model.leftArmPose = mainPose;
                model.rightArmPose = HumanoidModel.ArmPose.EMPTY;
            }
            return;
        }
        super.setModelProperties(entity);
    }

    @Override
    protected HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand) {
        ItemStack stack = entity.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND
                && (entity.swinging || entity.getAttackAnim(1.0F) > 0.0F)) {
            if (stack.isEmpty()) {
                return HumanoidModel.ArmPose.EMPTY;
            }
            HumanoidModel.ArmPose swingForgePose =
                    net.minecraftforge.client.extensions.common.IClientItemExtensions.of(stack)
                            .getArmPose(entity, hand, stack);
            if (swingForgePose != null) {
                return HumanoidModel.ArmPose.EMPTY;
            }
        }
        return super.getArmPose(entity, hand);
    }
}
