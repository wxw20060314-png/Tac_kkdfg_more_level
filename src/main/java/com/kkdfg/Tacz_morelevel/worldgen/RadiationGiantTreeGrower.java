package com.kkdfg.Tacz_morelevel.worldgen;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/** 独立单棵树苗关联巨型活树；巨型枯木没有树苗。树干占用2×2地面。 */
public final class RadiationGiantTreeGrower extends AbstractTreeGrower {
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREE = ResourceKey.create(
            Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "radiation_giant_tree"));

    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
        return TREE;
    }

    @Override
    public boolean growTree(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random) {
        // 生长前检查四个支撑，避免原版巨树算法把石头或悬空位置改写成泥土。
        for (int x = 0; x < 2; x++) for (int z = 0; z < 2; z++) {
            BlockState ground = level.getBlockState(pos.offset(x, -1, z));
            if (!ground.is(BlockTags.DIRT) && !ground.is(Blocks.FARMLAND)) return false;
        }
        return super.growTree(level, generator, pos, state, random);
    }
}
