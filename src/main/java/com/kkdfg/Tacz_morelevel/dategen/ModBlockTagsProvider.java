package com.kkdfg.Tacz_morelevel.dategen;

import java.util.concurrent.CompletableFuture;

import javax.annotation.Nullable;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.block.ModBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockTagsProvider extends BlockTagsProvider {

    public ModBlockTagsProvider(
            PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Tacz_MoreLevel.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.IRON_ORES).add(ModBlocks.RADIATION_IRON_ORE.get());
        tag(BlockTags.BEACON_BASE_BLOCKS).add(ModBlocks.RADIATION_IRON_BLOCK.get());
        tag(net.minecraftforge.common.Tags.Blocks.STORAGE_BLOCKS_IRON).add(ModBlocks.RADIATION_IRON_BLOCK.get());
        tag(net.minecraftforge.common.Tags.Blocks.ORES_IRON).add(ModBlocks.RADIATION_IRON_ORE.get());
        tag(BlockTags.DEAD_BUSH_MAY_PLACE_ON).add(ModBlocks.RADIATION_DIRT.get());
        tag(BlockTags.REPLACEABLE).add(ModBlocks.RADIATION_GRASS.get(), ModBlocks.RADIATION_TALL_GRASS.get(), ModBlocks.RADIATION_DEAD_GRASS.get());
        tag(BlockTags.REPLACEABLE_BY_TREES).add(ModBlocks.RADIATION_GRASS.get(), ModBlocks.RADIATION_TALL_GRASS.get(), ModBlocks.RADIATION_DEAD_GRASS.get());
        // 原版小花标签接入蜜蜂与花类配方；这里登记标签，不挂接群系生成。
        for (var entry : ModBlocks.RADIATION_PLANT_BLOCKS) {
            if (entry.get() instanceof net.minecraft.world.level.block.FlowerBlock) {
                tag(BlockTags.SMALL_FLOWERS).add(entry.get());
                tag(BlockTags.REPLACEABLE).add(entry.get());
                tag(BlockTags.REPLACEABLE_BY_TREES).add(entry.get());
            }
        }


        for (var entry : ModBlocks.RADIATION_WOOD_BLOCKS) {
            var block = entry.get();
            if (block == ModBlocks.RADIATION_LEAVES.get()) { tag(BlockTags.LEAVES).add(block); continue; }
            if (block instanceof net.minecraft.world.level.block.SaplingBlock) { tag(BlockTags.SAPLINGS).add(block); continue; }
            tag(BlockTags.MINEABLE_WITH_AXE).add(block);
            if (block instanceof net.minecraft.world.level.block.RotatedPillarBlock) {
                tag(BlockTags.LOGS).add(block); tag(BlockTags.LOGS_THAT_BURN).add(block);
            }
            if (block instanceof net.minecraft.world.level.block.SlabBlock) {
                tag(BlockTags.SLABS).add(block); tag(BlockTags.WOODEN_SLABS).add(block);
            }
            if (block instanceof net.minecraft.world.level.block.StairBlock) {
                tag(BlockTags.STAIRS).add(block); tag(BlockTags.WOODEN_STAIRS).add(block);
            }
        }
        tag(BlockTags.PLANKS).add(ModBlocks.RADIATION_PLANKS.get());
        tag(BlockTags.FENCES).add(ModBlocks.RADIATION_FENCE.get());
        tag(BlockTags.WOODEN_FENCES).add(ModBlocks.RADIATION_FENCE.get());
        tag(BlockTags.FENCE_GATES).add(ModBlocks.RADIATION_FENCE_GATE.get());
        tag(BlockTags.BUTTONS).add(ModBlocks.RADIATION_WOOD_BUTTON.get());
        tag(BlockTags.WOODEN_BUTTONS).add(ModBlocks.RADIATION_WOOD_BUTTON.get());
        tag(BlockTags.PRESSURE_PLATES).add(ModBlocks.RADIATION_WOOD_PRESSURE_PLATE.get());
        tag(BlockTags.WOODEN_PRESSURE_PLATES).add(ModBlocks.RADIATION_WOOD_PRESSURE_PLATE.get());
        tag(BlockTags.DOORS).add(ModBlocks.RADIATION_DOOR.get());
        tag(BlockTags.WOODEN_DOORS).add(ModBlocks.RADIATION_DOOR.get());
        tag(BlockTags.TRAPDOORS).add(ModBlocks.RADIATION_TRAPDOOR.get());
        tag(BlockTags.WOODEN_TRAPDOORS).add(ModBlocks.RADIATION_TRAPDOOR.get());
        // 原版树苗按泥土标签判断可种植地面；树木 JSON 自己控制自然生成位置。
        tag(BlockTags.DIRT).add(ModBlocks.RADIATION_DIRT.get(), ModBlocks.RADIATION_GRASS_BLOCK.get());


        // 只复制方块参数不会复制标签，挖掘工具及墙体连接必须单独声明。
        for (var entry : ModBlocks.RADIATION_BLOCKS) {
            var block = entry.get();
            boolean soil = block == ModBlocks.RADIATION_DIRT.get() || block == ModBlocks.RADIATION_GRASS_BLOCK.get()
                    || ModBlocks.RADIATION_SANDS.stream().anyMatch(sand -> sand.get() == block)
                    || block == ModBlocks.RADIATION_GRAVEL.get();
            tag(soil ? BlockTags.MINEABLE_WITH_SHOVEL : BlockTags.MINEABLE_WITH_PICKAXE).add(block);
            if (block instanceof net.minecraft.world.level.block.SlabBlock) tag(BlockTags.SLABS).add(block);
            if (block instanceof net.minecraft.world.level.block.StairBlock) tag(BlockTags.STAIRS).add(block);
            if (block instanceof net.minecraft.world.level.block.WallBlock) tag(BlockTags.WALLS).add(block);
        }
        tag(BlockTags.BUTTONS).add(ModBlocks.RADIATION_STONE_BUTTON.get());
        tag(BlockTags.STONE_BUTTONS).add(ModBlocks.RADIATION_STONE_BUTTON.get());
        tag(BlockTags.PRESSURE_PLATES).add(ModBlocks.RADIATION_STONE_PRESSURE_PLATE.get());
        tag(BlockTags.STONE_PRESSURE_PLATES).add(ModBlocks.RADIATION_STONE_PRESSURE_PLATE.get());
        // 沙子、枯灌木支撑与原版 #sand 配方共用同一组沙方块。
        ModBlocks.RADIATION_SANDS.forEach(sand -> {
            tag(BlockTags.SAND).add(sand.get());
            tag(BlockTags.DEAD_BUSH_MAY_PLACE_ON).add(sand.get());
        });

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(
                        ModBlocks.LANDMINE.get(),
                        ModBlocks.FROZEN_LANDMINE.get(),
                        ModBlocks.SIGNAL_SUMMONING_BLOCK.get(),
                        ModBlocks.BLACK_MARKET_CONTACT.get(),
                        ModBlocks.EXPLOSION_PROOF_STEEL_BLOCK.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL)
                .add(
                        ModBlocks.RADIATION_IRON_ORE.get(),
                        ModBlocks.RADIATION_IRON_BLOCK.get(),
                        ModBlocks.LANDMINE.get(),
                        ModBlocks.FROZEN_LANDMINE.get(),
                        ModBlocks.SIGNAL_SUMMONING_BLOCK.get());
        this.tag(BlockTags.NEEDS_IRON_TOOL).add(ModBlocks.BLACK_MARKET_CONTACT.get());
        this.tag(BlockTags.NEEDS_DIAMOND_TOOL).add(ModBlocks.EXPLOSION_PROOF_STEEL_BLOCK.get());
    }
}
