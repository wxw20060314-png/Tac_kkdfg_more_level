package com.kkdfg.Tacz_morelevel.block.custom;

import com.kkdfg.Tacz_morelevel.block.ModBlocks;
import com.kkdfg.Tacz_morelevel.worldgen.ModPoiTypes;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;

/**
 * 寻门、选址、兜底铺底沿用原版 PortalForcer 与 Aether 1.20.1 AetherPortalForcer 的流程。
 * 模板：https://github.com/The-Aether-Team/The-Aether/blob/1.20.1-develop/src/main/java/com/aetherteam/aether/block/portal/AetherPortalForcer.java
 * 只替换 POI、门框及门面；入口位置直接传入，不需要模板的 EntityAccessor / Mixin。
 */
public final class WarPortalTeleporter implements ITeleporter {
    private static final int SEARCH_RADIUS = 128;
    private final ServerLevel level;
    private PortalInfo preparedInfo;

    private WarPortalTeleporter(ServerLevel level) {
        this.level = level;
    }

    /** 先准备非空出口，再调用 changeDimension；避免寻门失败时玩家已被移出原世界。 */
    public static Optional<WarPortalTeleporter> prepare(ServerPlayer player, ServerLevel destination, WarPortalShape entrance) {
        WarPortalTeleporter teleporter = new WarPortalTeleporter(destination);
        double scale = DimensionType.getTeleportationScale(player.level().dimensionType(), destination.dimensionType());
        BlockPos target = destination.getWorldBorder().clampToBounds(
                player.getX() * scale, player.getY(), player.getZ() * scale);
        Optional<BlockUtil.FoundRectangle> exit = teleporter.findPortalAround(target);
        if (exit.isEmpty()) exit = teleporter.createPortal(target, entrance.axis());
        if (exit.isEmpty()) return Optional.empty();
        BlockUtil.FoundRectangle rectangle = exit.get();
        destination.getChunkSource().addRegionTicket(TicketType.PORTAL,
                new ChunkPos(rectangle.minCorner), 3, rectangle.minCorner);
        Vec3 relative = PortalShape.getRelativePosition(entrance.rectangle(), entrance.axis(),
                player.position(), player.getDimensions(player.getPose()));
        teleporter.preparedInfo = PortalShape.createPortalInfo(destination, rectangle, entrance.axis(), relative,
                player, player.getDeltaMovement(), player.getYRot(), player.getXRot());
        return Optional.of(teleporter);
    }

    @Override
    public PortalInfo getPortalInfo(Entity entity, ServerLevel destination, Function<ServerLevel, PortalInfo> vanilla) {
        return preparedInfo;
    }

    @Override
    public Entity placeEntity(Entity entity, ServerLevel source, ServerLevel destination,
            float yaw, Function<Boolean, Entity> repositionEntity) {
        // 出口已经准备好；复用 Forge/原版玩家同步，不额外生成原版平台。
        return repositionEntity.apply(false);
    }

    @Override
    public boolean playTeleportSound(ServerPlayer player, ServerLevel source, ServerLevel destination) {
        return true; // 保留原版下界门传送声音。
    }

    private Optional<BlockUtil.FoundRectangle> findPortalAround(BlockPos target) {
        PoiManager pois = level.getPoiManager();
        pois.ensureLoadedAndValid(level, target, SEARCH_RADIUS);
        return pois.getInSquare(holder -> holder.is(ModPoiTypes.WAR_PORTAL.getKey()),
                        target, SEARCH_RADIUS, PoiManager.Occupancy.ANY)
                .filter(poi -> level.getWorldBorder().isWithinBounds(poi.getPos()))
                .sorted(Comparator.<PoiRecord>comparingDouble(poi -> poi.getPos().distSqr(target))
                        .thenComparingInt(poi -> poi.getPos().getY()))
                .map(poi -> WarPortalShape.find(level, poi.getPos(), true))
                .filter(shape -> shape != null)
                .map(WarPortalShape::rectangle)
                .findFirst();
    }

   public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos pPos, Direction.Axis pAxis) {
      Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, pAxis);
      double d0 = -1.0D;
      BlockPos blockpos = null;
      double d1 = -1.0D;
      BlockPos blockpos1 = null;
      WorldBorder worldborder = this.level.getWorldBorder();
      int i = Math.min(this.level.getMaxBuildHeight(), this.level.getMinBuildHeight() + this.level.getLogicalHeight()) - 1;
      BlockPos.MutableBlockPos blockpos$mutableblockpos = pPos.mutable();

      for(BlockPos.MutableBlockPos blockpos$mutableblockpos1 : BlockPos.spiralAround(pPos, 16, Direction.EAST, Direction.SOUTH)) {
         int j = Math.min(i, this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, blockpos$mutableblockpos1.getX(), blockpos$mutableblockpos1.getZ()));
         int k = 1;
         if (worldborder.isWithinBounds(blockpos$mutableblockpos1) && worldborder.isWithinBounds(blockpos$mutableblockpos1.move(direction, 1))) {
            blockpos$mutableblockpos1.move(direction.getOpposite(), 1);

            for(int l = j; l >= this.level.getMinBuildHeight(); --l) {
               blockpos$mutableblockpos1.setY(l);
               if (this.canPortalReplaceBlock(blockpos$mutableblockpos1)) {
                  int i1;
                  for(i1 = l; l > this.level.getMinBuildHeight() && this.canPortalReplaceBlock(blockpos$mutableblockpos1.move(Direction.DOWN)); --l) {
                  }

                  if (l + 4 <= i) {
                     int j1 = i1 - l;
                     if (j1 <= 0 || j1 >= 3) {
                        blockpos$mutableblockpos1.setY(l);
                        if (this.canHostFrame(blockpos$mutableblockpos1, blockpos$mutableblockpos, direction, 0)) {
                           double d2 = pPos.distSqr(blockpos$mutableblockpos1);
                           if (this.canHostFrame(blockpos$mutableblockpos1, blockpos$mutableblockpos, direction, -1) && this.canHostFrame(blockpos$mutableblockpos1, blockpos$mutableblockpos, direction, 1) && (d0 == -1.0D || d0 > d2)) {
                              d0 = d2;
                              blockpos = blockpos$mutableblockpos1.immutable();
                           }

                           if (d0 == -1.0D && (d1 == -1.0D || d1 > d2)) {
                              d1 = d2;
                              blockpos1 = blockpos$mutableblockpos1.immutable();
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (d0 == -1.0D && d1 != -1.0D) {
         blockpos = blockpos1;
         d0 = d1;
      }

      if (d0 == -1.0D) {
         int k1 = Math.max(this.level.getMinBuildHeight() - -1, 70);
         int i2 = i - 9;
         if (i2 < k1) {
            return Optional.empty();
         }

         blockpos = (new BlockPos(pPos.getX(), Mth.clamp(pPos.getY(), k1, i2), pPos.getZ())).immutable();
         Direction direction1 = direction.getClockWise();
         if (!worldborder.isWithinBounds(blockpos)) {
            return Optional.empty();
         }

         // 兜底清地形前，检查完整门框、落脚空间及不可破坏物。
         if (!this.canBuildFallback(blockpos, direction)) return Optional.empty();
         for(int i3 = -1; i3 < 2; ++i3) {
            for(int j3 = 0; j3 < 2; ++j3) {
               for(int k3 = -1; k3 < 3; ++k3) {
                  BlockState blockstate1 = k3 < 0 ? ModBlocks.WAR_PORTAL_FRAME.get().defaultBlockState() : Blocks.AIR.defaultBlockState();
                  blockpos$mutableblockpos.setWithOffset(blockpos, j3 * direction.getStepX() + i3 * direction1.getStepX(), k3, j3 * direction.getStepZ() + i3 * direction1.getStepZ());
                  this.level.setBlockAndUpdate(blockpos$mutableblockpos, blockstate1);
               }
            }
         }
      }

      WarPortalShape shape = WarPortalShape.fromInterior(blockpos.immutable(), pAxis);
      shape.buildFrame(this.level);
      shape.fill(this.level);
      return Optional.of(shape.rectangle());
   }

   private boolean canPortalReplaceBlock(BlockPos.MutableBlockPos pPos) {
      BlockState blockstate = this.level.getBlockState(pPos);
      return blockstate.canBeReplaced() && blockstate.getFluidState().isEmpty();
   }

   private boolean canHostFrame(BlockPos pOriginalPos, BlockPos.MutableBlockPos pOffsetPos, Direction pDirection, int pOffsetScale) {
      Direction direction = pDirection.getClockWise();

      for(int i = -1; i < 3; ++i) {
         for(int j = -1; j < 4; ++j) {
            pOffsetPos.setWithOffset(pOriginalPos, pDirection.getStepX() * i + direction.getStepX() * pOffsetScale, j, pDirection.getStepZ() * i + direction.getStepZ() * pOffsetScale);
            if (!this.level.getWorldBorder().isWithinBounds(pOffsetPos) || this.level.isOutsideBuildHeight(pOffsetPos)) return false;
            if (j < 0 && !this.level.getBlockState(pOffsetPos).isSolid()) {
               return false;
            }

            if (j >= 0 && !this.canPortalReplaceBlock(pOffsetPos)) {
               return false;
            }
         }
      }

      return true;
   }

    private boolean canBuildFallback(BlockPos interior, Direction width) {
        Direction normal = width.getClockWise();
        for (int u = -1; u <= 2; ++u) {
            for (int v = -1; v <= 3; ++v) {
                for (int depth = -1; depth <= 1; ++depth) {
                    BlockPos pos = interior.relative(width, u).above(v).relative(normal, depth);
                    if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)) return false;
                    BlockState state = level.getBlockState(pos);
                    if (state.hasBlockEntity() || state.getDestroySpeed(level, pos) < 0.0F) return false;
                }
            }
        }
        return true;
    }
}
