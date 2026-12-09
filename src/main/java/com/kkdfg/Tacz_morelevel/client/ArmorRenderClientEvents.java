package com.kkdfg.Tacz_morelevel.client;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.config.ClientRenderConfig;
import com.kkdfg.Tacz_morelevel.item.custom.BulletproofArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.event.GeoRenderEvent;

@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ArmorRenderClientEvents {
    private ArmorRenderClientEvents() {}

    @SubscribeEvent
    public static void onArmorRender(GeoRenderEvent.Armor.Pre event) {
        double maxDistanceSquared = ClientRenderConfig.armorRenderDistanceSquared();
        if (maxDistanceSquared < 0.0D) {
            return;
        }

        ItemStack stack = event.getItemStack();
        if (stack == null || !(stack.getItem() instanceof BulletproofArmor)) {
            return;
        }
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId == null || !Tacz_MoreLevel.MOD_ID.equals(itemId.getNamespace())) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Entity entity = event.getEntity();
        if (mc.player == null || entity == null || entity == mc.player || entity.level() != mc.player.level()) {
            return;
        }
        // GUI previews can use the current Level without being registered as world entities.
        // Compare object identity as a preview's numeric ID alone is not sufficient.
        if (entity.level().getEntity(entity.getId()) != entity) {
            return;
        }

        if (maxDistanceSquared == 0.0D || mc.player.distanceToSqr(entity) > maxDistanceSquared) {
            event.setCanceled(true);
        }
    }
}
