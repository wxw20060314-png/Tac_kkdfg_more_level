package com.kkdfg.Tacz_morelevel.client.hud;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.effect.ModMobEffects;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 辐射状态下用黄绿色爱心替换原版血条，只负责客户端显示。
 * 布局和闪烁算法沿用 ForgeGui#renderHealth、Gui#renderHearts。
 * Forge 事件接管方式参考 Mantle 1.20 的 ExtraHeartRenderHandler：
 * https://github.com/SlimeKnights/Mantle/blob/1.20/src/main/java/slimeknights/mantle/client/ExtraHeartRenderHandler.java
 * 保留原版多排布局，不使用 Mantle 的血量压缩规则，也不依赖 Mantle 或 Mixin。
 */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class RadiationHeartsOverlay {
    private static final ResourceLocation HEARTS = ResourceLocation.fromNamespaceAndPath(
            Tacz_MoreLevel.MOD_ID, "textures/gui/radiation_hearts.png");
    private static final ResourceLocation VANILLA_ICONS = ResourceLocation.fromNamespaceAndPath(
            "minecraft", "textures/gui/icons.png");
    private static final int HEART_SIZE = 9;
    // 六列：空心、闪烁空心、满心、半心、闪烁满心、闪烁半心；两行：普通、极限。
    private static final int TEXTURE_WIDTH = 54;
    private static final int TEXTURE_HEIGHT = 18;
    private static final RandomSource RANDOM = RandomSource.create();

    private static Player trackedPlayer;
    private static int lastHealth;
    private static int displayHealth;
    private static int lastGuiTick;
    private static long lastHealthTime;
    private static long healthBlinkTime;

    private RadiationHeartsOverlay() {}

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRenderHealth(RenderGuiOverlayEvent.Pre event) {
        // 尊重已经接管血条的监听器，不绘制其他 HUD 图层。
        if (event.isCanceled() || !event.getOverlay().id().equals(VanillaGuiOverlay.PLAYER_HEALTH.id())) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.gui instanceof ForgeGui gui) || mc.options.hideGui
                || !gui.shouldDrawSurvivalElements() || !(mc.getCameraEntity() instanceof Player player)) {
            return;
        }

        int tick = gui.getGuiTicks();
        int health = Mth.ceil(player.getHealth());
        // 非辐射状态也跟踪原版显示状态，避免进入辐射时拿到过期血量。
        boolean highlight = updateHealthState(player, health, tick);
        if (!player.hasEffect(ModMobEffects.RADIATION.get())) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        synchronizeVanillaHealth(gui, graphics);
        gui.setupOverlayRenderState(true, false);
        mc.getProfiler().push("radiation_health");
        try {
            float maxHealth = Math.max((float) player.getAttributeValue(Attributes.MAX_HEALTH),
                    Math.max(displayHealth, health));
            int absorption = Mth.ceil(player.getAbsorptionAmount());
            int rows = Mth.ceil((maxHealth + absorption) / 2.0F / 10.0F);
            int rowHeight = Math.max(10 - (rows - 2), 3);
            int left = graphics.guiWidth() / 2 - 91;
            int top = graphics.guiHeight() - gui.leftHeight;

            // 与原版一致地预留高度，后面的护甲条等 HUD 才不会压到血条上。
            gui.leftHeight += rows * rowHeight;
            if (rowHeight != 10) {
                gui.leftHeight += 10 - rowHeight;
            }
            int regenerationIndex = player.hasEffect(MobEffects.REGENERATION)
                    ? tick % Mth.ceil(maxHealth + 5.0F) : -1;
            RANDOM.setSeed((long) tick * 312871L);
            renderHearts(graphics, player, left, top, rowHeight, regenerationIndex,
                    maxHealth, health, absorption, highlight);
        } finally {
            RenderSystem.disableBlend();
            mc.getProfiler().pop();
        }

        event.setCanceled(true);
        notifyHealthRendered(event);
    }

    /**
     * 原版血条被取消时仍需推进其内部血量缓存，否则退出辐射后可能闪回旧血量。
     * 在空裁剪区域调用原版入口，不显示红心；恢复占位高度，由可见血条只占位一次。
     * 使用 GuiGraphics 的裁剪栈，退出时也会恢复其他 HUD 已设置的裁剪范围。
     */
    private static void synchronizeVanillaHealth(ForgeGui gui, GuiGraphics graphics) {
        int previousLeftHeight = gui.leftHeight;
        gui.setupOverlayRenderState(true, false);
        graphics.enableScissor(0, 0, 0, 0);
        try {
            gui.renderHealth(graphics.guiWidth(), graphics.guiHeight(), graphics);
        } finally {
            gui.leftHeight = previousLeftHeight;
            graphics.disableScissor();
        }
    }

    /** 与原版相同：扣血闪烁 20 tick，回血闪烁 10 tick，延迟血量保留一秒。 */
    private static boolean updateHealthState(Player player, int health, int tick) {
        long now = Util.getMillis();
        if (trackedPlayer != player || tick < lastGuiTick) {
            // 重生、切换观察玩家或 GUI 时钟重置时，从当前血量开始。
            trackedPlayer = player;
            lastHealth = health;
            displayHealth = health;
            lastHealthTime = now;
            healthBlinkTime = 0L;
        }
        lastGuiTick = tick;
        boolean highlight = healthBlinkTime > tick && (healthBlinkTime - tick) / 3L % 2L == 1L;
        if (health < lastHealth && player.invulnerableTime > 0) {
            lastHealthTime = now;
            healthBlinkTime = (long) tick + 20;
        } else if (health > lastHealth && player.invulnerableTime > 0) {
            lastHealthTime = now;
            healthBlinkTime = (long) tick + 10;
        }
        if (now - lastHealthTime > 1000L) {
            displayHealth = health;
            lastHealthTime = now;
        }
        lastHealth = health;
        return highlight;
    }

    private static void renderHearts(GuiGraphics graphics, Player player, int x, int y,
            int rowHeight, int regenerationIndex, float maxHealth, int health,
            int absorption, boolean highlight) {
        boolean hardcore = player.level().getLevelData().isHardcore();
        int textureY = hardcore ? HEART_SIZE : 0;
        int vanillaY = hardcore ? 45 : 0;
        int healthHearts = Mth.ceil((double) maxHealth / 2.0D);
        int absorptionHearts = Mth.ceil((double) absorption / 2.0D);
        int absorptionStart = healthHearts * 2;
        // 原版中毒优先于凋零；金心在凋零时仍沿用原版的黑心显示规则。
        boolean witheredAbsorption = player.hasEffect(MobEffects.WITHER) && !player.hasEffect(MobEffects.POISON);

        for (int index = healthHearts + absorptionHearts - 1; index >= 0; --index) {
            int heartX = x + index % 10 * 8;
            int heartY = y - index / 10 * rowHeight;
            if (health + absorption <= 4) {
                heartY += RANDOM.nextInt(2);
            }
            if (index < healthHearts && index == regenerationIndex) {
                heartY -= 2;
            }
            int points = index * 2;
            if (index >= healthHearts) {
                // 吸收生命的空心与金心保持原版贴图、半心及极限模式样式。
                graphics.blit(VANILLA_ICONS, heartX, heartY,
                        highlight ? 25 : 16, vanillaY, HEART_SIZE, HEART_SIZE);
                int absorbedPoints = points - absorptionStart;
                if (absorbedPoints < absorption) {
                    boolean half = absorbedPoints + 1 == absorption;
                    int u = (witheredAbsorption ? 124 : 160) + (half ? HEART_SIZE : 0);
                    graphics.blit(VANILLA_ICONS, heartX, heartY, u, vanillaY, HEART_SIZE, HEART_SIZE);
                }
            } else {
                drawHeart(graphics, heartX, heartY, textureY, highlight ? 1 : 0);
            }
            if (highlight && points < displayHealth) {
                drawHeart(graphics, heartX, heartY, textureY, points + 1 == displayHealth ? 5 : 4);
            }
            if (points < health) {
                drawHeart(graphics, heartX, heartY, textureY, points + 1 == health ? 3 : 2);
            }
        }
    }

    private static void drawHeart(GuiGraphics graphics, int x, int y, int textureY, int column) {
        graphics.blit(HEARTS, x, y, (float) (column * HEART_SIZE), (float) textureY,
                HEART_SIZE, HEART_SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    /**
     * Forge 取消 Pre 后不会自动发送 Post；参照 Mantle，绘制成功后补发一次，
     * 让监听原版血条 Post 的覆盖层（例如回血提示）仍有机会运行。
     */
    @SuppressWarnings("UnstableApiUsage")
    private static void notifyHealthRendered(RenderGuiOverlayEvent.Pre event) {
        MinecraftForge.EVENT_BUS.post(new RenderGuiOverlayEvent.Post(event.getWindow(),
                event.getGuiGraphics(), event.getPartialTick(), event.getOverlay()));
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        trackedPlayer = null;
        lastHealth = 0;
        displayHealth = 0;
        lastGuiTick = 0;
        lastHealthTime = 0L;
        healthBlinkTime = 0L;
    }
}
