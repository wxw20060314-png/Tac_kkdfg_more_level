package com.kkdfg.Tacz_morelevel.client.guide;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GuideClient {
    private GuideClient() {}

    @SubscribeEvent
    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(GuideResources.INSTANCE);
    }

    public static void openDefault() { open(GuideResources.DEFAULT_BOOK); }

    public static void open(ResourceLocation book) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) minecraft.setScreen(new GuideScreen(book));
    }
}
