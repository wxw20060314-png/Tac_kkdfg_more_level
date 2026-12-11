package com.kkdfg.Tacz_morelevel.dategen;

import java.util.function.Consumer;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.item.ModItems;
import com.kkdfg.Tacz_morelevel.block.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;

public class ModRecipesProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipesProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> writer) {
        radiationBuildingRecipes(writer);
        radiationSandstoneRecipes(writer);
        radiationWoodRecipes(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.OBSIDIAN_SWORD.get())
                .pattern("#")
                .pattern("#")
                .pattern("x")
                .define('#', ModItems.OBSIDIAN_ITEM.get())
                .define('x', Items.STICK)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OBSIDIAN_PICKAXE.get())
                .pattern("###")
                .pattern(" x ")
                .pattern(" x ")
                .define('#', ModItems.OBSIDIAN_ITEM.get())
                .define('x', Items.STICK)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OBSIDIAN_AXE.get())
                .pattern(" ##")
                .pattern(" x#")
                .pattern(" x ")
                .define('#', ModItems.OBSIDIAN_ITEM.get())
                .define('x', Items.STICK)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OBSIDIAN_SHOVEL.get())
                .pattern("#")
                .pattern("x")
                .pattern("x")
                .define('#', ModItems.OBSIDIAN_ITEM.get())
                .define('x', Items.STICK)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OBSIDIAN_HOE.get())
                .pattern(" ##")
                .pattern(" x ")
                .pattern(" x ")
                .define('#', ModItems.OBSIDIAN_ITEM.get())
                .define('x', Items.STICK)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OBSIDIAN_ITEM.get())
                .pattern("xxx")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.NETHERITE_INGOT)
                .define('x', Items.OBSIDIAN)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.OBSIDIAN_HELMET.get())
                .pattern("xxx")
                .pattern("x x")
                .define('x', ModItems.OBSIDIAN_ITEM.get())
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.OBSIDIAN_CHESTPLATE.get())
                .pattern("x x")
                .pattern("xxx")
                .pattern("xxx")
                .define('x', ModItems.OBSIDIAN_ITEM.get())
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.OBSIDIAN_LEGGINGS.get())
                .pattern("xxx")
                .pattern("x x")
                .pattern("x x")
                .define('x', ModItems.OBSIDIAN_ITEM.get())
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.OBSIDIAN_BOOTS.get())
                .pattern("x x")
                .pattern("x x")
                .define('x', ModItems.OBSIDIAN_ITEM.get())
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FIRST_BULLETPROOF_HELMET.get())
                .pattern("zxz")
                .pattern("x#x")
                .define('#', Items.LEATHER_HELMET)
                .define('x', ItemTags.PLANKS)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.OAK_PLANKS), has(ItemTags.PLANKS))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FIRST_BULLETPROOF_CHESTPLATE.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.LEATHER_CHESTPLATE)
                .define('x', ItemTags.PLANKS)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.OAK_PLANKS), has(ItemTags.PLANKS))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FIRST_BULLETPROOF_LEGGINGS.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.LEATHER_LEGGINGS)
                .define('x', ItemTags.PLANKS)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.OAK_PLANKS), has(ItemTags.PLANKS))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FIRST_BULLETPROOF_BOOTS.get())
                .pattern("x x")
                .pattern("z#z")
                .pattern("x x")
                .define('#', Items.LEATHER_BOOTS)
                .define('x', ItemTags.PLANKS)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.OAK_PLANKS), has(ItemTags.PLANKS))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SECOND_BULLETPROOF_HELMET.get())
                .pattern("zxz")
                .pattern("x#x")
                .define('#', Items.LEATHER_HELMET)
                .define('x', Items.COPPER_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SECOND_BULLETPROOF_CHESTPLATE.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.LEATHER_CHESTPLATE)
                .define('x', Items.COPPER_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SECOND_BULLETPROOF_LEGGINGS.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.LEATHER_LEGGINGS)
                .define('x', Items.COPPER_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SECOND_BULLETPROOF_BOOTS.get())
                .pattern("x x")
                .pattern("z#z")
                .pattern("x x")
                .define('#', Items.LEATHER_BOOTS)
                .define('x', Items.COPPER_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.THIRD_BULLETPROOF_HELMET.get())
                .pattern("zxz")
                .pattern("x#x")
                .define('#', Items.IRON_HELMET)
                .define('x', Items.IRON_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.THIRD_BULLETPROOF_CHESTPLATE.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.IRON_CHESTPLATE)
                .define('x', Items.IRON_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.THIRD_BULLETPROOF_LEGGINGS.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.IRON_LEGGINGS)
                .define('x', Items.IRON_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.THIRD_BULLETPROOF_BOOTS.get())
                .pattern("x x")
                .pattern("z#z")
                .pattern("x x")
                .define('#', Items.IRON_BOOTS)
                .define('x', Items.IRON_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FOURTH_BULLETPROOF_HELMET.get())
                .pattern("zxz")
                .pattern("x#x")
                .define('#', Items.DIAMOND_HELMET)
                .define('x', Items.DIAMOND)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.DIAMOND), has(Items.DIAMOND))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FOURTH_BULLETPROOF_CHESTPLATE.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.DIAMOND_CHESTPLATE)
                .define('x', Items.DIAMOND)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.DIAMOND), has(Items.DIAMOND))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FOURTH_BULLETPROOF_LEGGINGS.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.DIAMOND_LEGGINGS)
                .define('x', Items.DIAMOND)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.DIAMOND), has(Items.DIAMOND))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FOURTH_BULLETPROOF_BOOTS.get())
                .pattern("x x")
                .pattern("z#z")
                .pattern("x x")
                .define('#', Items.DIAMOND_BOOTS)
                .define('x', Items.DIAMOND)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.DIAMOND), has(Items.DIAMOND))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FIFTH_BULLETPROOF_HELMET.get())
                .pattern("zxz")
                .pattern("x#x")
                .define('#', Items.NETHERITE_HELMET)
                .define('x', Items.NETHERITE_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.NETHERITE_INGOT), has(Items.NETHERITE_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FIFTH_BULLETPROOF_CHESTPLATE.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.NETHERITE_CHESTPLATE)
                .define('x', Items.NETHERITE_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.NETHERITE_INGOT), has(Items.NETHERITE_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FIFTH_BULLETPROOF_LEGGINGS.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.NETHERITE_LEGGINGS)
                .define('x', Items.NETHERITE_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.NETHERITE_INGOT), has(Items.NETHERITE_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FIFTH_BULLETPROOF_BOOTS.get())
                .pattern("x x")
                .pattern("z#z")
                .pattern("x x")
                .define('#', Items.NETHERITE_BOOTS)
                .define('x', Items.NETHERITE_INGOT)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(Items.NETHERITE_INGOT), has(Items.NETHERITE_INGOT))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SIXTH_BULLETPROOF_HELMET.get())
                .pattern("zxz")
                .pattern("x#x")
                .define('#', ModItems.OBSIDIAN_HELMET.get())
                .define('x', ModItems.SIXTH_STEEL_INGOT.get())
                .define('z', Items.STRING)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SIXTH_BULLETPROOF_CHESTPLATE.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', ModItems.OBSIDIAN_CHESTPLATE.get())
                .define('x', ModItems.SIXTH_STEEL_INGOT.get())
                .define('z', Items.STRING)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SIXTH_BULLETPROOF_LEGGINGS.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', ModItems.OBSIDIAN_LEGGINGS.get())
                .define('x', ModItems.SIXTH_STEEL_INGOT.get())
                .define('z', Items.STRING)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SIXTH_BULLETPROOF_BOOTS.get())
                .pattern("x x")
                .pattern("z#z")
                .pattern("x x")
                .define('#', ModItems.OBSIDIAN_BOOTS.get())
                .define('x', ModItems.SIXTH_STEEL_INGOT.get())
                .define('z', Items.STRING)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SEVENTH_BULLETPROOF_HELMET.get())
                .pattern("zxz")
                .pattern("x#x")
                .define('#', ModItems.OBSIDIAN_HELMET.get())
                .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
                .define('z', Items.STRING)
                .unlockedBy(getHasName(ModItems.SEVENTH_STEEL_INGOT.get()), has(ModItems.SEVENTH_STEEL_INGOT.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SEVENTH_BULLETPROOF_CHESTPLATE.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', ModItems.OBSIDIAN_CHESTPLATE.get())
                .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
                .define('z', Items.STRING)
                .unlockedBy(getHasName(ModItems.SEVENTH_STEEL_INGOT.get()), has(ModItems.SEVENTH_STEEL_INGOT.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SEVENTH_BULLETPROOF_LEGGINGS.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', ModItems.OBSIDIAN_LEGGINGS.get())
                .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
                .define('z', Items.STRING)
                .unlockedBy(getHasName(ModItems.SEVENTH_STEEL_INGOT.get()), has(ModItems.SEVENTH_STEEL_INGOT.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SEVENTH_BULLETPROOF_BOOTS.get())
                .pattern("z z")
                .pattern("x#x")
                .pattern("x x")
                .define('#', ModItems.OBSIDIAN_BOOTS.get())
                .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
                .define('z', Items.STRING)
                .unlockedBy(getHasName(ModItems.SEVENTH_STEEL_INGOT.get()), has(ModItems.SEVENTH_STEEL_INGOT.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SPACETIME_BULLETPROOF_HELMET.get())
            .pattern("zxz")
            .pattern("x#x")
            .define('#', ModItems.OBSIDIAN_HELMET.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('z', ModItems.SPACETIME_STONE.get())
            .unlockedBy(getHasName(ModItems.SPACETIME_STONE.get()), has(ModItems.SPACETIME_STONE.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SPACETIME_BULLETPROOF_CHESTPLATE.get())
            .pattern("z z")
            .pattern("x#x")
            .pattern("xxx")
            .define('#', ModItems.OBSIDIAN_CHESTPLATE.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('z', ModItems.SPACETIME_STONE.get())
            .unlockedBy(getHasName(ModItems.SPACETIME_STONE.get()), has(ModItems.SPACETIME_STONE.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SPACETIME_BULLETPROOF_LEGGINGS.get())
            .pattern("z z")
            .pattern("x#x")
            .pattern("xxx")
            .define('#', ModItems.OBSIDIAN_LEGGINGS.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('z', ModItems.SPACETIME_STONE.get())
            .unlockedBy(getHasName(ModItems.SPACETIME_STONE.get()), has(ModItems.SPACETIME_STONE.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SPACETIME_BULLETPROOF_BOOTS.get())
            .pattern("z z")
            .pattern("x#x")
            .pattern("x x")
            .define('#', ModItems.OBSIDIAN_BOOTS.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('z', ModItems.SPACETIME_STONE.get())
            .unlockedBy(getHasName(ModItems.SPACETIME_STONE.get()), has(ModItems.SPACETIME_STONE.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.POWER_MECH_BULLETPROOF_HELMET.get())
            .pattern("xyx")
            .pattern("x#x")
            .define('#', ModItems.OBSIDIAN_HELMET.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.ENERGY_CORE_GOLD.get())
            .unlockedBy(getHasName(ModItems.POWER_THRUSTER_GOLD.get()), has(ModItems.ENERGY_CORE_GOLD.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.POWER_MECH_BULLETPROOF_CHESTPLATE.get())
            .pattern("xyx")
            .pattern("x#x")
            .pattern("zxz")
            .define('#', ModItems.OBSIDIAN_CHESTPLATE.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.ENERGY_CORE_GOLD.get())
            .define('z', ModItems.POWER_THRUSTER_GOLD.get())
            .unlockedBy(getHasName(ModItems.POWER_THRUSTER_GOLD.get()), has(ModItems.ENERGY_CORE_GOLD.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.POWER_MECH_BULLETPROOF_LEGGINGS.get())
            .pattern("xyx")
            .pattern("x#x")
            .pattern("x x")
            .define('#', ModItems.OBSIDIAN_LEGGINGS.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.ENERGY_CORE_GOLD.get())
            .unlockedBy(getHasName(ModItems.POWER_THRUSTER_GOLD.get()), has(ModItems.ENERGY_CORE_GOLD.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.POWER_MECH_BULLETPROOF_BOOTS.get())
            .pattern("zyz")
            .pattern("x#x")
            .pattern("x x")
            .define('#', ModItems.OBSIDIAN_BOOTS.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.ENERGY_CORE_GOLD.get())
            .define('z', ModItems.POWER_THRUSTER_GOLD.get())
            .unlockedBy(getHasName(ModItems.POWER_THRUSTER_GOLD.get()), has(ModItems.ENERGY_CORE_GOLD.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SHOCKWAVE_BULLETPROOF_HELMET.get())
            .pattern("xyx")
            .pattern("z#z")
            .define('#', ModItems.OBSIDIAN_HELMET.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.ENERGY_CORE_RED.get())
            .define('z', ModItems.POWER_THRUSTER_RED.get())
            .unlockedBy(getHasName(ModItems.POWER_THRUSTER_RED.get()), has(ModItems.ENERGY_CORE_RED.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SHOCKWAVE_BULLETPROOF_CHESTPLATE.get())
            .pattern("zyz")
            .pattern("x#x")
            .pattern("zxz")
            .define('#', ModItems.OBSIDIAN_CHESTPLATE.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.ENERGY_CORE_RED.get())
            .define('z', ModItems.POWER_THRUSTER_RED.get())
            .unlockedBy(getHasName(ModItems.POWER_THRUSTER_RED.get()), has(ModItems.ENERGY_CORE_RED.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SHOCKWAVE_BULLETPROOF_LEGGINGS.get())
            .pattern("zyz")
            .pattern("z#z")
            .pattern("x x")
            .define('#', ModItems.OBSIDIAN_LEGGINGS.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.ENERGY_CORE_RED.get())
            .define('z', ModItems.POWER_THRUSTER_RED.get())
            .unlockedBy(getHasName(ModItems.POWER_THRUSTER_RED.get()), has(ModItems.ENERGY_CORE_RED.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SHOCKWAVE_BULLETPROOF_BOOTS.get())
            .pattern("zyz")
            .pattern("x#x")
            .pattern("x x")
            .define('#', ModItems.OBSIDIAN_BOOTS.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.ENERGY_CORE_RED.get())
            .define('z', ModItems.POWER_THRUSTER_RED.get())
            .unlockedBy(getHasName(ModItems.POWER_THRUSTER_RED.get()), has(ModItems.ENERGY_CORE_RED.get()))
            .save(writer);
        //_________________________________________________________________________________________________________
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.STEALTH_SEVENTH_HELMET.get())
            .pattern("xyx")
            .pattern("y#y")
            .pattern("xyx")
            .define('#', ModItems.STEALTH_HELMET.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.LIGHT_ABSORBING_TUBE.get())
            .unlockedBy(getHasName(ModItems.LIGHT_ABSORBING_TUBE.get()), has(ModItems.LIGHT_ABSORBING_TUBE.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.STEALTH_SEVENTH_CHESTPLATE.get())
            .pattern("xyx")
            .pattern("y#y")
            .pattern("xyx")
            .define('#', ModItems.STEALTH_CLOAK.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.LIGHT_ABSORBING_TUBE.get())
            .unlockedBy(getHasName(ModItems.LIGHT_ABSORBING_TUBE.get()), has(ModItems.LIGHT_ABSORBING_TUBE.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.STEALTH_SEVENTH_LEGGINGS.get())
            .pattern("xyx")
            .pattern("y#y")
            .pattern("xyx")
            .define('#', ModItems.STEALTH_LEGGINGS.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.LIGHT_ABSORBING_TUBE.get())
            .unlockedBy(getHasName(ModItems.LIGHT_ABSORBING_TUBE.get()), has(ModItems.LIGHT_ABSORBING_TUBE.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.STEALTH_SEVENTH_BOOTS.get())
            .pattern("xyx")
            .pattern("y#y")
            .pattern("xyx")
            .define('#', ModItems.STEALTH_BOOTS.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', ModItems.LIGHT_ABSORBING_TUBE.get())
            .unlockedBy(getHasName(ModItems.LIGHT_ABSORBING_TUBE.get()), has(ModItems.LIGHT_ABSORBING_TUBE.get()))
            .save(writer);

        //_________________________________________________________________________________________________________
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.GRENADE.get())
                .pattern("zyz")
                .pattern("zxz")
                .pattern("zzz")
                .define('x', Items.TNT)
                .define('y', Items.TRIPWIRE_HOOK)
                .define('z', Items.IRON_INGOT)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOLOTOV.get())
                .pattern(" z ")
                .pattern("yyy")
                .pattern(" x ")
                .define('x', Items.GLASS_BOTTLE)
                .define('y', Items.GUNPOWDER)
                .define('z', Items.STRING)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LANDMINE.get())
                .pattern(" z ")
                .pattern("yyy")
                .pattern("xxx")
                .define('x', Items.TNT)
                .define('y', Items.IRON_INGOT)
                .define('z', Items.LIGHT_WEIGHTED_PRESSURE_PLATE)
                .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
                .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FROZEN_LANDMINE.get())
            .pattern(" z ")
            .pattern("yxy")
            .pattern("yyy")
            .define('x', Items.BLUE_ICE)
            .define('y', Items.IRON_INGOT)
            .define('z', Items.LIGHT_WEIGHTED_PRESSURE_PLATE)
            .unlockedBy(getHasName(ModItems.OBSIDIAN_ITEM.get()), has(ModItems.OBSIDIAN_ITEM.get()))
            .save(writer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.INFINITE_NETWORK_RECEIVER.get())
            .pattern("x x")
            .pattern("xyx")
            .pattern("xxx")
            .define('x', Items.IRON_INGOT)
            .define('y', Items.REPEATER)
            .unlockedBy(getHasName(Items.REPEATER), has(Items.REPEATER))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COMPUTER_CASE.get())
            .pattern("xyx")
            .pattern("xyx")
            .pattern("xzx")
            .define('x', Items.IRON_INGOT)
            .define('y', Items.REDSTONE)
            .define('z', Items.REDSTONE_BLOCK)
            .unlockedBy(getHasName(Items.REDSTONE_BLOCK), has(Items.REDSTONE_BLOCK))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MONITOR.get())
            .pattern("xzx")
            .pattern("xyx")
            .pattern(" x ")
            .define('x', Items.IRON_INGOT)
            .define('y', Items.GLASS_PANE)
            .define('z', Items.REDSTONE)
            .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLACK_MARKET_CONTACT.get())
            .pattern("zxy")
            .pattern("sss")
            .define('s', ItemTags.WOODEN_SLABS)
            .define('x', ModItems.MONITOR.get())
            .define('y', ModItems.INFINITE_NETWORK_RECEIVER.get())
            .define('z', ModItems.COMPUTER_CASE.get())
            .unlockedBy(getHasName(ModItems.MONITOR.get()), has(ModItems.MONITOR.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SIGNAL_SUMMONING_BLOCK.get())
            .pattern("xxx")
            .pattern("xzx")
            .pattern("xyx")
            .define('x', Items.IRON_INGOT)
            .define('y', Items.FIRE_CHARGE)
            .define('z', Items.REDSTONE_BLOCK)
            .unlockedBy(getHasName(Items.REDSTONE_BLOCK), has(Items.REDSTONE_BLOCK))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BODYGUARD_STORAGE.get())
            .pattern("xzx")
            .pattern("xyx")
            .pattern("xxx")
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('y', Items.ENDER_CHEST)
            .define('z', Items.NETHER_STAR)
            .unlockedBy(getHasName(Items.REDSTONE_BLOCK), has(Items.REDSTONE_BLOCK))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.DETECTION_GRENADE.get())
            .pattern("xzx")
            .pattern("aya")
            .pattern(" x ")
            .define('a', ModItems.SIXTH_STEEL_INGOT.get())
            .define('x', Items.IRON_INGOT)
            .define('y', Items.SPECTRAL_ARROW)
            .define('z', Items.TNT)
            .unlockedBy(getHasName(Items.REDSTONE_BLOCK), has(Items.REDSTONE_BLOCK))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FLASHBANG.get())
            .pattern("zyz")
            .pattern("gxg")
            .pattern("zzz")
            .define('z', ModItems.SIXTH_STEEL_INGOT.get())
            .define('y', Items.TRIPWIRE_HOOK)
            .define('x', Items.GLOWSTONE_DUST)
            .define('g', Items.GUNPOWDER)
            .unlockedBy(getHasName(ModItems.SIXTH_STEEL_INGOT.get()), has(ModItems.SIXTH_STEEL_INGOT.get()))
            .save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.ARMOR_REPAIR_KIT.get())
            .pattern("xxx")
            .pattern("ygy")
            .pattern("zzz")
            .define('z', ModItems.SIXTH_STEEL_INGOT.get())
            .define('y', ModItems.OBSIDIAN_ITEM.get())
            .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
            .define('g', Items.ANVIL)
            .unlockedBy(getHasName(ModItems.SIXTH_STEEL_INGOT.get()), has(ModItems.SEVENTH_STEEL_INGOT.get()))
            .save(writer);

        addSixthSteelCrafting(writer);
        addNeedleCrafting(writer);
        addSeventhVariantSmithing(writer);
        addBlackUniversalCurrencyRecipes(writer);
        addPluginWorkbenchAndArmorPlateCrafting(writer);
    }

    /**
     * 插件装备台：铁锭围工作台。三类护板初级：对应材料围一圈七级钢；中级：初级板再围一圈钢。
     * 高级板与防闪光护目镜无合成。
     */
    private static void addPluginWorkbenchAndArmorPlateCrafting(Consumer<FinishedRecipe> writer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLUGIN_WORKBENCH.get())
                .pattern("xxx")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', Items.CRAFTING_TABLE)
                .define('x', Items.IRON_INGOT)
                .unlockedBy(getHasName(Items.CRAFTING_TABLE), has(Items.CRAFTING_TABLE))
                .save(writer);

        var steelUnlock = has(ModItems.SEVENTH_STEEL_INGOT.get());
        addSeventhSteelRingRecipe(
                writer,
                ModItems.CARBON_FIBER_ARMOR_PLATE_JUNIOR.get(),
                Items.DRAGON_EGG,
                steelUnlock,
                "carbon_fiber_armor_plate_junior");
        addSeventhSteelRingRecipe(
                writer,
                ModItems.BALLISTIC_STEEL_ARMOR_PLATE_JUNIOR.get(),
                Items.SCULK_CATALYST,
                steelUnlock,
                "ballistic_steel_armor_plate_junior");
        addSeventhSteelRingRecipe(
                writer,
                ModItems.BLAST_STEEL_ARMOR_PLATE_JUNIOR.get(),
                Items.NETHER_STAR,
                steelUnlock,
                "blast_steel_armor_plate_junior");
        addSeventhSteelRingRecipe(
                writer,
                ModItems.CARBON_FIBER_ARMOR_PLATE_MEDIUM.get(),
                ModItems.CARBON_FIBER_ARMOR_PLATE_JUNIOR.get(),
                steelUnlock,
                "carbon_fiber_armor_plate_medium");
        addSeventhSteelRingRecipe(
                writer,
                ModItems.BALLISTIC_STEEL_ARMOR_PLATE_MEDIUM.get(),
                ModItems.BALLISTIC_STEEL_ARMOR_PLATE_JUNIOR.get(),
                steelUnlock,
                "ballistic_steel_armor_plate_medium");
        addSeventhSteelRingRecipe(
                writer,
                ModItems.BLAST_STEEL_ARMOR_PLATE_MEDIUM.get(),
                ModItems.BLAST_STEEL_ARMOR_PLATE_JUNIOR.get(),
                steelUnlock,
                "blast_steel_armor_plate_medium");
    }

    private static void addSeventhSteelRingRecipe(
            Consumer<FinishedRecipe> writer,
            net.minecraft.world.level.ItemLike result,
            net.minecraft.world.level.ItemLike center,
            net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance steelUnlock,
            String id) {
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
                .pattern("xxx")
                .pattern("x#x")
                .pattern("xxx")
                .define('#', center)
                .define('x', ModItems.SEVENTH_STEEL_INGOT.get())
                .unlockedBy("has_seventh_steel_ingot", steelUnlock)
                .save(writer, rl(id));
    }

    /** 工作台：金锭 + 下界之星/龙蛋 → 六级钢锭。 */
    private static void addSixthSteelCrafting(Consumer<FinishedRecipe> writer) {
        var unlock = has(Items.GOLD_INGOT);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SIXTH_STEEL_INGOT.get())
                .requires(Items.GOLD_INGOT)
                .requires(Items.NETHER_STAR)
                .unlockedBy("has_gold_ingot", unlock)
                .save(writer, rl("sixth_steel_ingot_from_gold_and_star"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SIXTH_STEEL_INGOT.get())
                .requires(Items.GOLD_INGOT)
                .requires(Items.DRAGON_EGG)
                .unlockedBy("has_gold_ingot", unlock)
                .save(writer, rl("sixth_steel_ingot_from_gold_and_dragon_egg"));
    }

    /**
     * 注射器 + 龙蛋 + 2/4/6 史莱姆血清 → 初/中/高级综合免疫针；
     * 注射器 + 下界之星 + 2/4/6 史莱姆血清 → 初/中/高级硬化针。
     */
    private static void addNeedleCrafting(Consumer<FinishedRecipe> writer) {
        var unlock = has(ModItems.SYRINGE.get());

        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.COMPREHENSIVE_IMMUNITY_NEEDLE_JUNIOR.get())
                .requires(ModItems.SYRINGE.get())
                .requires(Items.DRAGON_EGG)
                .requires(ModItems.SLIME_SERUM.get(), 2)
                .unlockedBy("has_syringe", unlock)
                .save(writer, rl("comprehensive_immunity_needle_junior"));
        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.COMPREHENSIVE_IMMUNITY_NEEDLE_MEDIUM.get())
                .requires(ModItems.SYRINGE.get())
                .requires(Items.DRAGON_EGG)
                .requires(ModItems.SLIME_SERUM.get(), 4)
                .unlockedBy("has_syringe", unlock)
                .save(writer, rl("comprehensive_immunity_needle_medium"));
        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.COMPREHENSIVE_IMMUNITY_NEEDLE_ADVANCED.get())
                .requires(ModItems.SYRINGE.get())
                .requires(Items.DRAGON_EGG)
                .requires(ModItems.SLIME_SERUM.get(), 6)
                .unlockedBy("has_syringe", unlock)
                .save(writer, rl("comprehensive_immunity_needle_advanced"));

        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.HARDENING_NEEDLE_JUNIOR.get())
                .requires(ModItems.SYRINGE.get())
                .requires(Items.NETHER_STAR)
                .requires(ModItems.SLIME_SERUM.get(), 2)
                .unlockedBy("has_syringe", unlock)
                .save(writer, rl("hardening_needle_junior"));
        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.HARDENING_NEEDLE_MEDIUM.get())
                .requires(ModItems.SYRINGE.get())
                .requires(Items.NETHER_STAR)
                .requires(ModItems.SLIME_SERUM.get(), 4)
                .unlockedBy("has_syringe", unlock)
                .save(writer, rl("hardening_needle_medium"));
        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.HARDENING_NEEDLE_ADVANCED.get())
                .requires(ModItems.SYRINGE.get())
                .requires(Items.NETHER_STAR)
                .requires(ModItems.SLIME_SERUM.get(), 6)
                .unlockedBy("has_syringe", unlock)
                .save(writer, rl("hardening_needle_advanced"));
    }

    /** 黑色通用货币：8 张 n 位 → 1 张 (n+1) 位；1 张高一级 → 8 张低一级。 */
    private static void addBlackUniversalCurrencyRecipes(Consumer<FinishedRecipe> writer) {
        var unlock =
                has(ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_1.get());

        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_2.get())
                .requires(ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_1.get(), 8)
                .unlockedBy("has_black_universal_currency_digit_1", unlock)
                .save(writer, rl("currency/digit_1_combine_to_2"));
        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_1.get(), 8)
                .requires(ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_2.get())
                .unlockedBy("has_black_universal_currency_digit_1", unlock)
                .save(writer, rl("currency/digit_2_split_to_1"));

        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_3.get())
                .requires(ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_2.get(), 8)
                .unlockedBy("has_black_universal_currency_digit_1", unlock)
                .save(writer, rl("currency/digit_2_combine_to_3"));
        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_2.get(), 8)
                .requires(ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_3.get())
                .unlockedBy("has_black_universal_currency_digit_1", unlock)
                .save(writer, rl("currency/digit_3_split_to_2"));

        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_4.get())
                .requires(ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_3.get(), 8)
                .unlockedBy("has_black_universal_currency_digit_1", unlock)
                .save(writer, rl("currency/digit_3_combine_to_4"));
        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC, ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_3.get(), 8)
                .requires(ModItems.BLACK_UNIVERSAL_CURRENCY_DIGIT_4.get())
                .unlockedBy("has_black_universal_currency_digit_1", unlock)
                .save(writer, rl("currency/digit_4_split_to_3"));
    }

    /**
     * 锻造台：七级防弹对应部位 + 超级升级模板 + 下界之星 → 爆炎七级；+ 龙蛋 → 深渊；+ 幽匿催发体 → 幽匿七级。
     */
    private static void addSeventhVariantSmithing(Consumer<FinishedRecipe> writer) {
        Ingredient template = Ingredient.of(ModItems.SUPER_UPGRADE_TEMPLATE.get());
        Ingredient star = Ingredient.of(Items.NETHER_STAR);
        Ingredient dragonEgg = Ingredient.of(Items.DRAGON_EGG);
        Ingredient sculkCatalyst = Ingredient.of(Items.SCULK_CATALYST);
        var unlock = has(ModItems.SUPER_UPGRADE_TEMPLATE.get());

        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_HELMET.get()),
                        star,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_BLAZEFLAME_BULLETPROOF_HELMET.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_blazeflame_helmet"));
        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_CHESTPLATE.get()),
                        star,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_BLAZEFLAME_BULLETPROOF_CHESTPLATE.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_blazeflame_chestplate"));
        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_LEGGINGS.get()),
                        star,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_BLAZEFLAME_BULLETPROOF_LEGGINGS.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_blazeflame_leggings"));
        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_BOOTS.get()),
                        star,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_BLAZEFLAME_BULLETPROOF_BOOTS.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_blazeflame_boots"));

        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_HELMET.get()),
                        dragonEgg,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_ABYSS_BULLETPROOF_HELMET.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_abyss_helmet"));
        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_CHESTPLATE.get()),
                        dragonEgg,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_ABYSS_BULLETPROOF_CHESTPLATE.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_abyss_chestplate"));
        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_LEGGINGS.get()),
                        dragonEgg,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_ABYSS_BULLETPROOF_LEGGINGS.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_abyss_leggings"));
        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_BOOTS.get()),
                        dragonEgg,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_ABYSS_BULLETPROOF_BOOTS.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_abyss_boots"));

        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_HELMET.get()),
                        sculkCatalyst,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_SCULK_BULLETPROOF_HELMET.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_sculk_helmet"));
        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_CHESTPLATE.get()),
                        sculkCatalyst,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_SCULK_BULLETPROOF_CHESTPLATE.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_sculk_chestplate"));
        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_LEGGINGS.get()),
                        sculkCatalyst,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_SCULK_BULLETPROOF_LEGGINGS.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_sculk_leggings"));
        SmithingTransformRecipeBuilder.smithing(
                        template,
                        Ingredient.of(ModItems.SEVENTH_BULLETPROOF_BOOTS.get()),
                        sculkCatalyst,
                        RecipeCategory.COMBAT,
                        ModItems.SEVENTH_SCULK_BULLETPROOF_BOOTS.get())
                .unlocks("has_super_upgrade_template", unlock)
                .save(writer, rl("smithing/seventh_to_sculk_boots"));
      
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, path);
    }

    /** 辐射石材使用原版合成数量、切石与烧炼流程。 */
    private void radiationBuildingRecipes(Consumer<FinishedRecipe> writer) {
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_SLAB.get(), Ingredient.of(ModBlocks.RADIATION_STONE.get())).unlockedBy(getHasName(ModBlocks.RADIATION_STONE.get()), has(ModBlocks.RADIATION_STONE.get())).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_SLAB.get(), ModBlocks.RADIATION_STONE.get(), 2);
        stairBuilder(ModBlocks.RADIATION_STONE_STAIRS.get(), Ingredient.of(ModBlocks.RADIATION_STONE.get())).unlockedBy(getHasName(ModBlocks.RADIATION_STONE.get()), has(ModBlocks.RADIATION_STONE.get())).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_STAIRS.get(), ModBlocks.RADIATION_STONE.get(), 1);
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_COBBLESTONE_SLAB.get(), Ingredient.of(ModBlocks.RADIATION_COBBLESTONE.get())).unlockedBy(getHasName(ModBlocks.RADIATION_COBBLESTONE.get()), has(ModBlocks.RADIATION_COBBLESTONE.get())).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_COBBLESTONE_SLAB.get(), ModBlocks.RADIATION_COBBLESTONE.get(), 2);
        stairBuilder(ModBlocks.RADIATION_COBBLESTONE_STAIRS.get(), Ingredient.of(ModBlocks.RADIATION_COBBLESTONE.get())).unlockedBy(getHasName(ModBlocks.RADIATION_COBBLESTONE.get()), has(ModBlocks.RADIATION_COBBLESTONE.get())).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_COBBLESTONE_STAIRS.get(), ModBlocks.RADIATION_COBBLESTONE.get(), 1);
        wallBuilder(RecipeCategory.DECORATIONS, ModBlocks.RADIATION_COBBLESTONE_WALL.get(), Ingredient.of(ModBlocks.RADIATION_COBBLESTONE.get())).unlockedBy(getHasName(ModBlocks.RADIATION_COBBLESTONE.get()), has(ModBlocks.RADIATION_COBBLESTONE.get())).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_COBBLESTONE_WALL.get(), ModBlocks.RADIATION_COBBLESTONE.get(), 1);
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_BRICK_SLAB.get(), Ingredient.of(ModBlocks.RADIATION_STONE_BRICKS.get())).unlockedBy(getHasName(ModBlocks.RADIATION_STONE_BRICKS.get()), has(ModBlocks.RADIATION_STONE_BRICKS.get())).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_BRICK_SLAB.get(), ModBlocks.RADIATION_STONE_BRICKS.get(), 2);
        stairBuilder(ModBlocks.RADIATION_STONE_BRICK_STAIRS.get(), Ingredient.of(ModBlocks.RADIATION_STONE_BRICKS.get())).unlockedBy(getHasName(ModBlocks.RADIATION_STONE_BRICKS.get()), has(ModBlocks.RADIATION_STONE_BRICKS.get())).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_BRICK_STAIRS.get(), ModBlocks.RADIATION_STONE_BRICKS.get(), 1);
        wallBuilder(RecipeCategory.DECORATIONS, ModBlocks.RADIATION_STONE_BRICK_WALL.get(), Ingredient.of(ModBlocks.RADIATION_STONE_BRICKS.get())).unlockedBy(getHasName(ModBlocks.RADIATION_STONE_BRICKS.get()), has(ModBlocks.RADIATION_STONE_BRICKS.get())).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_BRICK_WALL.get(), ModBlocks.RADIATION_STONE_BRICKS.get(), 1);
        // 8个原版砖块围住辐射泥土，批量转换成8个辐射砖块。
        var ceramicBricks = ModBlocks.RADIATION_BRICKS.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ceramicBricks, 8)
                .pattern("###").pattern("#D#").pattern("###")
                .define('#', net.minecraft.world.level.block.Blocks.BRICKS)
                .define('D', ModBlocks.RADIATION_DIRT.get())
                .unlockedBy(getHasName(ModBlocks.RADIATION_DIRT.get()), has(ModBlocks.RADIATION_DIRT.get())).save(writer);
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_BRICK_SLAB.get(), Ingredient.of(ceramicBricks))
                .unlockedBy(getHasName(ceramicBricks), has(ceramicBricks)).save(writer);
        stairBuilder(ModBlocks.RADIATION_BRICK_STAIRS.get(), Ingredient.of(ceramicBricks))
                .unlockedBy(getHasName(ceramicBricks), has(ceramicBricks)).save(writer);
        wallBuilder(RecipeCategory.DECORATIONS, ModBlocks.RADIATION_BRICK_WALL.get(), Ingredient.of(ceramicBricks))
                .unlockedBy(getHasName(ceramicBricks), has(ceramicBricks)).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_BRICK_SLAB.get(), ceramicBricks, 2);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_BRICK_STAIRS.get(), ceramicBricks, 1);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_BRICK_WALL.get(), ceramicBricks, 1);
        radiationSmelting(writer, java.util.List.of(ceramicBricks), RecipeCategory.BUILDING_BLOCKS,
                ModBlocks.RADIATION_CRACKED_BRICKS.get(), 0.1F, 200, "radiation_cracked_bricks");
        // 藤蔓、苔藓块为二选一，不需要同时消耗两种材料。
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_MOSSY_BRICKS.get())
                .requires(ceramicBricks).requires(Ingredient.of(Items.VINE, Items.MOSS_BLOCK))
                .unlockedBy(getHasName(ceramicBricks), has(ceramicBricks)).save(writer);

        // 矿石和粗铁均可冶炼：熔炉200 tick，高炉100 tick，经验沿用铁的0.7。
        for (var material : java.util.List.<net.minecraft.world.level.ItemLike>of(
                ModBlocks.RADIATION_IRON_ORE.get(), ModItems.RAW_RADIATION_IRON.get())) {
            var ingredient = Ingredient.of(material);
            net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smelting(
                    ingredient, RecipeCategory.MISC, ModItems.RADIATION_IRON_INGOT.get(), 0.7F, 200)
                    .group("radiation_iron_ingot").unlockedBy(getHasName(material), has(material))
                    .save(writer, rl("iron_ingot_from_smelting_" + getItemName(material)));
            net.minecraft.data.recipes.SimpleCookingRecipeBuilder.blasting(
                    ingredient, RecipeCategory.MISC, ModItems.RADIATION_IRON_INGOT.get(), 0.7F, 100)
                    .group("radiation_iron_ingot").unlockedBy(getHasName(material), has(material))
                    .save(writer, rl("iron_ingot_from_blasting_" + getItemName(material)));
        }

        // 压缩与拆解互逆，护甲配方的材料只使用辐射铁锭。
        var radiationIron = ModItems.RADIATION_IRON_INGOT.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_IRON_BLOCK.get())
                .pattern("###").pattern("###").pattern("###").define('#', radiationIron)
                .unlockedBy(getHasName(radiationIron), has(radiationIron)).save(writer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, radiationIron, 9)
                .requires(ModBlocks.RADIATION_IRON_BLOCK.get())
                .unlockedBy(getHasName(ModBlocks.RADIATION_IRON_BLOCK.get()), has(ModBlocks.RADIATION_IRON_BLOCK.get()))
                .save(writer, rl("radiation_iron_ingot_from_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RADIATION_IRON_HELMET.get())
                .pattern("###").pattern("# #").define('#', radiationIron)
                .unlockedBy(getHasName(radiationIron), has(radiationIron)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RADIATION_IRON_CHESTPLATE.get())
                .pattern("# #").pattern("###").pattern("###").define('#', radiationIron)
                .unlockedBy(getHasName(radiationIron), has(radiationIron)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RADIATION_IRON_LEGGINGS.get())
                .pattern("###").pattern("# #").pattern("# #").define('#', radiationIron)
                .unlockedBy(getHasName(radiationIron), has(radiationIron)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RADIATION_IRON_BOOTS.get())
                .pattern("# #").pattern("# #").define('#', radiationIron)
                .unlockedBy(getHasName(radiationIron), has(radiationIron)).save(writer);

        var stone = ModBlocks.RADIATION_STONE.get();
        var cobble = ModBlocks.RADIATION_COBBLESTONE.get();
        var smooth = ModBlocks.RADIATION_SMOOTH_STONE.get();
        var bricks = ModBlocks.RADIATION_STONE_BRICKS.get();
        var brickSlab = ModBlocks.RADIATION_STONE_BRICK_SLAB.get();
        var chiseled = ModBlocks.RADIATION_CHISELED_STONE_BRICKS.get();
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_SMOOTH_STONE_SLAB.get(), Ingredient.of(smooth))
                .unlockedBy(getHasName(smooth), has(smooth)).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_SMOOTH_STONE_SLAB.get(), smooth, 2);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, bricks, 4).pattern("##").pattern("##")
                .define('#', stone).unlockedBy(getHasName(stone), has(stone)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, chiseled).pattern("#").pattern("#")
                .define('#', brickSlab).unlockedBy(getHasName(brickSlab), has(brickSlab)).save(writer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModBlocks.RADIATION_STONE_BUTTON.get())
                .requires(stone).unlockedBy(getHasName(stone), has(stone)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIATION_STONE_PRESSURE_PLATE.get())
                .pattern("##").define('#', stone).unlockedBy(getHasName(stone), has(stone)).save(writer);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, bricks, stone, 1);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, chiseled, stone, 1);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, chiseled, bricks, 1);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_BRICK_SLAB.get(), stone, 2);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_BRICK_STAIRS.get(), stone, 1);
        radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STONE_BRICK_WALL.get(), stone, 1);
        radiationSmelting(writer, java.util.List.of(cobble), RecipeCategory.BUILDING_BLOCKS, stone, 0.1F, 200, "radiation_stone");
        radiationSmelting(writer, java.util.List.of(stone), RecipeCategory.BUILDING_BLOCKS, smooth, 0.1F, 200, "radiation_smooth_stone");
        radiationSmelting(writer, java.util.List.of(bricks), RecipeCategory.BUILDING_BLOCKS,
                ModBlocks.RADIATION_CRACKED_STONE_BRICKS.get(), 0.1F, 200, "radiation_cracked_stone_bricks");
        radiationSmelting(writer, ModBlocks.RADIATION_SANDS.stream().<net.minecraft.world.level.ItemLike>map(sand -> sand.get()).toList(), RecipeCategory.BUILDING_BLOCKS,
                Items.GLASS, 0.1F, 200, "glass");
    }

    // 便捷原版配方方法默认使用 minecraft 命名空间，这里显式指定模组 ID。
    private void radiationStonecutting(Consumer<FinishedRecipe> writer, RecipeCategory category,
            net.minecraft.world.level.ItemLike result, net.minecraft.world.level.ItemLike material, int count) {
        net.minecraft.data.recipes.SingleItemRecipeBuilder.stonecutting(Ingredient.of(material), category, result, count)
                .unlockedBy(getHasName(material), has(material))
                .save(writer, ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID,
                        getItemName(result) + "_from_" + getItemName(material) + "_stonecutting"));
    }

    private void radiationSmelting(Consumer<FinishedRecipe> writer, java.util.List<net.minecraft.world.level.ItemLike> materials,
            RecipeCategory category, net.minecraft.world.level.ItemLike result, float experience, int time, String group) {
        for (var material : materials) {
            net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smelting(Ingredient.of(material), category, result, experience, time)
                    .group(group).unlockedBy(getHasName(material), has(material))
                    .save(writer, ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID,
                            getItemName(result) + "_from_smelting_" + getItemName(material)));
        }
    }

    private void radiationWoodRecipes(Consumer<FinishedRecipe> writer) {
        var plank = ModBlocks.RADIATION_PLANKS.get();
        var log = ModBlocks.RADIATION_LOG.get();
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_PLANKS_SLAB.get(), Ingredient.of(plank)).unlockedBy(getHasName(plank), has(plank)).save(writer);
        stairBuilder(ModBlocks.RADIATION_PLANKS_STAIRS.get(), Ingredient.of(plank)).unlockedBy(getHasName(plank), has(plank)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIATION_FENCE.get(), 3).pattern("P#P").pattern("P#P").define('P', plank).define('#', Items.STICK)
                .unlockedBy(getHasName(plank), has(plank)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIATION_FENCE_GATE.get(), 1).pattern("#P#").pattern("#P#").define('P', plank).define('#', Items.STICK)
                .unlockedBy(getHasName(plank), has(plank)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIATION_DOOR.get(), 3).pattern("PP").pattern("PP").pattern("PP").define('P', plank)
                .unlockedBy(getHasName(plank), has(plank)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIATION_TRAPDOOR.get(), 2).pattern("PPP").pattern("PPP").define('P', plank)
                .unlockedBy(getHasName(plank), has(plank)).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RADIATION_WOOD_PRESSURE_PLATE.get(), 1).pattern("PP").define('P', plank)
                .unlockedBy(getHasName(plank), has(plank)).save(writer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModBlocks.RADIATION_WOOD_BUTTON.get())
                .requires(plank).unlockedBy(getHasName(plank), has(plank)).save(writer);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, plank, 4).requires(ModBlocks.RADIATION_LOG.get())
                .unlockedBy(getHasName(ModBlocks.RADIATION_LOG.get()), has(ModBlocks.RADIATION_LOG.get())).save(writer, ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "radiation_planks_from_log"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, plank, 4).requires(ModBlocks.RADIATION_WOOD.get())
                .unlockedBy(getHasName(ModBlocks.RADIATION_WOOD.get()), has(ModBlocks.RADIATION_WOOD.get())).save(writer, ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "radiation_planks_from_wood"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, plank, 4).requires(ModBlocks.RADIATION_STRIPPED_LOG.get())
                .unlockedBy(getHasName(ModBlocks.RADIATION_STRIPPED_LOG.get()), has(ModBlocks.RADIATION_STRIPPED_LOG.get())).save(writer, ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "radiation_planks_from_stripped_log"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, plank, 4).requires(ModBlocks.RADIATION_STRIPPED_WOOD.get())
                .unlockedBy(getHasName(ModBlocks.RADIATION_STRIPPED_WOOD.get()), has(ModBlocks.RADIATION_STRIPPED_WOOD.get())).save(writer, ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "radiation_planks_from_stripped_wood"));
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_WOOD.get(), 3)
                .pattern("##").pattern("##").define('#', ModBlocks.RADIATION_LOG.get()).unlockedBy(getHasName(ModBlocks.RADIATION_LOG.get()), has(ModBlocks.RADIATION_LOG.get())).save(writer);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATION_STRIPPED_WOOD.get(), 3)
                .pattern("##").pattern("##").define('#', ModBlocks.RADIATION_STRIPPED_LOG.get()).unlockedBy(getHasName(ModBlocks.RADIATION_STRIPPED_LOG.get()), has(ModBlocks.RADIATION_STRIPPED_LOG.get())).save(writer);
        net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smelting(Ingredient.of(log), RecipeCategory.MISC,
                Items.CHARCOAL, 0.15F, 200).unlockedBy(getHasName(log), has(log))
                .save(writer, ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "charcoal_from_radiation_log"));
    }
    /** 原版砂岩加工链：同色沙合成、切制、錾制、平滑烧制和对应切石机配方。 */
    private void radiationSandstoneRecipes(Consumer<FinishedRecipe> writer) {
        net.minecraft.world.level.block.Block[][] families = {
                { ModBlocks.RADIATION_SAND.get(), ModBlocks.RADIATION_SANDSTONE.get(), ModBlocks.RADIATION_CUT_SANDSTONE.get(), ModBlocks.RADIATION_CHISELED_SANDSTONE.get(), ModBlocks.RADIATION_SMOOTH_SANDSTONE.get(), ModBlocks.RADIATION_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_SANDSTONE_STAIRS.get(), ModBlocks.RADIATION_SANDSTONE_WALL.get(), ModBlocks.RADIATION_CUT_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_SMOOTH_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_SMOOTH_SANDSTONE_STAIRS.get() },
                { ModBlocks.RADIATION_YELLOW_SAND.get(), ModBlocks.RADIATION_YELLOW_SANDSTONE.get(), ModBlocks.RADIATION_YELLOW_CUT_SANDSTONE.get(), ModBlocks.RADIATION_YELLOW_CHISELED_SANDSTONE.get(), ModBlocks.RADIATION_YELLOW_SMOOTH_SANDSTONE.get(), ModBlocks.RADIATION_YELLOW_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_YELLOW_SANDSTONE_STAIRS.get(), ModBlocks.RADIATION_YELLOW_SANDSTONE_WALL.get(), ModBlocks.RADIATION_YELLOW_CUT_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_YELLOW_SMOOTH_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_YELLOW_SMOOTH_SANDSTONE_STAIRS.get() },
                { ModBlocks.RADIATION_RED_SAND.get(), ModBlocks.RADIATION_RED_SANDSTONE.get(), ModBlocks.RADIATION_RED_CUT_SANDSTONE.get(), ModBlocks.RADIATION_RED_CHISELED_SANDSTONE.get(), ModBlocks.RADIATION_RED_SMOOTH_SANDSTONE.get(), ModBlocks.RADIATION_RED_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_RED_SANDSTONE_STAIRS.get(), ModBlocks.RADIATION_RED_SANDSTONE_WALL.get(), ModBlocks.RADIATION_RED_CUT_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_RED_SMOOTH_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_RED_SMOOTH_SANDSTONE_STAIRS.get() },
                { ModBlocks.RADIATION_WHITE_SAND.get(), ModBlocks.RADIATION_WHITE_SANDSTONE.get(), ModBlocks.RADIATION_WHITE_CUT_SANDSTONE.get(), ModBlocks.RADIATION_WHITE_CHISELED_SANDSTONE.get(), ModBlocks.RADIATION_WHITE_SMOOTH_SANDSTONE.get(), ModBlocks.RADIATION_WHITE_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_WHITE_SANDSTONE_STAIRS.get(), ModBlocks.RADIATION_WHITE_SANDSTONE_WALL.get(), ModBlocks.RADIATION_WHITE_CUT_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_WHITE_SMOOTH_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_WHITE_SMOOTH_SANDSTONE_STAIRS.get() },
                { ModBlocks.RADIATION_BLACK_SAND.get(), ModBlocks.RADIATION_BLACK_SANDSTONE.get(), ModBlocks.RADIATION_BLACK_CUT_SANDSTONE.get(), ModBlocks.RADIATION_BLACK_CHISELED_SANDSTONE.get(), ModBlocks.RADIATION_BLACK_SMOOTH_SANDSTONE.get(), ModBlocks.RADIATION_BLACK_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_BLACK_SANDSTONE_STAIRS.get(), ModBlocks.RADIATION_BLACK_SANDSTONE_WALL.get(), ModBlocks.RADIATION_BLACK_CUT_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_BLACK_SMOOTH_SANDSTONE_SLAB.get(), ModBlocks.RADIATION_BLACK_SMOOTH_SANDSTONE_STAIRS.get() }
        };
        for (var f : families) {
            var sand = f[0]; var plain = f[1]; var cut = f[2]; var chiseled = f[3]; var smooth = f[4];
            var slab = f[5]; var stairs = f[6]; var wall = f[7];
            var cutSlab = f[8]; var smoothSlab = f[9]; var smoothStairs = f[10];
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, plain)
                    .pattern("##").pattern("##").define('#', sand)
                    .unlockedBy(getHasName(sand), has(sand)).save(writer);
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, cut, 4)
                    .pattern("##").pattern("##").define('#', plain)
                    .unlockedBy(getHasName(plain), has(plain)).save(writer);
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, chiseled)
                    .pattern("#").pattern("#").define('#', slab)
                    .unlockedBy(getHasName(slab), has(slab)).save(writer);
            slabBuilder(RecipeCategory.BUILDING_BLOCKS, slab, Ingredient.of(plain, chiseled))
                    .unlockedBy(getHasName(plain), has(plain)).save(writer);
            stairBuilder(stairs, Ingredient.of(plain, chiseled, cut))
                    .unlockedBy(getHasName(plain), has(plain)).save(writer);
            slabBuilder(RecipeCategory.BUILDING_BLOCKS, cutSlab, Ingredient.of(cut))
                    .unlockedBy(getHasName(cut), has(cut)).save(writer);
            slabBuilder(RecipeCategory.BUILDING_BLOCKS, smoothSlab, Ingredient.of(smooth))
                    .unlockedBy(getHasName(smooth), has(smooth)).save(writer);
            stairBuilder(smoothStairs, Ingredient.of(smooth))
                    .unlockedBy(getHasName(smooth), has(smooth)).save(writer);
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, wall, 6)
                    .pattern("###").pattern("###").define('#', plain)
                    .unlockedBy(getHasName(plain), has(plain)).save(writer);
            radiationSmelting(writer, java.util.List.of(plain), RecipeCategory.BUILDING_BLOCKS,
                    smooth, 0.1F, 200, getItemName(smooth));
            radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, chiseled, plain, 1);
            radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, cut, plain, 1);
            radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, cutSlab, cut, 2);
            radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, cutSlab, plain, 2);
            radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, slab, plain, 2);
            radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, stairs, plain, 1);
            radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, wall, plain, 1);
            radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, smoothSlab, smooth, 2);
            radiationStonecutting(writer, RecipeCategory.BUILDING_BLOCKS, smoothStairs, smooth, 1);
        }
    }

}
