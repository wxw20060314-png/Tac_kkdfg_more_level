package com.kkdfg.Tacz_morelevel.event;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.block.ModBlocks;
import com.kkdfg.Tacz_morelevel.block.custom.WarPortalBlock;
import com.kkdfg.Tacz_morelevel.block.custom.WarPortalShape;
import com.kkdfg.Tacz_morelevel.block.custom.WarPortalTeleporter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 玩家等待计时沿用 Entity#handleNetherPortal：每 tick 一次，离开后每 tick 衰减 4。
 * 不调用 handleInsidePortal，避免原版代码把战争门送到下界；实体冷却仍使用原版机制。
 */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WarPortalEvents {
    private static final Map<UUID, Waiting> WAITING = new HashMap<>();

    private static final class Waiting {
        private final ServerPlayer player;
        private final ServerLevel level;
        private int ticks;

        private Waiting(ServerPlayer player) {
            this.player = player;
            this.level = player.serverLevel();
        }
    }

    private WarPortalEvents() {}

    /** 六个门面可能同 tick 多次调用，只登记接触，不在这里增加等待时间。 */
    public static void markInside(ServerPlayer player) {
        if (!canTravel(player)) return;
        if (player.isOnPortalCooldown()) {
            // 玩家一直留在出口中时持续刷新；离开门面后才自然结束冷却。
            player.setPortalCooldown();
            WAITING.remove(player.getUUID());
            return;
        }
        Waiting state = WAITING.get(player.getUUID());
        if (state == null || state.player != player || state.level != player.serverLevel()) {
            WAITING.put(player.getUUID(), new Waiting(player));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Waiting state = WAITING.get(player.getUUID());
        if (state == null) return;
        if (state.player != player || state.level != player.serverLevel() || !canTravel(player)) {
            WAITING.remove(player.getUUID());
            return;
        }
        // 实际检查薄门面与玩家的相交范围，避免站在同一格但未碰到门面也计时。
        BlockPos touched = touchedPortal(player);
        if (touched == null) {
            state.ticks = Math.max(0, state.ticks - 4);
            if (state.ticks == 0) WAITING.remove(player.getUUID());
            return;
        }
        if (player.isOnPortalCooldown()) {
            player.setPortalCooldown();
            WAITING.remove(player.getUUID());
            return;
        }
        if (state.ticks++ < player.getPortalWaitTime()) return;
        WAITING.remove(player.getUUID());
        WarPortalShape entrance = WarPortalShape.find(player.serverLevel(), touched, true);
        if (entrance == null) return;
        // 主世界和末地均进入战争维度；战争维度固定返回主世界。
        ServerLevel destination = player.serverLevel().getServer().getLevel(player.level().dimension().equals(WarPortalBlock.WAR_ZONE)
                ? Level.OVERWORLD : WarPortalBlock.WAR_ZONE);
        if (destination == null) {
            fail(player, "missing_dimension");
            return;
        }
        // 补齐升级前已激活源门的 POI，返程时也能检索到它。
        entrance.fill(player.serverLevel());
        Optional<WarPortalTeleporter> prepared = WarPortalTeleporter.prepare(player, destination, entrance);
        if (prepared.isEmpty()) {
            fail(player, "no_exit");
            return;
        }
        player.setPortalCooldown();
        Entity moved = player.changeDimension(destination, prepared.get());
        if (moved != null && player.level() == destination) {
            player.fallDistance = 0.0F;
        } else {
            player.displayClientMessage(Component.translatable("message.tacz_morelevel.war_portal.travel_blocked"), true);
        }
    }

    private static boolean canTravel(ServerPlayer player) {
        return player.isAlive() && !player.isSleeping() && !player.isPassenger() && !player.isVehicle()
                && player.canChangeDimensions() && (player.level().dimension().equals(Level.OVERWORLD)
                || player.level().dimension().equals(Level.END)
                || player.level().dimension().equals(WarPortalBlock.WAR_ZONE));
    }

    private static BlockPos touchedPortal(ServerPlayer player) {
        AABB box = player.getBoundingBox().deflate(1.0E-7D);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState state = player.level().getBlockState(pos);
            if (state.is(ModBlocks.WAR_PORTAL.get())
                    && box.intersects(state.getShape(player.level(), pos).bounds().move(pos))) {
                return pos.immutable();
            }
        }
        return null;
    }

    private static void fail(ServerPlayer player, String suffix) {
        // 出口失败不移除玩家、不清源门；冷却期间不每 tick 重复生成出口或刷提示。
        player.setPortalCooldown();
        player.displayClientMessage(Component.translatable("message.tacz_morelevel.war_portal." + suffix), true);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        WAITING.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        WAITING.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        WAITING.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        WAITING.clear();
    }
}
