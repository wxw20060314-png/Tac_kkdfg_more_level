package com.kkdfg.Tacz_morelevel.client;

import com.kkdfg.Tacz_morelevel.Config;
import com.kkdfg.Tacz_morelevel.config.ArmorConfig;
import com.kkdfg.Tacz_morelevel.config.BossConfig;
import com.kkdfg.Tacz_morelevel.config.ClientRenderConfig;
import com.kkdfg.Tacz_morelevel.config.NpcConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Cloth Config 屏（对照官方：ConfigBuilder → Category → EntryBuilder → setSavingRunnable）。
 * 全局：血量 / 移速 / moveTo / strafe（NPC+Boss）、装备掉落页、对玩家伤害、玩家对四基类伤害与 1–8 档防弹参数。
 */
public final class ClothConfigScreens {
    private ClothConfigScreens() {}

    /**
     * 模组列表 Config 按钮。在模组构造里用注入的 {@link FMLJavaModLoadingContext}
     * 调 {@code registerExtensionPoint}（勿用已过时的 {@code ModLoadingContext.get()}）。
     */
    public static void register(FMLJavaModLoadingContext context) {
        context.registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () ->
                        new ConfigScreenHandler.ConfigScreenFactory(
                                (minecraft, parent) -> create(parent)));
    }

    /** 每次打开新建 builder（官方要求）。 */
    public static Screen create(Screen parent) {
        ConfigBuilder builder =
                ConfigBuilder.create()
                        .setParentScreen(parent)
                        .setTitle(Component.translatable("config.tacz_morelevel.title"));

        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory npc = builder.getOrCreateCategory(Component.translatable("config.tacz_morelevel.category.npc"));
        addAbPair(
                npc,
                entries,
                "config.tacz_morelevel.npc.max_health",
                "config.tacz_morelevel.tooltip.max_health",
                NpcConfig.maxHealthOffsetA(),
                NpcConfig.maxHealthScaleB());
        addAbPair(
                npc,
                entries,
                "config.tacz_morelevel.npc.movement_speed",
                "config.tacz_morelevel.tooltip.movement_speed",
                NpcConfig.movementSpeedOffsetA(),
                NpcConfig.movementSpeedScaleB());
        addAbPair(
                npc,
                entries,
                "config.tacz_morelevel.npc.gun_goal_speed",
                "config.tacz_morelevel.tooltip.gun_goal_speed",
                NpcConfig.gunGoalSpeedModifierOffsetA(),
                NpcConfig.gunGoalSpeedModifierScaleB());
        addAbPair(
                npc,
                entries,
                "config.tacz_morelevel.npc.gun_strafe_speed",
                "config.tacz_morelevel.tooltip.gun_strafe_speed",
                NpcConfig.gunStrafeSpeedModifierOffsetA(),
                NpcConfig.gunStrafeSpeedModifierScaleB());

        ConfigCategory boss =
                builder.getOrCreateCategory(Component.translatable("config.tacz_morelevel.category.boss"));
        addAbPair(
                boss,
                entries,
                "config.tacz_morelevel.boss.max_health",
                "config.tacz_morelevel.tooltip.max_health",
                BossConfig.maxHealthOffsetA(),
                BossConfig.maxHealthScaleB());
        addAbPair(
                boss,
                entries,
                "config.tacz_morelevel.boss.movement_speed",
                "config.tacz_morelevel.tooltip.movement_speed",
                BossConfig.movementSpeedOffsetA(),
                BossConfig.movementSpeedScaleB());
        addAbPair(
                boss,
                entries,
                "config.tacz_morelevel.boss.gun_goal_speed",
                "config.tacz_morelevel.tooltip.gun_goal_speed",
                BossConfig.gunGoalSpeedModifierOffsetA(),
                BossConfig.gunGoalSpeedModifierScaleB());
        addAbPair(
                boss,
                entries,
                "config.tacz_morelevel.boss.gun_strafe_speed",
                "config.tacz_morelevel.tooltip.gun_strafe_speed",
                BossConfig.gunStrafeSpeedModifierOffsetA(),
                BossConfig.gunStrafeSpeedModifierScaleB());

        ConfigCategory drops =
                builder.getOrCreateCategory(Component.translatable("config.tacz_morelevel.category.drops"));
        addEquipmentDrop(
                drops,
                entries,
                "config.tacz_morelevel.npc.equipment_drop",
                "config.tacz_morelevel.tooltip.npc_equipment_drop",
                Config.equipmentDropChanceSpec());
        addEquipmentDrop(
                drops, entries, "config.tacz_morelevel.boss.war_machine_equipment_drop", BossConfig.warMachineEquipmentDropChance());
        addEquipmentDrop(
                drops, entries, "config.tacz_morelevel.boss.bomb_baby_equipment_drop", BossConfig.bombBabyEquipmentDropChance());
        addEquipmentDrop(
                drops, entries, "config.tacz_morelevel.boss.annihilator_equipment_drop", BossConfig.annihilatorEquipmentDropChance());
        addEquipmentDrop(
                drops, entries, "config.tacz_morelevel.boss.punisher_equipment_drop", BossConfig.punisherEquipmentDropChance());
        addEquipmentDrop(
                drops,
                entries,
                "config.tacz_morelevel.boss.mechanical_cowboy_equipment_drop",
                BossConfig.mechanicalCowboyEquipmentDropChance());
        addEquipmentDrop(
                drops, entries, "config.tacz_morelevel.boss.scorpion_equipment_drop", BossConfig.scorpionEquipmentDropChance());
        addEquipmentDrop(
                drops, entries, "config.tacz_morelevel.boss.lev_marshal_equipment_drop", BossConfig.levMarshalEquipmentDropChance());
        addEquipmentDrop(
                drops, entries, "config.tacz_morelevel.boss.bomb_sight_equipment_drop", BossConfig.bombSightEquipmentDropChance());
        addEquipmentDrop(
                drops,
                entries,
                "config.tacz_morelevel.boss.ceiling_duel_equipment_drop",
                "config.tacz_morelevel.tooltip.ceiling_duel_equipment_drop",
                BossConfig.ceilingDuelEquipmentDropChance());
        addEquipmentDrop(
                drops,
                entries,
                "config.tacz_morelevel.npc.mysterious_merchant_equipment_drop",
                NpcConfig.mysteriousMerchantEquipmentDropChance());

        ConfigCategory armor =
                builder.getOrCreateCategory(Component.translatable("config.tacz_morelevel.category.armor"));
        for (int level = 1; level <= ArmorConfig.BULLETPROOF_TIER_COUNT; level++) {
            addArmorTierValue(
                    armor, entries, level, "bulletproof", ArmorConfig.totalBulletproof(level));
            addArmorTierValue(
                    armor, entries, level, "pen_reduction", ArmorConfig.totalPenReduction(level));
        }

        ConfigCategory rendering =
                builder.getOrCreateCategory(Component.translatable("config.tacz_morelevel.category.rendering"));
        rendering.addEntry(
                entries.startBooleanToggle(
                                Component.translatable("config.tacz_morelevel.rendering.armor_distance_culling"),
                                ClientRenderConfig.ARMOR_DISTANCE_CULLING_ENABLED.get())
                        .setDefaultValue(ClientRenderConfig.ARMOR_DISTANCE_CULLING_ENABLED.getDefault())
                        .setTooltip(Component.translatable("config.tacz_morelevel.tooltip.rendering.armor_distance_culling"))
                        .setSaveConsumer(ClientRenderConfig.ARMOR_DISTANCE_CULLING_ENABLED::set)
                        .build());
        rendering.addEntry(
                entries.startIntField(
                                Component.translatable("config.tacz_morelevel.rendering.max_armor_render_distance"),
                                ClientRenderConfig.MAX_ARMOR_RENDER_DISTANCE.get())
                        .setDefaultValue(ClientRenderConfig.MAX_ARMOR_RENDER_DISTANCE.getDefault())
                        .setMin(0)
                        .setMax(256)
                        .setTooltip(Component.translatable("config.tacz_morelevel.tooltip.rendering.max_armor_render_distance"))
                        .setSaveConsumer(ClientRenderConfig.MAX_ARMOR_RENDER_DISTANCE::set)
                        .build());

        ConfigCategory general =
                builder.getOrCreateCategory(Component.translatable("config.tacz_morelevel.category.general"));
        ForgeConfigSpec.DoubleValue damageScale = Config.npcOutgoingDamageToPlayerScaleSpec();
        general.addEntry(
                entries.startDoubleField(
                                Component.translatable("config.tacz_morelevel.npc_outgoing_damage"),
                                damageScale.get())
                        .setDefaultValue(damageScale.getDefault())
                        .setMin(0.01D)
                        .setMax(100.0D)
                        .setTooltip(Component.translatable("config.tacz_morelevel.tooltip.npc_outgoing_damage"))
                        .setSaveConsumer(damageScale::set)
                        .build());
        addPlayerDamageScale(general, entries, "soldier", Config.playerDamageToSoldierScaleSpec());
        addPlayerDamageScale(general, entries, "neutral", Config.playerDamageToNeutralNpcScaleSpec());
        addPlayerDamageScale(general, entries, "slime", Config.playerDamageToSlimeScaleSpec());
        addPlayerDamageScale(general, entries, "friend", Config.playerDamageToFriendScaleSpec());

        // 官方：条目 set 后 saving runnable 调 ForgeConfigSpec.save()
        builder.setSavingRunnable(
                () -> {
                    NpcConfig.SPEC.save();
                    BossConfig.SPEC.save();
                    ArmorConfig.SPEC.save();
                    ClientRenderConfig.SPEC.save();
                    Config.SPEC.save();
                    NpcConfig.applyLoadedValues();
                    BossConfig.applyLoadedValues();
                    ArmorConfig.applyLoadedValues();
                    ClientRenderConfig.applyLoadedValues();
                    Config.applyLoadedValues();
                });

        return builder.build();
    }

    private static void addPlayerDamageScale(
            ConfigCategory category,
            ConfigEntryBuilder entries,
            String kind,
            ForgeConfigSpec.DoubleValue value) {
        category.addEntry(
                entries.startDoubleField(
                                Component.translatable("config.tacz_morelevel.player_damage." + kind),
                                value.get())
                        .setDefaultValue(value.getDefault())
                        .setMin(0.01D)
                        .setMax(100.0D)
                        .setTooltip(Component.translatable("config.tacz_morelevel.tooltip.player_damage." + kind))
                        .setSaveConsumer(value::set)
                        .build());
    }

    private static void addArmorTierValue(
            ConfigCategory category,
            ConfigEntryBuilder entries,
            int level,
            String parameter,
            ForgeConfigSpec.DoubleValue value) {
        category.addEntry(
                entries.startDoubleField(
                                Component.translatable("config.tacz_morelevel.armor." + parameter, level),
                                value.get())
                        .setDefaultValue(value.getDefault())
                        .setMin(0.001D)
                        .setMax(0.999D)
                        .setTooltip(Component.translatable("config.tacz_morelevel.tooltip.armor." + parameter))
                        .setSaveConsumer(value::set)
                        .build());
    }

    private static void addEquipmentDrop(
            ConfigCategory category,
            ConfigEntryBuilder entries,
            String nameKey,
            ForgeConfigSpec.DoubleValue value) {
        addEquipmentDrop(
                category, entries, nameKey, "config.tacz_morelevel.tooltip.boss_equipment_drop", value);
    }

    private static void addEquipmentDrop(
            ConfigCategory category,
            ConfigEntryBuilder entries,
            String nameKey,
            String tooltipKey,
            ForgeConfigSpec.DoubleValue value) {
        category.addEntry(
                entries.startDoubleField(Component.translatable(nameKey), value.get())
                        .setDefaultValue(value.getDefault())
                        .setMin(0.0D)
                        .setMax(1.0D)
                        .setTooltip(Component.translatable(tooltipKey))
                        .setSaveConsumer(value::set)
                        .build());
    }

    private static void addAbPair(
            ConfigCategory category,
            ConfigEntryBuilder entries,
            String nameKey,
            String tooltipKey,
            ForgeConfigSpec.DoubleValue offsetA,
            ForgeConfigSpec.DoubleValue scaleB) {
        category.addEntry(
                entries.startDoubleField(
                                Component.translatable(nameKey + ".offset_a"), offsetA.get())
                        .setDefaultValue(offsetA.getDefault())
                        .setMin(-1000.0D)
                        .setMax(1000.0D)
                        .setTooltip(Component.translatable(tooltipKey))
                        .setSaveConsumer(offsetA::set)
                        .build());
        category.addEntry(
                entries.startDoubleField(
                                Component.translatable(nameKey + ".scale_b"), scaleB.get())
                        .setDefaultValue(scaleB.getDefault())
                        .setMin(-1000.0D)
                        .setMax(1000.0D)
                        .setTooltip(Component.translatable(tooltipKey))
                        .setSaveConsumer(scaleB::set)
                        .build());
    }
}
