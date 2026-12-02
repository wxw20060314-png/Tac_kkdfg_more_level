package com.kkdfg.Tacz_morelevel.event;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

/**
 * {@code tacz:vector45_legendary} 传说技能：护甲破坏。
 *
 * <p>每发子弹给四件护甲各扣 {@link #EXTRA_ARMOR_DURABILITY} 点耐久，爆头时头盔再扣一份。
 * 有耐久附魔时，实际扣除为 {@code 基础值 / (等级 + 1)} 的整数。没有该附魔时除数是 1。
 * 直接改耐久，不再走原版耐久附魔的逐点概率，避免同一发算两次。
 */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Vector45LegendaryGunSkillEvents {

    public static final ResourceLocation GUN_ID =
            ResourceLocation.fromNamespaceAndPath("tacz", "vector45_legendary");

    /** 每件护甲、每发的基础额外耐久。爆头时头盔扣两份。 */
    private static final int EXTRA_ARMOR_DURABILITY = 40;

    private Vector45LegendaryGunSkillEvents() {}

    @SubscribeEvent
    public static void onGunHurtPre(EntityHurtByGunEvent.Pre event) {
        if (event.getLogicalSide() != LogicalSide.SERVER || event.isCanceled()) {
            return;
        }
        if (!GUN_ID.equals(event.getGunId())) {
            return;
        }
        Entity hurt = event.getHurtEntity();
        if (!(hurt instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        Entity attacker = event.getAttacker();
        if (attacker != null && living.is(attacker)) {
            return;
        }
        boolean headShot = event.isHeadShot();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.ARMOR) {
                continue;
            }
            int amount = EXTRA_ARMOR_DURABILITY;
            if (headShot && slot == EquipmentSlot.HEAD) {
                amount += EXTRA_ARMOR_DURABILITY;
            }
            damageArmor(living, slot, amount);
        }
    }

    /** 有耐久附魔时按 {@code base / (level + 1)} 取整。扣满则碎甲。 */
    private static void damageArmor(LivingEntity living, EquipmentSlot slot, int baseAmount) {
        ItemStack stack = living.getItemBySlot(slot);
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            return;
        }
        int unbreaking = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, stack);
        int amount = baseAmount / (unbreaking + 1);
        if (amount <= 0) {
            return;
        }
        int next = stack.getDamageValue() + amount;
        if (next < stack.getMaxDamage()) {
            stack.setDamageValue(next);
            return;
        }
        living.broadcastBreakEvent(slot);
        stack.shrink(1);
        if (stack.isEmpty()) {
            living.setItemSlot(slot, ItemStack.EMPTY);
        } else {
            stack.setDamageValue(0);
        }
    }
}
