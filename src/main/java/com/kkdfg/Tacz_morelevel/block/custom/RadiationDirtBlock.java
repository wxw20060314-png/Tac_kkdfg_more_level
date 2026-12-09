package com.kkdfg.Tacz_morelevel.block.custom;

import com.kkdfg.Tacz_morelevel.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** 保留泥土参数，仅增加骨粉催生辐射矮草的行为。 */
public final class RadiationDirtBlock extends Block implements BonemealableBlock {
    public RadiationDirtBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return level.isEmptyBlock(pos.above());
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (!isValidBonemealTarget(level, pos, state, false)) return;
        BlockPos origin = pos.above();
        BlockState grass = ModBlocks.RADIATION_GRASS.get().defaultBlockState();
        // 单独一块泥土也能得到草；不因随机落点全在其他材质上而空耗骨粉。
        placeGrass(level, origin, grass);

        // 沿用原版草方块的128次短距离随机游走，只在相连的辐射泥土上扩散。
        attempts:
        for (int i = 0; i < 128; i++) {
            BlockPos target = origin;
            for (int step = 0; step < i / 16; step++) {
                target = target.offset(random.nextInt(3) - 1,
                        (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                if (!isRadiationSoil(level.getBlockState(target.below()))
                        || !level.getFluidState(target).isEmpty()
                        || level.getBlockState(target).isCollisionShapeFullBlock(level, target)) {
                    continue attempts;
                }
            }
            placeGrass(level, target, grass);
        }
    }

    // 两种辐射地表相连时，泥土骨粉仍能在新草方块上放草。
    private boolean isRadiationSoil(BlockState state) {
        return state.is(this) || state.is(ModBlocks.RADIATION_GRASS_BLOCK.get());
    }

    private void placeGrass(ServerLevel level, BlockPos pos, BlockState grass) {
        if (isRadiationSoil(level.getBlockState(pos.below())) && level.isEmptyBlock(pos)
                && level.getFluidState(pos).isEmpty() && grass.canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, grass);
        }
    }
}
