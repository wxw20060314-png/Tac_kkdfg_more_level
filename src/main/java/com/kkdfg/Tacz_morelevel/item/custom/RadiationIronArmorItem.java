package com.kkdfg.Tacz_morelevel.item.custom;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** 辐射铁甲：防御与原版铁甲相同，每件额外提供 {@link #RADIATION_RESISTANCE_PER_PIECE} 辐射抗性。 */
public class RadiationIronArmorItem extends ArmorItem {

    public static final float RADIATION_RESISTANCE_PER_PIECE = 0.5f;

    public RadiationIronArmorItem(Type type, Properties properties) {
        super(ModArmorMaterials.RADIATION_IRON, type, properties);
    }

    public static int countEquippedPieces(LivingEntity entity) {
        int count = 0;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (stack.getItem() instanceof RadiationIronArmorItem) {
                count++;
            }
        }
        return count;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.tacz_morelevel.radiation_iron"));
    }
}
