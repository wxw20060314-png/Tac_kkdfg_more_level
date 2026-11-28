package com.kkdfg.Tacz_morelevel.item.custom;

import com.kkdfg.Tacz_morelevel.item.client.ModGeoItemClientExtensions;
import com.kkdfg.Tacz_morelevel.item.client.PowerMechFlightAnimationController;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 动力机甲防弹套：继承 {@link BulletproofArmor}，TaCZ 防弹档位 7；Gecko 模型见 {@code geo/armor/power_mech_bulletproof.geo.json}。
 *
 * <p>每件传说技能：一、爆炸减伤见 {@code armor.toml} {@code explosionReductionPerPiece.powerMech}（默认
 * {@link #EXPLOSION_REDUCTION_PER_PIECE}；运行时 {@link ExplosionArmorReduction}）；二、全套「过载」（见 {@link com.kkdfg.Tacz_morelevel.armor.skill.power_mech.PowerMechLegendarySkills}）。
 * <p>飞行能量存于胸甲 NBT，见 {@link com.kkdfg.Tacz_morelevel.event.PowerMechFlightEvents}、{@link PowerMechFlightState}。
 * <p>全套夜视：按键开关，见 {@link com.kkdfg.Tacz_morelevel.armor.skill.ArmorNightVisionHandler}。
 */
public class PowerMechBulletproofArmorItem extends BulletproofArmor implements GeoItem {

    /**
     * 同一类护甲的两套数值。皮肤、能量上限、每件回复跟物品走，胸甲栈上的物品就是这一套。
     */
    public enum Kind {
        POWER_MECH("power_mech_bulletproof", 2000, 1, 1.0F, 1.0F),
        BLACK("black_power_mech_bulletproof", 3000, 2, 1.2F, 1.5F);

        private final String skin;
        private final int flightEnergyMax;
        private final int flightRegenPerPiece;
        private final float playerFlightScale;
        private final float warMachineFlightScale;

        Kind(
                String skin,
                int flightEnergyMax,
                int flightRegenPerPiece,
                float playerFlightScale,
                float warMachineFlightScale) {
            this.skin = skin;
            this.flightEnergyMax = flightEnergyMax;
            this.flightRegenPerPiece = flightRegenPerPiece;
            this.playerFlightScale = playerFlightScale;
            this.warMachineFlightScale = warMachineFlightScale;
        }

        public String skin() {
            return this.skin;
        }

        public int flightEnergyMax() {
            return this.flightEnergyMax;
        }

        public int flightRegenPerPiece() {
            return this.flightRegenPerPiece;
        }

        public float playerFlightScale() {
            return this.playerFlightScale;
        }

        public float warMachineFlightScale() {
            return this.warMachineFlightScale;
        }
    }

    public static final String FLIGHT_ENERGY_TAG = "FlightEnergy";

    /** 金色套上限，与 {@link Kind#POWER_MECH} 相同。Boss 仍读这个常量。 */
    public static final int FLIGHT_ENERGY_MAX = Kind.POWER_MECH.flightEnergyMax();
    public static final float FALL_REDUCTION_BOOTS = 1.0f;
    public static final int FLIGHT_DRAIN_PER_TICK = 8;

    /** 金色套每件回复，与 {@link Kind#POWER_MECH} 相同。Boss 仍读这个常量。 */
    public static final int FLIGHT_REGEN_PER_PIECE = Kind.POWER_MECH.flightRegenPerPiece();

    /** 能量高于该比例时，飞行速度与消耗按 {@link #SPEED_PERSENT} 倍率放大。 */
    public static final float FLIGHT_SPEED_ENERGY_THRESHOLD = 0.2f;

    public static final float SPEED_PERSENT = 1f;

    /** 动力机甲基础飞行速度（原版默认 0.05）；实际速度 = 此值 × {@link #getFlightSpeedMultiplier(ItemStack, int)}。 */
    public static final float FLIGHT_SPEED = 0.025f;

    /** 每件爆炸伤害减免比例（传说技能一）。 */
    public static final float EXPLOSION_REDUCTION_PER_PIECE = 0.08f;

    public static final int FULL_SET_PIECES = 4;

    /** 传说技能二「过载」消耗胸甲能量。 */
    public static final int OVERLOAD_ENERGY_COST = 2000;

    /** 过载：伤害吸收 IV，持续 20 秒。 */
    public static final int OVERLOAD_ABSORPTION_DURATION_TICKS = 20 * 10;

    /** 伤害吸收等级 IV → amplifier 3。 */
    public static final int OVERLOAD_ABSORPTION_AMPLIFIER = 1;

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Kind kind;

    public PowerMechBulletproofArmorItem(ArmorItem.Type type, Properties properties) {
        this(type, properties, Kind.POWER_MECH);
    }

    public PowerMechBulletproofArmorItem(ArmorItem.Type type, Properties properties, Kind kind) {
        super(ModArmorMaterials.SEVENTH_BULLETPROOF, type, properties);
        this.kind = kind;
        this.setLevel(7);
    }

    public String skin() {
        return this.kind.skin();
    }

    public static boolean isBlackChest(LivingEntity entity) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        return chest.getItem() instanceof PowerMechBulletproofArmorItem item && item.kind == Kind.BLACK;
    }

    public static int countEquippedPieces(LivingEntity entity) {
        int n = 0;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (stack.getItem() instanceof PowerMechBulletproofArmorItem) {
                n++;
            }
        }
        return n;
    }

    public static boolean hasFullSet(LivingEntity entity) {
        return countEquippedPieces(entity) >= FULL_SET_PIECES;
    }

    public static int getFlightEnergy(ItemStack chestStack) {
        if (!(chestStack.getItem() instanceof PowerMechBulletproofArmorItem)) {
            return 0;
        }
        int max = flightEnergyMax(chestStack);
        if (!chestStack.hasTag()) {
            chestStack.setTag(new CompoundTag());
        }
        CompoundTag tag = chestStack.getTag();
        if (tag != null && !tag.contains(FLIGHT_ENERGY_TAG)) {
            tag.putInt(FLIGHT_ENERGY_TAG, max);
        }
        return tag == null ? max : Mth.clamp(tag.getInt(FLIGHT_ENERGY_TAG), 0, max);
    }

    public static void setFlightEnergy(ItemStack chestStack, int energy) {
        if (!(chestStack.getItem() instanceof PowerMechBulletproofArmorItem)) {
            return;
        }
        chestStack.getOrCreateTag().putInt(FLIGHT_ENERGY_TAG, Mth.clamp(energy, 0, flightEnergyMax(chestStack)));
    }

    public static int flightEnergyMax(ItemStack chestStack) {
        return kindOf(chestStack).flightEnergyMax();
    }

    public static int flightRegenPerPiece(ItemStack chestStack) {
        return kindOf(chestStack).flightRegenPerPiece();
    }

    /** 本 tick 回复：胸甲 {@link Kind} 的每件回复 × 件数。 */
    public static int flightRegen(ItemStack chestStack, int pieces) {
        if (pieces <= 0) {
            return 0;
        }
        return flightRegenPerPiece(chestStack) * pieces;
    }

    /**
     * 按当前能量占这件胸甲上限的比例计算飞行速度/消耗倍率。
     * 低于 {@link #FLIGHT_SPEED_ENERGY_THRESHOLD} 时为 1。
     */
    public static float getFlightSpeedMultiplier(ItemStack chestStack, int energy) {
        float percent = energy / (float) flightEnergyMax(chestStack);
        if (percent < FLIGHT_SPEED_ENERGY_THRESHOLD) {
            return 1f;
        }
        float t = percent / FLIGHT_SPEED_ENERGY_THRESHOLD * SPEED_PERSENT;
        return t * t;
    }

    public static float playerFlightScale(ItemStack chestStack) {
        return kindOf(chestStack).playerFlightScale();
    }

    public static float warMachineFlightScale(ItemStack chestStack) {
        return kindOf(chestStack).warMachineFlightScale();
    }

    /** 玩家本 tick 飞行消耗：{@code ceil(8 × 能量倍率 × 胸甲玩家倍率)}。 */
    public static int flightDrain(ItemStack chestStack, float energyMultiplier) {
        return Mth.ceil(FLIGHT_DRAIN_PER_TICK * energyMultiplier * playerFlightScale(chestStack));
    }

    /** 战争机器本 tick 飞行消耗：{@code ceil(8 × 胸甲战争机器倍率)}。 */
    public static int warMachineFlightDrain(ItemStack chestStack) {
        return Mth.ceil(FLIGHT_DRAIN_PER_TICK * warMachineFlightScale(chestStack));
    }

    public static float getFlightSpeed(ItemStack chestStack, int energy) {
        return FLIGHT_SPEED * getFlightSpeedMultiplier(chestStack, energy) * playerFlightScale(chestStack);
    }

    private static Kind kindOf(ItemStack chestStack) {
        if (chestStack.getItem() instanceof PowerMechBulletproofArmorItem item) {
            return item.kind;
        }
        return Kind.POWER_MECH;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ModGeoItemClientExtensions.registerPowerMechBulletproofArmor(consumer);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(
                new AnimationController<>(this, "flight", 0, PowerMechFlightAnimationController::tick));
        controllers.add(
                new AnimationController<>(this, "idle", 10, state -> {
                    state.setAnimation(IDLE);
                    return PlayState.CONTINUE;
                }));
    }

    @Override
    public void appendHoverText(
            ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        boolean black = this.kind == Kind.BLACK;
        Style style = Style.EMPTY.withColor(black ? ChatFormatting.GRAY : ChatFormatting.GOLD);
        String key = black ? "black_power_mech_bulletproof" : "power_mech_bulletproof";
        tooltip.add(
                Component.translatable("tooltip.tacz_morelevel." + key + ".legendary")
                        .withStyle(style));
        tooltip.add(
                Component.translatable("tooltip.tacz_morelevel." + key + ".overload")
                        .withStyle(style));
        tooltip.add(
                Component.translatable(
                                "tooltip.tacz_morelevel.bulletproof_level",
                                TieredBulletproofGeoArmorItem.toRomanNumeral(this.getLevel()))
                        .withStyle(style));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
