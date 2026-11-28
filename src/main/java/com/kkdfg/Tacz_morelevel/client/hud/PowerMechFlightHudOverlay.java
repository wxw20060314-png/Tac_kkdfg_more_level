package com.kkdfg.Tacz_morelevel.client.hud;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.item.custom.PowerMechBulletproofArmorItem;
import com.kkdfg.Tacz_morelevel.item.custom.PowerMechFlightState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 动力机甲飞行能量 HUD：穿戴动力胸甲时显示。先绘内条（7×40，自下而上按能量比例填充），再绘外框（9×42，中间透明）。
 * 贴图按原始像素 1:1 绘制，不缩放。布局常量与 {@link #marginRight}、{@link #anchorYFraction}、{@link #alpha} 可在外部调整。
 */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class PowerMechFlightHudOverlay {

    public static final int FRAME_WIDTH = 9;
    public static final int FRAME_HEIGHT = 42;
    public static final int BAR_WIDTH = 7;
    public static final int BAR_HEIGHT = 40;
    public static final int BAR_INSET_X = (FRAME_WIDTH - BAR_WIDTH) / 2;
    public static final int BAR_INSET_Y = (FRAME_HEIGHT - BAR_HEIGHT) / 2;

    /** 距屏幕右缘的 GUI 像素距离。 */
    public static int marginRight = 8;

    /** 垂直锚点：0 = 顶，1 = 底；外框中心对齐该比例位置。 */
    public static float anchorYFraction = 0.5f;

    public static float alpha = 1.0f;

    private static final ResourceLocation FLIGHT_FRAME =
            ResourceLocation.fromNamespaceAndPath(
                    Tacz_MoreLevel.MOD_ID, "textures/gui/power_mech/flight_frame.png");
    private static final ResourceLocation FLIGHT_BAR =
            ResourceLocation.fromNamespaceAndPath(
                    Tacz_MoreLevel.MOD_ID, "textures/gui/power_mech/flight_bar.png");
    private static final ResourceLocation BLACK_FLIGHT_FRAME =
            ResourceLocation.fromNamespaceAndPath(
                    Tacz_MoreLevel.MOD_ID, "textures/gui/black_power_mech/flight_frame.png");
    private static final ResourceLocation BLACK_FLIGHT_BAR =
            ResourceLocation.fromNamespaceAndPath(
                    Tacz_MoreLevel.MOD_ID, "textures/gui/black_power_mech/flight_bar.png");

    private PowerMechFlightHudOverlay() {}

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null) {
            return;
        }
        if (!PowerMechFlightState.hasChestplate(mc.player)) {
            return;
        }
        ItemStack chest = mc.player.getItemBySlot(EquipmentSlot.CHEST);
        boolean black =
                chest.getItem() instanceof PowerMechBulletproofArmorItem armor
                        && "black_power_mech_bulletproof".equals(armor.skin());
        render(
                event.getGuiGraphics(),
                mc.getWindow().getGuiScaledWidth(),
                mc.getWindow().getGuiScaledHeight(),
                PowerMechFlightState.getFlightEnergyRatio(mc.player),
                black ? BLACK_FLIGHT_FRAME : FLIGHT_FRAME,
                black ? BLACK_FLIGHT_BAR : FLIGHT_BAR);
    }

    public static void render(
            GuiGraphics graphics, int screenWidth, int screenHeight, float energyRatio) {
        render(graphics, screenWidth, screenHeight, energyRatio, FLIGHT_FRAME, FLIGHT_BAR);
    }

    public static void render(
            GuiGraphics graphics,
            int screenWidth,
            int screenHeight,
            float energyRatio,
            ResourceLocation frame,
            ResourceLocation bar) {
        int frameX = screenWidth - marginRight - FRAME_WIDTH;
        int frameY = (int) (screenHeight * anchorYFraction) - FRAME_HEIGHT / 2;

        int clipX = frameX + BAR_INSET_X;
        int clipY = frameY + BAR_INSET_Y;
        int fillHeight = Mth.ceil(BAR_HEIGHT * Mth.clamp(energyRatio, 0.0f, 1.0f));

        graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        if (fillHeight > 0) {
            int fillTop = clipY + BAR_HEIGHT - fillHeight;
            graphics.enableScissor(clipX, fillTop, clipX + BAR_WIDTH, clipY + BAR_HEIGHT);
            graphics.blit(
                    bar,
                    clipX,
                    clipY,
                    0,
                    0,
                    BAR_WIDTH,
                    BAR_HEIGHT,
                    BAR_WIDTH,
                    BAR_HEIGHT);
            graphics.disableScissor();
        }
        graphics.blit(
                frame,
                frameX,
                frameY,
                0,
                0,
                FRAME_WIDTH,
                FRAME_HEIGHT,
                FRAME_WIDTH,
                FRAME_HEIGHT);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
