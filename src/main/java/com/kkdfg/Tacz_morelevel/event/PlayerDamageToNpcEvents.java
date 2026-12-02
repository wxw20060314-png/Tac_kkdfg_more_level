package com.kkdfg.Tacz_morelevel.event;

import com.kkdfg.Tacz_morelevel.Config;
import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.entity.companion.AbstractFriendEntity;
import com.kkdfg.Tacz_morelevel.entity.custom.AbstractNeutralGunNpcEntity;
import com.kkdfg.Tacz_morelevel.entity.custom.AbstractPlayerLikeSoldierEntity;
import com.kkdfg.Tacz_morelevel.entity.custom.AbstractSlimeExperimentEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 玩家打本模组四条基类：{@code tacz_morelevel-common.toml} 里四个倍率。
 * 只看 {@code DamageSource#getEntity()}。TaCZ 一发拆成两次 {@link LivingHurtEvent}，每次各自乘。
 * 优先级 {@link EventPriority#HIGH}，在防弹减伤之前。
 */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerDamageToNpcEvents {

    private PlayerDamageToNpcEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.isCanceled() || event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player)) {
            return;
        }
        float scale = scaleFor(event.getEntity());
        if (scale < 0.0f || scale == 1.0f) {
            return;
        }
        event.setAmount(event.getAmount() * scale);
    }

    /** 不是四条基类时返回 -1。 */
    private static float scaleFor(Entity victim) {
        if (victim instanceof AbstractPlayerLikeSoldierEntity) {
            return Config.playerDamageToSoldierScale;
        }
        if (victim instanceof AbstractNeutralGunNpcEntity) {
            return Config.playerDamageToNeutralNpcScale;
        }
        if (victim instanceof AbstractSlimeExperimentEntity) {
            return Config.playerDamageToSlimeScale;
        }
        if (victim instanceof AbstractFriendEntity) {
            return Config.playerDamageToFriendScale;
        }
        return -1.0f;
    }
}
