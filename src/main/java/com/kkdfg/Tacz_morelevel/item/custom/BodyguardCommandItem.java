package com.kkdfg.Tacz_morelevel.item.custom;

import com.kkdfg.Tacz_morelevel.entity.companion.AbstractFriendlyCompanionEntity;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** 护航选择与一次性指令。 */
public final class BodyguardCommandItem extends Item {
    private static final String SELECTED_UUID = "SelectedBodyguard";
    private static final String SELECTED_NAME = "SelectedBodyguardName";
    private static final double MOVE_SPEED = 1.0D;
    private static final int[] GROUND_OFFSETS = {0, 1, -1};

    public BodyguardCommandItem(Properties properties) {
        super(properties);
    }

    private static boolean hasSelection(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.hasUUID(SELECTED_UUID);
    }

    private static boolean isOwnBodyguard(AbstractFriendlyCompanionEntity bodyguard, Player player) {
        return bodyguard.isAlive() && bodyguard.isTame() && bodyguard.isOwnedBy(player);
    }

    /** 失效绑定静默清除，本次不广播。 */
    @Nullable
    private static AbstractFriendlyCompanionEntity resolveSelected(
            ItemStack stack, Player player, ServerLevel level) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.hasUUID(SELECTED_UUID)) {
            return null;
        }
        Entity entity = level.getEntity(tag.getUUID(SELECTED_UUID));
        if (entity instanceof AbstractFriendlyCompanionEntity bodyguard && isOwnBodyguard(bodyguard, player)) {
            return bodyguard;
        }
        tag.remove(SELECTED_UUID);
        tag.remove(SELECTED_NAME);
        return null;
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AbstractFriendlyCompanionEntity) && !(target instanceof AbstractHorse)) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return InteractionResult.PASS;
        }
        if (target instanceof AbstractFriendlyCompanionEntity bodyguard) {
            if (!isOwnBodyguard(bodyguard, player)) {
                return InteractionResult.CONSUME;
            }
            CompoundTag tag = stack.getOrCreateTag();
            // 再点已选护航：下坐骑，保留绑定。
            if (tag.hasUUID(SELECTED_UUID)
                    && tag.getUUID(SELECTED_UUID).equals(bodyguard.getUUID())
                    && bodyguard.isPassenger()) {
                bodyguard.stopRiding();
                return InteractionResult.CONSUME;
            }
            tag.putUUID(SELECTED_UUID, bodyguard.getUUID());
            tag.putString(SELECTED_NAME, bodyguard.getName().getString());
            return InteractionResult.CONSUME;
        }
        // 点马只处理绑定护航。
        if (!hasSelection(stack)) {
            return InteractionResult.CONSUME;
        }
        AbstractFriendlyCompanionEntity bodyguard = resolveSelected(stack, player, level);
        if (bodyguard != null) {
            mountSelected(bodyguard, (AbstractHorse) target, level);
        }
        return InteractionResult.CONSUME;
    }

    private static void mountSelected(
            AbstractFriendlyCompanionEntity bodyguard, AbstractHorse horse, ServerLevel level) {
        if (bodyguard.getVehicle() == horse) {
            return;
        }
        if (!horse.isAlive() || horse.isVehicle()) {
            return;
        }
        // 检查骑手站立空间。
        double riderY = horse.getY() + horse.getPassengersRidingOffset() + bodyguard.getMyRidingOffset();
        AABB riderBox = bodyguard.getDimensions(Pose.STANDING).makeBoundingBox(horse.getX(), riderY, horse.getZ());
        if (!level.getWorldBorder().isWithinBounds(horse.blockPosition())
                || level.getBlockCollisions(bodyguard, riderBox).iterator().hasNext()) {
            return;
        }
        // 空马强制上马，仍尊重 Forge 事件。
        if (!bodyguard.startRiding(horse, true)) {
            return;
        }
        bodyguard.setOrderedToSit(false);
        bodyguard.getNavigation().stop();
        bodyguard.teleportTo(horse.getX(), riderY, horse.getZ());
        horse.positionRider(bodyguard);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (context.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        BlockPos origin = context.getClickedPos().relative(context.getClickedFace());
        Set<BlockPos> destinations = new HashSet<>();
        if (hasSelection(stack)) {
            AbstractFriendlyCompanionEntity bodyguard = resolveSelected(stack, player, level);
            if (bodyguard == null) {
                return InteractionResult.CONSUME;
            }
            moveOnce(bodyguard, level, origin, destinations);
        } else {
            // 未绑定时向本维度已加载的己方护航广播。
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof AbstractFriendlyCompanionEntity bodyguard && isOwnBodyguard(bodyguard, player)) {
                    moveOnce(bodyguard, level, origin, destinations);
                }
            }
        }
        return InteractionResult.CONSUME;
    }

    /** 一次导航，允许现有 Goal 覆盖。 */
    private static boolean moveOnce(AbstractFriendlyCompanionEntity bodyguard, ServerLevel level,
                                    BlockPos origin, Set<BlockPos> destinations) {
        Mob mover = bodyguard.getVehicle() instanceof AbstractHorse horse ? horse : bodyguard;
        BlockPos destination = findDestination(bodyguard, mover, level, origin, destinations);
        if (destination == null) {
            return false;
        }
        bodyguard.setOrderedToSit(false);
        boolean accepted = mover.getNavigation().moveTo(
                destination.getX() + 0.5D, destination.getY(), destination.getZ() + 0.5D, MOVE_SPEED);
        if (accepted) {
            destinations.add(destination);
        }
        return accepted;
    }

    /** 优先分散到附近合法落点。 */
    @Nullable
    private static BlockPos findDestination(AbstractFriendlyCompanionEntity bodyguard, Mob mover,
                                           ServerLevel level, BlockPos origin, Set<BlockPos> destinations) {
        BlockPos fallback = null;
        for (int radius = 0; radius <= 3; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    for (int dy : GROUND_OFFSETS) {
                        BlockPos feet = origin.offset(dx, dy, dz);
                        if (!level.hasChunkAt(feet) || level.isOutsideBuildHeight(feet)
                                || !level.getWorldBorder().isWithinBounds(feet)
                                || !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) {
                            continue;
                        }
                        AABB box = mover.getBoundingBox().move(
                                feet.getX() + 0.5D - mover.getX(), feet.getY() - mover.getY(),
                                feet.getZ() + 0.5D - mover.getZ());
                        if (mover instanceof AbstractHorse horse) {
                            double riderY = feet.getY() + horse.getPassengersRidingOffset() + bodyguard.getMyRidingOffset();
                            box = box.minmax(bodyguard.getBoundingBox().move(
                                    feet.getX() + 0.5D - bodyguard.getX(), riderY - bodyguard.getY(),
                                    feet.getZ() + 0.5D - bodyguard.getZ()));
                        }
                        if (!level.noCollision(mover, box)) {
                            continue;
                        }
                        if (!destinations.contains(feet)) {
                            return feet;
                        }
                        if (fallback == null) {
                            fallback = feet;
                        }
                    }
                }
            }
        }
        return fallback;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (hasSelection(stack)) {
            CompoundTag tag = stack.getTag();
            tooltip.add(Component.translatable("tooltip.tacz_morelevel.bodyguard_command.selected",
                    tag != null ? tag.getString(SELECTED_NAME) : ""));
        } else {
            tooltip.add(Component.translatable("tooltip.tacz_morelevel.bodyguard_command.broadcast"));
        }
        tooltip.add(Component.translatable("tooltip.tacz_morelevel.bodyguard_command.select"));
        tooltip.add(Component.translatable("tooltip.tacz_morelevel.bodyguard_command.mount"));
    }
}
