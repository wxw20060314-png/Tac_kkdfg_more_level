package com.kkdfg.Tacz_morelevel.armor.plugin.shoulder_cannon;

import com.kkdfg.Tacz_morelevel.entity.ModEntities;
import com.kkdfg.Tacz_morelevel.entity.custom.shoulder_cannon.AbstractShoulderCannonEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/** 加特林肩炮插件：胸甲；生成 {@link com.kkdfg.Tacz_morelevel.entity.custom.shoulder_cannon.GatlingShoulderCannonEntity}。 */
public class GatlingShoulderCannonPluginItem extends AbstractShoulderCannonPluginItem {

    public GatlingShoulderCannonPluginItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    protected AbstractShoulderCannonEntity createCannon(LivingEntity host) {
        return ModEntities.GATLING_SHOULDER_CANNON.get().create(host.level());
    }
}
