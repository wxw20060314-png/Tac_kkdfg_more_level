package com.kkdfg.Tacz_morelevel.dategen;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.block.ModBlocks;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.*;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Tacz_MoreLevel.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        radiationIronBuildingModels();
        radiationSandstoneModels();
        radiationWoodModels();
        radiationPlantModels();
        simpleBlockWithItem(
                ModBlocks.EXPLOSION_PROOF_STEEL_BLOCK.get(),
                cubeAll(ModBlocks.EXPLOSION_PROOF_STEEL_BLOCK.get()));

        // 完整方块先生成，双台阶和物品模型随后引用。
        for (var entry : ModBlocks.RADIATION_BLOCKS) {
            Block block = entry.get();
            if (ModBlocks.RADIATION_SANDSTONE_BLOCKS.contains(entry)) continue;
            if (block instanceof SlabBlock || block instanceof StairBlock || block instanceof WallBlock
                    || block instanceof ButtonBlock || block instanceof PressurePlateBlock) continue;
            if (block == ModBlocks.RADIATION_GRASS_BLOCK.get()) {
                var grass = models().cubeBottomTop("radiation_grass_block",
                        modLoc("block/radiation_grass_block_side"), modLoc("block/radiation_dirt"),
                        modLoc("block/radiation_grass_block_top"));
                var snowy = models().cubeBottomTop("radiation_grass_block_snow",
                        modLoc("block/radiation_grass_block_snow"), modLoc("block/radiation_dirt"),
                        mcLoc("block/snow"));
                getVariantBuilder(block).partialState()
                        .with(net.minecraft.world.level.block.SnowyDirtBlock.SNOWY, false)
                        .modelForState().modelFile(grass).addModel();
                getVariantBuilder(block).partialState()
                        .with(net.minecraft.world.level.block.SnowyDirtBlock.SNOWY, true)
                        .modelForState().modelFile(snowy).addModel();
                simpleBlockItem(block, grass);
            } else if (block == ModBlocks.RADIATION_CHISELED_STONE_BRICKS.get()) {
                simpleBlockWithItem(block, models().cubeColumn(entry.getId().getPath(),
                        modLoc("block/radiation_chiseled_stone_bricks_side"),
                        modLoc("block/radiation_chiseled_stone_bricks_top")));
            } else simpleBlockWithItem(block, cubeAll(block));
        }
        for (var entry : ModBlocks.RADIATION_BLOCKS) {
            Block block = entry.get();
            if (ModBlocks.RADIATION_SANDSTONE_BLOCKS.contains(entry)) continue;
            String name = entry.getId().getPath();
            String base = name.replaceFirst("_(slab|stairs|wall|button|pressure_plate)$", "");
            if (base.equals("radiation_stone_brick")) base = "radiation_stone_bricks";
            if (base.equals("radiation_brick")) base = "radiation_bricks";
            var texture = modLoc("block/" + base);
            if (block instanceof SlabBlock slab) {
                if (block == ModBlocks.RADIATION_SMOOTH_STONE_SLAB.get()) {
                    slabBlock(slab, modLoc("block/" + base), modLoc("block/radiation_smooth_stone_slab_side"), texture, texture);
                } else slabBlock(slab, modLoc("block/" + base), texture);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof StairBlock stairs) {
                stairsBlock(stairs, texture);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof WallBlock wall) {
                wallBlock(wall, texture);
                simpleBlockItem(block, models().wallInventory(name + "_inventory", texture));
            } else if (block instanceof ButtonBlock button) {
                buttonBlock(button, texture);
                simpleBlockItem(block, models().buttonInventory(name + "_inventory", texture));
            } else if (block instanceof PressurePlateBlock plate) {
                pressurePlateBlock(plate, texture);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            }
        }

    }

    /** 木材模型独立生成，避免石材命名规则误处理原木和木板衍生物。 */
    private void radiationWoodModels() {
        var planks = modLoc("block/radiation_planks");
        for (var entry : ModBlocks.RADIATION_WOOD_BLOCKS) {
            Block block = entry.get();
            String name = entry.getId().getPath();
            if (block instanceof RotatedPillarBlock pillar) {
                boolean stripped = name.contains("stripped");
                var bark = modLoc(stripped ? "block/radiation_stripped_log" : "block/radiation_log");
                var end = name.endsWith("wood") ? bark : modLoc(stripped ? "block/radiation_stripped_log_top" : "block/radiation_log_top");
                axisBlock(pillar, bark, end);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof SlabBlock slab) {
                slabBlock(slab, modLoc("block/radiation_planks"), planks);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof StairBlock stairs) {
                stairsBlock(stairs, planks);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof FenceBlock fence) {
                fenceBlock(fence, planks);
                simpleBlockItem(block, models().fenceInventory(name + "_inventory", planks));
            } else if (block instanceof FenceGateBlock gate) {
                fenceGateBlock(gate, planks);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof ButtonBlock button) {
                buttonBlock(button, planks);
                simpleBlockItem(block, models().buttonInventory(name + "_inventory", planks));
            } else if (block instanceof PressurePlateBlock plate) {
                pressurePlateBlock(plate, planks);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof DoorBlock door) {
                doorBlockWithRenderType(door, modLoc("block/radiation_door_bottom"), modLoc("block/radiation_door_top"), "cutout");
                itemModels().basicItem(block.asItem());
            } else if (block instanceof TrapDoorBlock trapdoor) {
                trapdoorBlockWithRenderType(trapdoor, modLoc("block/radiation_trapdoor"), true, "cutout");
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name + "_bottom")));
            } else if (block instanceof LeavesBlock) {
                simpleBlockWithItem(block, models().cubeAll(name, modLoc("block/radiation_leaves")).renderType("cutout_mipped"));
            } else if (block instanceof SaplingBlock) {
                simpleBlock(block, models().cross(name, modLoc("block/radiation_sapling")).renderType("cutout"));
                itemModels().withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/radiation_sapling"));
            } else simpleBlockWithItem(block, cubeAll(block));
        }
    }

    private void radiationPlantModels() {
        for (var entry : ModBlocks.RADIATION_PLANT_BLOCKS) {
            String name = entry.getId().getPath();
            Block block = entry.get();
            if (block == ModBlocks.RADIATION_TALL_GRASS.get()) {
                var lower = models().cross(name + "_bottom", modLoc("block/" + name + "_bottom")).renderType("cutout");
                var upper = models().cross(name + "_top", modLoc("block/" + name + "_top")).renderType("cutout");
                getVariantBuilder(block).partialState()
                        .with(DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
                        .modelForState().modelFile(lower).addModel();
                getVariantBuilder(block).partialState()
                        .with(DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)
                        .modelForState().modelFile(upper).addModel();
                itemModels().withExistingParent(name, mcLoc("item/generated"))
                        .texture("layer0", modLoc("block/" + name + "_top"));
            } else {
                simpleBlock(block, models().cross(name, modLoc("block/" + name)).renderType("cutout"));
                itemModels().withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name));
            }
        }
    }
    /** 砂岩按原版分别使用顶、底、侧贴图，派生形状沿用相同材质。 */
    private void radiationSandstoneModels() {
        for (var entry : ModBlocks.RADIATION_SANDSTONE_BLOCKS) {
            Block block = entry.get();
            String name = entry.getId().getPath();
            String base = name.replaceFirst("_(slab|stairs|wall)$", "");
            String regular = base.replace("_cut_sandstone", "_sandstone")
                    .replace("_chiseled_sandstone", "_sandstone")
                    .replace("_smooth_sandstone", "_sandstone");
            var top = modLoc("block/" + regular + "_top");
            var bottom = modLoc("block/" + regular + "_bottom");
            var side = modLoc("block/" + base);
            boolean smooth = base.contains("_smooth_sandstone");
            boolean cutOrChiseled = base.contains("_cut_sandstone") || base.contains("_chiseled_sandstone");
            if (smooth) {
                side = top;
                bottom = top;
            } else if (cutOrChiseled) {
                bottom = top;
            }
            if (block instanceof SlabBlock slab) {
                slabBlock(slab, modLoc("block/" + base), side, bottom, top);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof StairBlock stairs) {
                stairsBlock(stairs, side, bottom, top);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof WallBlock wall) {
                wallBlock(wall, side);
                simpleBlockItem(block, models().wallInventory(name + "_inventory", side));
            } else if (smooth) {
                simpleBlockWithItem(block, models().cubeAll(name, top));
            } else if (cutOrChiseled) {
                simpleBlockWithItem(block, models().cubeColumn(name, side, top));
            } else {
                simpleBlockWithItem(block, models().cubeBottomTop(name, side, bottom, top));
            }
        }
    }

    /** 辐射铁件按其真实形状生成模型；门、栏杆、格栅使用透明裁切。 */
    private void radiationIronBuildingModels() {
        var iron = modLoc("block/radiation_iron_block");
        for (var entry : ModBlocks.RADIATION_IRON_BUILDING_BLOCKS) {
            Block block = entry.get();
            String name = entry.getId().getPath();
            var texture = modLoc("block/" + name);
            if (block instanceof SlabBlock slab) {
                slabBlock(slab, modLoc("block/radiation_iron_block"), iron);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof StairBlock stairs) {
                stairsBlock(stairs, iron);
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name)));
            } else if (block instanceof DoorBlock door) {
                doorBlockWithRenderType(door, modLoc("block/" + name + "_bottom"),
                        modLoc("block/" + name + "_top"), "cutout");
                itemModels().basicItem(block.asItem());
            } else if (block instanceof TrapDoorBlock trapdoor) {
                trapdoorBlockWithRenderType(trapdoor, texture, false, "cutout");
                simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name + "_bottom")));
            } else if (block instanceof IronBarsBlock bars) {
                paneBlockWithRenderType(bars, texture, iron, "cutout");
                itemModels().withExistingParent(name, mcLoc("item/generated")).texture("layer0", texture);
            } else {
                var model = models().cubeAll(name, texture);
                if (block == ModBlocks.RADIATION_IRON_GRATE.get()) model.renderType("cutout");
                simpleBlockWithItem(block, model);
            }
        }
    }

}
