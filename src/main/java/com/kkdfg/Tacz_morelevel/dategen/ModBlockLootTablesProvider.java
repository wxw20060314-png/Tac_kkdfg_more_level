package com.kkdfg.Tacz_morelevel.dategen;

import com.kkdfg.Tacz_morelevel.block.ModBlocks;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;

public class ModBlockLootTablesProvider extends BlockLootSubProvider {

    public ModBlockLootTablesProvider() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {

        // 单格花直接掉自身；草丛继续使用下面各自的剪刀/种子规则。
        for (var entry : ModBlocks.RADIATION_PLANT_BLOCKS) {
            if (entry.get() instanceof net.minecraft.world.level.block.FlowerBlock) dropSelf(entry.get());
        }

        // 不走 dropSelf：剪刀采集植物，普通破坏保留原版种子/木棍概率。
        add(ModBlocks.RADIATION_GRASS.get(), createGrassDrops(ModBlocks.RADIATION_GRASS.get()));
        add(ModBlocks.RADIATION_TALL_GRASS.get(), createDoublePlantWithSeedDrops(
                ModBlocks.RADIATION_TALL_GRASS.get(), ModBlocks.RADIATION_GRASS.get()));
        add(ModBlocks.RADIATION_DEAD_GRASS.get(), createShearsDispatchTable(ModBlocks.RADIATION_DEAD_GRASS.get(),
                applyExplosionDecay(ModBlocks.RADIATION_DEAD_GRASS.get(), LootItem.lootTableItem(Items.STICK)
                        .apply(net.minecraft.world.level.storage.loot.functions.SetItemCountFunction.setCount(
                                net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(0, 2))))));


        for (var entry : ModBlocks.RADIATION_WOOD_BLOCKS) {
            Block block = entry.get();
            if (block instanceof SlabBlock) add(block, createSlabItemTable(block));
            else if (block instanceof net.minecraft.world.level.block.DoorBlock) add(block, createDoorTable(block));
            else if (block == ModBlocks.RADIATION_LEAVES.get()) {
                add(block, createLeavesDrops(block, ModBlocks.RADIATION_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
            } else dropSelf(block);
        }

        this.dropSelf(ModBlocks.LANDMINE.get());
        this.dropSelf(ModBlocks.FROZEN_LANDMINE.get());
        this.dropSelf(ModBlocks.SIGNAL_SUMMONING_BLOCK.get());
        this.dropSelf(ModBlocks.BLACK_MARKET_CONTACT.get());
        this.dropSelf(ModBlocks.LIMITED_SPAWNER.get());
        this.dropSelf(ModBlocks.EXPLOSION_PROOF_STEEL_BLOCK.get());

        // 原版语义：精准采集保留石头；双台阶掉两个；砂砾受时运影响掉燧石。
        for (var entry : ModBlocks.RADIATION_BLOCKS) {
            Block block = entry.get();
            if (block == ModBlocks.RADIATION_IRON_ORE.get()) {
                // 原版矿石掉落方法同时处理精准采集、时运和爆炸衰减。
                add(block, createOreDrop(block, com.kkdfg.Tacz_morelevel.item.ModItems.RAW_RADIATION_IRON.get()));
            } else if (block == ModBlocks.RADIATION_STONE.get()) {
                add(block, createSingleItemTableWithSilkTouch(block, ModBlocks.RADIATION_COBBLESTONE.get()));
            } else if (block == ModBlocks.RADIATION_GRASS_BLOCK.get()) {
                // 地表遵循草方块掉落：精准采集自身，否则掉辐射泥土。
                add(block, createSingleItemTableWithSilkTouch(block, ModBlocks.RADIATION_DIRT.get()));
            } else if (block instanceof SlabBlock) {
                add(block, createSlabItemTable(block));
            } else if (block == ModBlocks.RADIATION_GRAVEL.get()) {
                add(block, createSilkTouchDispatchTable(block, applyExplosionCondition(block,
                        LootItem.lootTableItem(Items.FLINT)
                                .when(BonusLevelTableCondition.bonusLevelFlatChance(Enchantments.BLOCK_FORTUNE,
                                        0.1F, 0.14285715F, 0.25F, 1.0F))
                                .otherwise(LootItem.lootTableItem(block)))));
            } else dropSelf(block);
        }

    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return java.util.stream.Stream.concat(
                java.util.stream.Stream.concat(ModBlocks.RADIATION_BLOCKS.stream(),
                        java.util.stream.Stream.concat(ModBlocks.RADIATION_WOOD_BLOCKS.stream(),
                                ModBlocks.RADIATION_PLANT_BLOCKS.stream())).map(entry -> entry.get()),
                java.util.stream.Stream.of(
                ModBlocks.LANDMINE.get(),
                ModBlocks.FROZEN_LANDMINE.get(),
                ModBlocks.SIGNAL_SUMMONING_BLOCK.get(),
                ModBlocks.BLACK_MARKET_CONTACT.get(),
                ModBlocks.LIMITED_SPAWNER.get(),
                ModBlocks.EXPLOSION_PROOF_STEEL_BLOCK.get())).toList();
    }
}
