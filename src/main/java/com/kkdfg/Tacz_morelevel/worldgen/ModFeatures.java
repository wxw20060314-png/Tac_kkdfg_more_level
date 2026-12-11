package com.kkdfg.Tacz_morelevel.worldgen;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.worldgen.feature.CraterFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** 注册生成算法；具体尺寸和分布由 configured_feature / placed_feature JSON 管理。 */
public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, Tacz_MoreLevel.MOD_ID);

    public static final RegistryObject<CraterFeature> CRATER =
            FEATURES.register("crater", CraterFeature::new);

    private ModFeatures() {}

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
