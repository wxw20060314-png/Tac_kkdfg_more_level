package com.kkdfg.Tacz_morelevel.event;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.api.RadiationImmune;
import com.kkdfg.Tacz_morelevel.effect.ModMobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 仅战争之地：每 20 tick 按维度、群系、是否在水中、高度四项相加，给出 100 tick 的辐射。
 * 实际等级 x = a0 + a1 + a2 + a3，效果 amplifier 为 x - 1。
 * 群系：枯树林 1，辐射沙地 2，其余 0。
 * {@link RadiationImmune#ignoresRadiation()} 为 true 时每 tick 清掉辐射，不再挂上。
 */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RadiationEnvironmentEvents {

    private static final int INTERVAL_TICKS = 20;
    private static final int DURATION_TICKS = 100;

    private static final ResourceKey<Level> WAR_ZONE = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "war_zone"));
    private static final ResourceKey<Biome> DEAD_FOREST = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "radiation_dead_forest"));
    private static final ResourceKey<Biome> BADLANDS = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "radiation_badlands"));

    private RadiationEnvironmentEvents() {}

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        if (entity instanceof RadiationImmune immune && immune.ignoresRadiation()) {
            entity.removeEffect(ModMobEffects.RADIATION.get());
            return;
        }
        if (entity.tickCount % INTERVAL_TICKS != 0 || !entity.level().dimension().equals(WAR_ZONE)) {
            return;
        }
        int level = dimensionLevel(entity) + biomeLevel(entity) + waterLevel(entity) + depthLevel(entity);
        if (level <= 0) {
            return;
        }
        entity.addEffect(new MobEffectInstance(ModMobEffects.RADIATION.get(), DURATION_TICKS, level - 1));
    }

    /** 战争之地固定 1。 */
    private static int dimensionLevel(LivingEntity entity) {
        return entity.level().dimension().equals(WAR_ZONE) ? 1 : 0;
    }

    /** 枯树林 1，辐射沙地 2，其余群系 0。 */
    private static int biomeLevel(LivingEntity entity) {
        var biome = entity.level().getBiome(entity.blockPosition());
        if (biome.is(BADLANDS)) {
            return 2;
        }
        return biome.is(DEAD_FOREST) ? 1 : 0;
    }

    /** 在水中加 2。 */
    private static int waterLevel(LivingEntity entity) {
        return entity.isInWater() ? 2 : 0;
    }

    /** 脚底高度小于 0 加 1。 */
    private static int depthLevel(LivingEntity entity) {
        return entity.getY() < 0.0D ? 1 : 0;
    }
}
