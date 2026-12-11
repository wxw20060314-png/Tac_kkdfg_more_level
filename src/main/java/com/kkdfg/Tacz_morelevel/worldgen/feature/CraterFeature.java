package com.kkdfg.Tacz_morelevel.worldgen.feature;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/** 地形生成时直接刻出干燥弹坑，不创建爆炸实体，也不在区块加载后重复挖掘。 */
public final class CraterFeature extends Feature<CraterConfiguration> {
    private static final TagKey<Block> REPLACEABLE = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "crater_replaceable"));
    private static final int RIM_WIDTH = 2;
    private static final int MAX_SURFACE_DIFFERENCE = 3;
    private static final float RIM_CHANCE = 0.35F;

    private record Column(int x, int z, int surfaceY, int floorY, boolean rim) {}

    public CraterFeature() {
        super(CraterConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<CraterConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        CraterConfiguration config = context.config();
        int radius = config.minRadius() + random.nextInt(config.maxRadius() - config.minRadius() + 1);
        int depth = config.minDepth() + random.nextInt(config.maxDepth() - config.minDepth() + 1);

        // 保留随机落点；只把过于靠边的大坑中心向内收，包含坑沿的范围始终在周围 3×3 区块内。
        // 最大半径 16 + 坑沿 2，此时区块内中心偏移允许 2..13；小、中坑可使用整个区块。
        int extent = radius + RIM_WIDTH;
        int minOffset = Math.max(0, extent - 16);
        int maxOffset = Math.min(15, 31 - extent);
        int centerX = (context.origin().getX() & ~15)
                + Mth.clamp(context.origin().getX() & 15, minOffset, maxOffset);
        int centerZ = (context.origin().getZ() & ~15)
                + Mth.clamp(context.origin().getZ() & 15, minOffset, maxOffset);
        int centerY = surfaceY(level, centerX, centerZ);
        if (centerY - depth <= level.getMinBuildHeight()
                || centerY + MAX_SURFACE_DIFFERENCE + 2 >= level.getMaxBuildHeight()) {
            return false;
        }
        if (!level.ensureCanWrite(new BlockPos(centerX - extent, centerY, centerZ - extent))
                || !level.ensureCanWrite(new BlockPos(centerX + extent, centerY, centerZ + extent))) {
            return false;
        }

        double phaseA = random.nextDouble() * Math.PI * 2.0D;
        double phaseB = random.nextDouble() * Math.PI * 2.0D;
        List<Column> columns = new ArrayList<>();

        // 先完整检查并记录计划，检查失败时不留下只挖了一半的坑。
        for (int dx = -extent; dx <= extent; dx++) {
            for (int dz = -extent; dz <= extent; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                double angle = Math.atan2(dz, dx);
                // 平滑扰动只向半径内收缩，避免越过 JSON 指定的最大半径。
                double boundary = radius * (0.91D
                        + 0.06D * Math.sin(angle * 3.0D + phaseA)
                        + 0.03D * Math.sin(angle * 5.0D + phaseB));
                if (distance > boundary + RIM_WIDTH) {
                    continue;
                }

                boolean rim = distance > boundary;
                if (rim && random.nextFloat() >= RIM_CHANCE) {
                    continue;
                }
                int topY = surfaceY(level, centerX + dx, centerZ + dz);
                if (Math.abs(topY - centerY) > MAX_SURFACE_DIFFERENCE) {
                    return false;
                }
                BlockPos top = new BlockPos(centerX + dx, topY, centerZ + dz);
                if (!isNaturalGround(level.getBlockState(top))
                        || !canClear(level.getBlockState(top.above()))) {
                    return false;
                }

                if (rim) {
                    columns.add(new Column(top.getX(), top.getZ(), topY, topY + 1, true));
                    continue;
                }
                int digDepth = Math.max(1, (int) Math.round(depth
                        * (1.0D - distance * distance / (boundary * boundary))));
                int floorY = Math.min(topY - 1, centerY - digDepth);
                if (floorY - 1 < level.getMinBuildHeight()
                        || !isNaturalGround(level.getBlockState(new BlockPos(top.getX(), floorY, top.getZ())))
                        || !isNaturalGround(level.getBlockState(new BlockPos(top.getX(), floorY - 1, top.getZ())))) {
                    return false;
                }
                for (int y = floorY; y <= topY; y++) {
                    if (!canClear(level.getBlockState(new BlockPos(top.getX(), y, top.getZ())))) {
                        return false;
                    }
                }
                columns.add(new Column(top.getX(), top.getZ(), topY, floorY, false));
            }
        }

        for (Column column : columns) {
            BlockPos floor = new BlockPos(column.x(), column.floorY(), column.z());
            if (column.rim()) {
                level.setBlock(floor, config.rimProvider().getState(random, floor), Block.UPDATE_CLIENTS);
                continue;
            }
            for (int y = column.surfaceY(); y > column.floorY(); y--) {
                level.setBlock(new BlockPos(column.x(), y, column.z()),
                        Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            // 删除可能位于旧地面上的可替换植被，避免留下悬空的草。
            BlockPos oldAbove = new BlockPos(column.x(), column.surfaceY() + 1, column.z());
            if (!level.getBlockState(oldAbove).isAir()) {
                level.setBlock(oldAbove, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            level.setBlock(floor, config.floorProvider().getState(random, floor), Block.UPDATE_CLIENTS);
        }

        // 地形全部完成后再点火；只在当前维度的永燃支撑上放置少量普通火焰。
        for (Column column : columns) {
            if (column.rim() || random.nextFloat() >= config.fireChance()) {
                continue;
            }
            BlockPos floor = new BlockPos(column.x(), column.floorY(), column.z());
            BlockPos firePos = floor.above();
            BlockState fire = Blocks.FIRE.defaultBlockState();
            if (level.getBlockState(floor).is(level.dimensionType().infiniburn())
                    && level.isEmptyBlock(firePos) && fire.canSurvive(level, firePos)) {
                level.setBlock(firePos, fire, Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }

    private static int surfaceY(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
    }

    private static boolean isNaturalGround(BlockState state) {
        return state.is(REPLACEABLE) && state.getFluidState().isEmpty() && !state.hasBlockEntity();
    }

    private static boolean canClear(BlockState state) {
        return state.getFluidState().isEmpty() && !state.hasBlockEntity()
                && (state.isAir() || isNaturalGround(state) || state.canBeReplaced());
    }
}
