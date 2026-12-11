package com.kkdfg.Tacz_morelevel.dategen;

import java.util.concurrent.CompletableFuture;

import javax.annotation.Nullable;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;

import com.kkdfg.Tacz_morelevel.item.ModItems;
import com.kkdfg.Tacz_morelevel.tag.ModItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModItemTagsProvider extends ItemTagsProvider {

    public ModItemTagsProvider(
            PackOutput packOutput,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            CompletableFuture<TagLookup<Block>> blockTags,
            @Nullable ExistingFileHelper existingFileHelper) {
        super(packOutput, lookupProvider, blockTags, Tacz_MoreLevel.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        copy(net.minecraft.tags.BlockTags.IRON_ORES, ItemTags.IRON_ORES);
        copy(net.minecraftforge.common.Tags.Blocks.ORES_IRON, net.minecraftforge.common.Tags.Items.ORES_IRON);
        tag(net.minecraftforge.common.Tags.Items.RAW_MATERIALS_IRON).add(ModItems.RAW_RADIATION_IRON.get());
        tag(net.minecraftforge.common.Tags.Items.INGOTS_IRON).add(ModItems.RADIATION_IRON_INGOT.get());
        copy(net.minecraftforge.common.Tags.Blocks.STORAGE_BLOCKS_IRON, net.minecraftforge.common.Tags.Items.STORAGE_BLOCKS_IRON);
        ModItems.RADIATION_IRON_ARMOR_ITEMS.forEach(item -> tag(ItemTags.TRIMMABLE_ARMOR).add(item.get()));
        copy(net.minecraft.tags.BlockTags.LOGS, ItemTags.LOGS);
        copy(net.minecraft.tags.BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);
        copy(net.minecraft.tags.BlockTags.PLANKS, ItemTags.PLANKS);
        copy(net.minecraft.tags.BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
        copy(net.minecraft.tags.BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
        copy(net.minecraft.tags.BlockTags.FENCES, ItemTags.FENCES);
        copy(net.minecraft.tags.BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
        copy(net.minecraft.tags.BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
        copy(net.minecraft.tags.BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
        copy(net.minecraft.tags.BlockTags.DOORS, ItemTags.DOORS);
        copy(net.minecraft.tags.BlockTags.WOODEN_DOORS, ItemTags.WOODEN_DOORS);
        copy(net.minecraft.tags.BlockTags.TRAPDOORS, ItemTags.TRAPDOORS);
        copy(net.minecraft.tags.BlockTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_TRAPDOORS);
        copy(net.minecraft.tags.BlockTags.LEAVES, ItemTags.LEAVES);
        copy(net.minecraft.tags.BlockTags.SAPLINGS, ItemTags.SAPLINGS);
        copy(net.minecraft.tags.BlockTags.SMALL_FLOWERS, ItemTags.SMALL_FLOWERS);
        copy(net.minecraft.tags.BlockTags.DIRT, ItemTags.DIRT);


        copy(net.minecraft.tags.BlockTags.SLABS, ItemTags.SLABS);
        copy(net.minecraft.tags.BlockTags.STAIRS, ItemTags.STAIRS);
        copy(net.minecraft.tags.BlockTags.WALLS, ItemTags.WALLS);
        copy(net.minecraft.tags.BlockTags.BUTTONS, ItemTags.BUTTONS);
        copy(net.minecraft.tags.BlockTags.STONE_BUTTONS, ItemTags.STONE_BUTTONS);
        copy(net.minecraft.tags.BlockTags.SAND, ItemTags.SAND);

        tag(ModItemTags.TACZ_ARMOR)
                .add(ModItems.FIRST_BULLETPROOF_BOOTS.get())
                .add(ModItems.FIRST_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.FIRST_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.FIRST_BULLETPROOF_HELMET.get())
                .add(ModItems.SECOND_BULLETPROOF_HELMET.get())
                .add(ModItems.SECOND_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SECOND_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SECOND_BULLETPROOF_BOOTS.get())
                .add(ModItems.THIRD_BULLETPROOF_HELMET.get())
                .add(ModItems.THIRD_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.THIRD_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.THIRD_BULLETPROOF_BOOTS.get())
                .add(ModItems.FOURTH_BULLETPROOF_HELMET.get())
                .add(ModItems.FOURTH_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.FOURTH_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.FOURTH_BULLETPROOF_BOOTS.get())
                .add(ModItems.FIFTH_BULLETPROOF_HELMET.get())
                .add(ModItems.FIFTH_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.FIFTH_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.FIFTH_BULLETPROOF_BOOTS.get())
                .add(ModItems.SIXTH_BULLETPROOF_HELMET.get())
                .add(ModItems.SIXTH_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SIXTH_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SIXTH_BULLETPROOF_BOOTS.get())
                .add(ModItems.SEVENTH_BULLETPROOF_HELMET.get())
                .add(ModItems.SEVENTH_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SEVENTH_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SEVENTH_BULLETPROOF_BOOTS.get())
                .add(ModItems.SEVENTH_BLAST_BULLETPROOF_HELMET.get())
                .add(ModItems.SEVENTH_BLAST_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SEVENTH_BLAST_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SEVENTH_BLAST_BULLETPROOF_BOOTS.get())
                .add(ModItems.SHOCKWAVE_BULLETPROOF_HELMET.get())
                .add(ModItems.SHOCKWAVE_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SHOCKWAVE_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SHOCKWAVE_BULLETPROOF_BOOTS.get())
                .add(ModItems.SEVENTH_BLAZEFLAME_BULLETPROOF_HELMET.get())
                .add(ModItems.SEVENTH_BLAZEFLAME_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SEVENTH_BLAZEFLAME_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SEVENTH_BLAZEFLAME_BULLETPROOF_BOOTS.get())
                .add(ModItems.SEVENTH_ABYSS_BULLETPROOF_HELMET.get())
                .add(ModItems.SEVENTH_ABYSS_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SEVENTH_ABYSS_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SEVENTH_ABYSS_BULLETPROOF_BOOTS.get())
                .add(ModItems.SEVENTH_SCULK_BULLETPROOF_HELMET.get())
                .add(ModItems.SEVENTH_SCULK_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SEVENTH_SCULK_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SEVENTH_SCULK_BULLETPROOF_BOOTS.get())
                .add(ModItems.SEVENTH_RADIATION_BULLETPROOF_HELMET.get())
                .add(ModItems.SEVENTH_RADIATION_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SEVENTH_RADIATION_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SEVENTH_RADIATION_BULLETPROOF_BOOTS.get())
                .add(ModItems.POWER_MECH_BULLETPROOF_HELMET.get())
                .add(ModItems.POWER_MECH_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.POWER_MECH_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.POWER_MECH_BULLETPROOF_BOOTS.get())
                .add(ModItems.MYSTERIOUS_MERCHANT_BULLETPROOF_HELMET.get())
                .add(ModItems.MYSTERIOUS_MERCHANT_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.MYSTERIOUS_MERCHANT_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.MYSTERIOUS_MERCHANT_BULLETPROOF_BOOTS.get())
                .add(ModItems.SPECIAL_OPS_BULLETPROOF_HELMET.get())
                .add(ModItems.SPECIAL_OPS_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SPECIAL_OPS_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SPECIAL_OPS_BULLETPROOF_BOOTS.get())
                .add(ModItems.SPACETIME_BULLETPROOF_HELMET.get())
                .add(ModItems.SPACETIME_BULLETPROOF_CHESTPLATE.get())
                .add(ModItems.SPACETIME_BULLETPROOF_LEGGINGS.get())
                .add(ModItems.SPACETIME_BULLETPROOF_BOOTS.get())
                .add(ModItems.JOKER_SEVENTH_BULLETPROOF_HELMET.get());
        tag(ItemTags.TRIMMABLE_ARMOR)
                .addTags(ModItemTags.TACZ_ARMOR);
    }
}
