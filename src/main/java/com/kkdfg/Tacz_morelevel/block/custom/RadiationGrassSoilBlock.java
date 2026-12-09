package com.kkdfg.Tacz_morelevel.block.custom;

import com.kkdfg.Tacz_morelevel.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;

/** 辐射草方块（地表），与 RadiationGrassBlock 草丛区分；转换目标只使用辐射泥土。 */
public final class RadiationGrassSoilBlock extends GrassBlock {
    public RadiationGrassSoilBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    // 原版父类的两个判断是 private，且随机刻写死了普通泥土，因此在这里保留相同规则。
    private static boolean canRemainGrass(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState cover = level.getBlockState(above);
        if (cover.is(Blocks.SNOW) && cover.getValue(SnowLayerBlock.LAYERS) == 1) return true;
        if (cover.getFluidState().getAmount() == 8) return false;
        int blockedLight = LightEngine.getLightBlockInto(level, state, pos, cover, above,
                Direction.UP, cover.getLightBlock(level, above));
        return blockedLight < level.getMaxLightLevel();
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canRemainGrass(state, level, pos)) {
            if (!level.isAreaLoaded(pos, 1)) return;
            level.setBlockAndUpdate(pos, ModBlocks.RADIATION_DIRT.get().defaultBlockState());
            return;
        }
        // 沿用 Forge 的区块加载保护，避免蔓延检查加载尚未加载的区块。
        if (!level.isAreaLoaded(pos, 3) || level.getMaxLocalRawBrightness(pos.above()) < 9) return;
        for (int i = 0; i < 4; i++) {
            BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3,
                    random.nextInt(3) - 1);
            if (level.getBlockState(target).is(ModBlocks.RADIATION_DIRT.get())
                    && canRemainGrass(defaultBlockState(), level, target)
                    && !level.getFluidState(target.above()).is(FluidTags.WATER)) {
                level.setBlockAndUpdate(target, defaultBlockState()
                        .setValue(SNOWY, level.getBlockState(target.above()).is(Blocks.SNOW)));
            }
        }
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (!isValidBonemealTarget(level, pos, state, false)) return;
        BlockPos origin = pos.above();
        BlockState grass = ModBlocks.RADIATION_GRASS.get().defaultBlockState();
        // 保证独立一格地表也能长草；只向相连的辐射草方块扩散，不生成原版花草。
        placeGrass(level, origin, grass);
        attempts:
        for (int i = 0; i < 128; i++) {
            BlockPos target = origin;
            for (int step = 0; step < i / 16; step++) {
                target = target.offset(random.nextInt(3) - 1,
                        (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                if (!level.getBlockState(target.below()).is(this)
                        || !level.getFluidState(target).isEmpty()
                        || level.getBlockState(target).isCollisionShapeFullBlock(level, target)) {
                    continue attempts;
                }
            }
            BlockState existing = level.getBlockState(target);
            if (existing.is(grass.getBlock()) && random.nextInt(10) == 0) {
                // 已有矮草按原版概率长高，目标由草丛类决定为辐射高草。
                ((RadiationGrassBlock) grass.getBlock()).performBonemeal(level, random, target, existing);
            } else {
                placeGrass(level, target, grass);
            }
        }
    }

    private void placeGrass(ServerLevel level, BlockPos pos, BlockState grass) {
        if (level.getBlockState(pos.below()).is(this) && level.isEmptyBlock(pos)
                && level.getFluidState(pos).isEmpty() && grass.canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, grass);
        }
    }
}
