package com.kkdfg.Tacz_morelevel.entity.client;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.entity.custom.shoulder_cannon.GatlingShoulderCannonEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class GatlingShoulderCannonGeoModel extends GeoModel<GatlingShoulderCannonEntity> {

    private static final String ID = "gatling_shoulder_cannon";

    @Override
    public ResourceLocation getModelResource(GatlingShoulderCannonEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "geo/entity/" + ID + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(GatlingShoulderCannonEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "textures/entity/" + ID + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(GatlingShoulderCannonEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                Tacz_MoreLevel.MOD_ID, "animations/entity/" + ID + ".animation.json");
    }
}
