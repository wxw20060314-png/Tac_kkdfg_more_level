package com.kkdfg.Tacz_morelevel.block.custom;

import com.kkdfg.Tacz_morelevel.block.ModBlocks;
import com.kkdfg.Tacz_morelevel.worldgen.ModPoiTypes;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 激活、完整性检查和出口建造共用同一套固定 4×5 / 内孔 2×3 规则。 */
public record WarPortalShape(BlockPos bottomLeft, Direction width) {
    public WarPortalShape {
        bottomLeft = bottomLeft.immutable();
        if (width != Direction.EAST && width != Direction.SOUTH) {
            throw new IllegalArgumentException("Portal width must point east or south");
        }
    }

    public BlockPos at(int u, int v) {
        return bottomLeft.relative(width, u).above(v);
    }

    public Direction.Axis axis() {
        return width.getAxis();
    }

    public BlockUtil.FoundRectangle rectangle() {
        return new BlockUtil.FoundRectangle(at(1, 1), 2, 3);
    }

    public static WarPortalShape fromInterior(BlockPos interiorBottomLeft, Direction.Axis axis) {
        Direction width = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        return new WarPortalShape(interiorBottomLeft.relative(width, -1).below(), width);
    }

    public static WarPortalShape find(LevelAccessor level, BlockPos clicked, boolean requireActive) {
        for (Direction width : new Direction[] {Direction.EAST, Direction.SOUTH}) {
            for (int u = 0; u < 4; ++u) {
                for (int v = 0; v < 5; ++v) {
                    WarPortalShape shape = new WarPortalShape(clicked.relative(width, -u).below(v), width);
                    if (shape.matches(level, requireActive)) {
                        return shape;
                    }
                }
            }
        }
        return null;
    }

    public boolean matches(LevelAccessor level, boolean requireActive) {
        for (int u = 0; u < 4; ++u) {
            for (int v = 0; v < 5; ++v) {
                BlockState state = level.getBlockState(at(u, v));
                boolean edgeU = u == 0 || u == 3;
                boolean edgeV = v == 0 || v == 4;
                if (edgeU || edgeV) {
                    if (!state.is(ModBlocks.WAR_PORTAL_FRAME.get())) {
                        return false;
                    }
                    if (!(edgeU && edgeV) && state.getValue(WarPortalFrameBlock.FACING) != facing(u, v)) {
                        return false;
                    }
                } else {
                    boolean portal = state.is(ModBlocks.WAR_PORTAL.get())
                            && state.getValue(WarPortalBlock.AXIS) == axis();
                    if (!portal && (requireActive || !state.isAir())) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private Direction facing(int u, int v) {
        if (v == 0) return Direction.UP;
        if (v == 4) return Direction.DOWN;
        return u == 0 ? width : width.getOpposite();
    }

    /** 出口框架的十个有效输出口全部朝内；四角统一朝上，便于观察和维护。 */
    public void buildFrame(ServerLevel level) {
        for (int u = 0; u < 4; ++u) {
            for (int v = 0; v < 5; ++v) {
                boolean edgeU = u == 0 || u == 3;
                boolean edgeV = v == 0 || v == 4;
                if (edgeU || edgeV) {
                    Direction facing = edgeU && edgeV ? Direction.UP : facing(u, v);
                    level.setBlock(at(u, v), ModBlocks.WAR_PORTAL_FRAME.get().defaultBlockState()
                            .setValue(WarPortalFrameBlock.FACING, facing), Block.UPDATE_ALL);
                }
            }
        }
    }

    public void fill(ServerLevel level) {
        BlockState portal = ModBlocks.WAR_PORTAL.get().defaultBlockState().setValue(WarPortalBlock.AXIS, axis());
        for (int u = 1; u <= 2; ++u) {
            for (int v = 1; v <= 3; ++v) {
                BlockPos pos = at(u, v);
                // 先填齐六格，防止邻居检查把尚未填完的门拆掉。
                level.setBlock(pos, portal, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                // 同时补齐升级前已有门面的 POI；新放置门面由 Forge 自动维护。
                if (!level.getPoiManager().existsAtPosition(ModPoiTypes.WAR_PORTAL.getKey(), pos)) {
                    level.getPoiManager().add(pos, ModPoiTypes.WAR_PORTAL.getHolder().orElseThrow());
                }
            }
        }
        for (int u = 1; u <= 2; ++u) {
            for (int v = 1; v <= 3; ++v) {
                level.updateNeighborsAt(at(u, v), ModBlocks.WAR_PORTAL.get());
            }
        }
    }
}
