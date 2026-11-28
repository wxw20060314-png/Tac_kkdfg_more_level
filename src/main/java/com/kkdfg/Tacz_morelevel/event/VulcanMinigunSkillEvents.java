package com.kkdfg.Tacz_morelevel.event;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.server.AmmoHitBlockEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

/** Vulcan impacts have a chance to explode; each projectile can trigger at most once. */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VulcanMinigunSkillEvents {

    public static final ResourceLocation GUN_ID =
            ResourceLocation.fromNamespaceAndPath("tacz", "minigun_vulcan");

    private static final float PROC_CHANCE = 0.1F;
    private static final float EXPLOSION_POWER = 5.0F;
    private static final String TAG_EXPLODED = "TaczMoreLevelVulcanExploded";

    // Both hit callbacks run on the server thread. Defer blasts until direct damage is resolved.
    private static final Queue<PendingBlast> PENDING_BLASTS = new ArrayDeque<>();

    private VulcanMinigunSkillEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGunHurtPre(EntityHurtByGunEvent.Pre event) {
        if (event.getLogicalSide() != LogicalSide.SERVER || event.isCanceled()
                || !GUN_ID.equals(event.getGunId())
                || !(event.getBullet() instanceof EntityKineticBullet bullet)) {
            return;
        }
        Entity target = event.getHurtEntity();
        if (target == null || target.isRemoved()) {
            return;
        }
        Vec3 from = bullet.position();
        Vec3 to = from.add(bullet.getDeltaMovement());
        Vec3 position = target.getBoundingBox().inflate(0.01D).clip(from, to)
                .orElseGet(() -> target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D));
        tryQueueBlast(bullet, position);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAmmoHitBlock(AmmoHitBlockEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel)) {
            return;
        }
        tryQueueBlast(event.getAmmo(), event.getHitResult().getLocation());
    }

    private static void tryQueueBlast(EntityKineticBullet bullet, Vec3 position) {
        if (!(bullet.level() instanceof ServerLevel level)
                || !GUN_ID.equals(bullet.getGunId())
                || bullet.getPersistentData().getBoolean(TAG_EXPLODED)
                || level.getRandom().nextFloat() >= PROC_CHANCE) {
            return;
        }
        bullet.getPersistentData().putBoolean(TAG_EXPLODED, true);
        DamageSource damageSource = level.damageSources().explosion(bullet, bullet.getOwner());
        PENDING_BLASTS.add(new PendingBlast(level, bullet, position, damageSource));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        PendingBlast blast;
        while ((blast = PENDING_BLASTS.poll()) != null) {
            blast.level().explode(
                    blast.bullet(),
                    blast.damageSource(),
                    null,
                    blast.position(),
                    EXPLOSION_POWER,
                    false,
                    Level.ExplosionInteraction.TNT);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING_BLASTS.clear();
    }

    private record PendingBlast(
            ServerLevel level, EntityKineticBullet bullet, Vec3 position, DamageSource damageSource) {}
}
