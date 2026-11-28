package com.kkdfg.Tacz_morelevel.client.effect;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.UUID;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/** An atmospheric sky layer drawn before terrain, rather than a screen/HUD overlay. */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class BerserkWarMachineSkyEffects {
    private static final BerserkWarMachineSkyState STATE = new BerserkWarMachineSkyState();
    private static ClientLevel activeLevel;
    private static final float SKY_RED = 0.42F;
    private static final float SKY_GREEN = 0.018F;
    private static final float SKY_BLUE = 0.028F;
    private static final float SKY_OPACITY = 0.85F;
    private static final float[][] CORNERS = {
        {-1, -1, -1}, {1, -1, -1}, {1, 1, -1}, {-1, 1, -1},
        {-1, -1, 1}, {1, -1, 1}, {1, 1, 1}, {-1, 1, 1}
    };
    private static final int[][] FACES = {
        {0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7},
        {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}
    };

    private BerserkWarMachineSkyEffects() {}

    public static void setActive(UUID bossId, ResourceLocation dimension, boolean active) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !level.dimension().location().equals(dimension)) {
            return;
        }
        updateLevel(level);
        STATE.setActive(bossId, active);
    }

    private static void updateLevel(ClientLevel level) {
        if (activeLevel != level) {
            STATE.clear();
            activeLevel = level;
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        updateLevel(level);
        if (level != null) {
            STATE.tick();
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        STATE.clear();
        activeLevel = null;
    }

    private static boolean canTint(Camera camera) {
        if (camera.getFluidInCamera() != FogType.NONE) {
            return false;
        }
        return !(camera.getEntity() instanceof LivingEntity living)
                || (!living.hasEffect(MobEffects.BLINDNESS) && !living.hasEffect(MobEffects.DARKNESS));
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!canTint(event.getCamera())) {
            return;
        }
        float intensity = STATE.intensity((float) event.getPartialTick()) * 0.65F;
        if (intensity <= 0.001F) {
            return;
        }
        float brightness = Math.max(event.getRed(), Math.max(event.getGreen(), event.getBlue()));
        float red = Math.max(0.06F, brightness * 0.8F);
        event.setRed(Mth.lerp(intensity, event.getRed(), red));
        event.setGreen(Mth.lerp(intensity, event.getGreen(), red * 0.06F));
        event.setBlue(Mth.lerp(intensity, event.getBlue(), red * 0.09F));
    }

    @SubscribeEvent
    public static void onRenderSky(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY || level == null
                || level.effects().skyType() == DimensionSpecialEffects.SkyType.NONE
                || !canTint(event.getCamera())) {
            return;
        }
        float opacity = STATE.intensity(event.getPartialTick()) * SKY_OPACITY;
        if (opacity <= 0.001F) {
            return;
        }
        ShaderInstance previousShader = RenderSystem.getShader();
        float[] previousColor = RenderSystem.getShaderColor().clone();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        try {
            // This cube is centered on the camera, like vanilla's End sky; terrain renders afterward.
            Matrix4f matrix = event.getPoseStack().last().pose();
            BufferBuilder buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (int[] face : FACES) {
                for (int corner : face) {
                    float[] point = CORNERS[corner];
                    buffer.vertex(matrix, point[0] * 16.0F, point[1] * 16.0F, point[2] * 16.0F)
                            .color(SKY_RED, SKY_GREEN, SKY_BLUE, opacity).endVertex();
                }
            }
            BufferUploader.drawWithShader(buffer.end());
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.setShader(() -> previousShader);
            RenderSystem.setShaderColor(previousColor[0], previousColor[1], previousColor[2], previousColor[3]);
        }
    }
}
