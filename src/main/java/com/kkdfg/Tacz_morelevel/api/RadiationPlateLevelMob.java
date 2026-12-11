package com.kkdfg.Tacz_morelevel.api;

import com.kkdfg.Tacz_morelevel.block.custom.WarPortalBlock;
import com.kkdfg.Tacz_morelevel.item.ModItems;
import com.kkdfg.Tacz_morelevel.item.custom.BulletproofArmor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 战争之地生成装备时，给防弹甲的空插槽装辐射抗板。已有护板的槽不覆盖。
 * 等级 1 初级，2 中级，3 高级；安装时夹到 1–3。
 */
public interface RadiationPlateLevelMob {

    /** 基类默认初级板。 */
    default int radiationPlateLevel() {
        return 1;
    }

    /** 穿甲完成后调用。不在战争之地、不是防弹甲、或插槽已有护板时跳过。 */
    default void installEmptyRadiationPlates() {
        if (!(this instanceof LivingEntity entity)
                || entity.level() == null
                || !entity.level().dimension().equals(WarPortalBlock.WAR_ZONE)) {
            return;
        }
        ItemStack plate = new ItemStack(plateForLevel(Mth.clamp(this.radiationPlateLevel(), 1, 3)));
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.ARMOR) {
                continue;
            }
            ItemStack armor = entity.getItemBySlot(slot);
            int slots = BulletproofArmor.pluginSlotCount(armor);
            for (int i = 0; i < slots; i++) {
                if (!BulletproofArmor.getPlugin(armor, i).isEmpty()
                        || !BulletproofArmor.mayInsertPlugin(armor, plate)) {
                    continue;
                }
                BulletproofArmor.setPlugin(armor, i, plate.copy());
            }
        }
    }

    private static Item plateForLevel(int level) {
        return switch (level) {
            case 2 -> ModItems.RADIATION_RESIST_ARMOR_PLATE_MEDIUM.get();
            case 3 -> ModItems.RADIATION_RESIST_ARMOR_PLATE_ADVANCED.get();
            default -> ModItems.RADIATION_RESIST_ARMOR_PLATE_JUNIOR.get();
        };
    }
}
