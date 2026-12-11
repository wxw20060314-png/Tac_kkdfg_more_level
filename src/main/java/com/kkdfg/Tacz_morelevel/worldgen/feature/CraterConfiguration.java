package com.kkdfg.Tacz_morelevel.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/** 三种尺寸共用一个配置结构，尺寸、地表材料和火焰密度均从 JSON 读取。 */
public record CraterConfiguration(
        int minRadius,
        int maxRadius,
        int minDepth,
        int maxDepth,
        float fireChance,
        BlockStateProvider floorProvider,
        BlockStateProvider rimProvider) implements FeatureConfiguration {
    public static final Codec<CraterConfiguration> CODEC =
            RecordCodecBuilder.<CraterConfiguration>create(instance -> instance.group(
                    Codec.intRange(1, 16).fieldOf("min_radius").forGetter(CraterConfiguration::minRadius),
                    Codec.intRange(1, 16).fieldOf("max_radius").forGetter(CraterConfiguration::maxRadius),
                    Codec.intRange(1, 12).fieldOf("min_depth").forGetter(CraterConfiguration::minDepth),
                    Codec.intRange(1, 12).fieldOf("max_depth").forGetter(CraterConfiguration::maxDepth),
                    Codec.floatRange(0.0F, 1.0F).fieldOf("fire_chance").forGetter(CraterConfiguration::fireChance),
                    BlockStateProvider.CODEC.fieldOf("floor_provider").forGetter(CraterConfiguration::floorProvider),
                    BlockStateProvider.CODEC.fieldOf("rim_provider").forGetter(CraterConfiguration::rimProvider)
            ).apply(instance, CraterConfiguration::new)).comapFlatMap(config -> {
                if (config.maxRadius < config.minRadius || config.maxDepth < config.minDepth) {
                    return DataResult.error(() -> "Crater maximum radius/depth must be at least the minimum");
                }
                return DataResult.success(config);
            }, Function.identity());
}
