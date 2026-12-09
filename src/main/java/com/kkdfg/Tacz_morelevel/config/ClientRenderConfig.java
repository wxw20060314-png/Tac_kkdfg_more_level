package com.kkdfg.Tacz_morelevel.config;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientRenderConfig {
    private static final int DEFAULT_ARMOR_RENDER_DISTANCE = 64;

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ARMOR_DISTANCE_CULLING_ENABLED;
    public static final ForgeConfigSpec.IntValue MAX_ARMOR_RENDER_DISTANCE;

    // A negative value disables culling; zero hides other world entities' armor at any distance.
    private static volatile double armorRenderDistanceSquared = -1.0D;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("armorRendering");
        ARMOR_DISTANCE_CULLING_ENABLED =
                builder.comment("Enable distance-based hiding of this mod's GeckoLib armor on other world entities.",
                                "Your own armor and unregistered GUI preview entities always remain visible.")
                        .define("enabled", false);
        MAX_ARMOR_RENDER_DISTANCE =
                builder.comment("Maximum armor render distance from the local player, in blocks (0-256).",
                                "When enabled, 0 hides armor on all other world entities regardless of distance.")
                        .defineInRange("maxRenderDistance", DEFAULT_ARMOR_RENDER_DISTANCE, 0, 256);
        builder.pop();
        SPEC = builder.build();
    }

    private ClientRenderConfig() {}

    public static double armorRenderDistanceSquared() {
        return armorRenderDistanceSquared;
    }

    public static void applyLoadedValues() {
        int distance = MAX_ARMOR_RENDER_DISTANCE.get();
        armorRenderDistanceSquared = ARMOR_DISTANCE_CULLING_ENABLED.get() ? (double) distance * distance : -1.0D;
    }

    @SubscribeEvent
    public static void onLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SPEC) {
            applyLoadedValues();
        }
    }

    @SubscribeEvent
    public static void onReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == SPEC) {
            applyLoadedValues();
        }
    }
}
