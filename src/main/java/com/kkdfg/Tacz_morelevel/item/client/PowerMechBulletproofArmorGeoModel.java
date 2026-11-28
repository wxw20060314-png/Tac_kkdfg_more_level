package com.kkdfg.Tacz_morelevel.item.client;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.item.custom.PowerMechBulletproofArmorItem;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class PowerMechBulletproofArmorGeoModel extends GeoModel<PowerMechBulletproofArmorItem> {

    @Override
    public ResourceLocation getModelResource(PowerMechBulletproofArmorItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                Tacz_MoreLevel.MOD_ID, "geo/armor/" + animatable.skin() + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(PowerMechBulletproofArmorItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                Tacz_MoreLevel.MOD_ID, "textures/item/armor/" + animatable.skin() + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(PowerMechBulletproofArmorItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                Tacz_MoreLevel.MOD_ID, "animations/armor/" + animatable.skin() + ".animation.json");
    }

    @Nullable
    @Override
    public ResourceLocation getModelResource(
            PowerMechBulletproofArmorItem animatable,
            @Nullable software.bernie.geckolib.renderer.GeoRenderer<PowerMechBulletproofArmorItem> renderer) {
        return getModelResource(animatable);
    }
}
