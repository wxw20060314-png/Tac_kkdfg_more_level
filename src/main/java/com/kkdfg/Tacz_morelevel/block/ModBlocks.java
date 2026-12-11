package com.kkdfg.Tacz_morelevel.block;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.block.custom.FrozenLandmineBlock;
import com.kkdfg.Tacz_morelevel.block.custom.LandmineBlock;
import com.kkdfg.Tacz_morelevel.block.custom.LimitedSpawnerBlock;
import com.kkdfg.Tacz_morelevel.block.custom.MolotovFireBlock;
import com.kkdfg.Tacz_morelevel.block.custom.BlackMarketContactBlock;
import com.kkdfg.Tacz_morelevel.block.custom.PluginWorkbenchBlock;
import com.kkdfg.Tacz_morelevel.block.custom.SignalSummoningBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.GravelBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 模组方块注册。
 *
 * <p>编码约定见仓库根目录 {@code Tacz_morelevel规范手册.txt}。
 */
public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Tacz_MoreLevel.MOD_ID);

    public static final RegistryObject<Block> MOLOTOV_FIRE =
            BLOCKS.register(
                    "molotov_fire",
                    () -> new MolotovFireBlock(BlockBehaviour.Properties.copy(Blocks.SOUL_FIRE)));

    public static final RegistryObject<Block> LANDMINE =
            BLOCKS.register(
                    "landmine",
                    () ->
                            new LandmineBlock(
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.COLOR_GRAY)
                                            .sound(SoundType.METAL)
                                            .strength(2.0F, 6.0F)
                                            .noOcclusion()));

    public static final RegistryObject<Block> FROZEN_LANDMINE =
            BLOCKS.register(
                    "frozen_landmine",
                    () ->
                            new FrozenLandmineBlock(
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.ICE)
                                            .sound(SoundType.METAL)
                                            .strength(2.0F, 6.0F)
                                            .noOcclusion()));

    /** 特种兵召唤方块：与附魔台相同的硬度/爆炸抗性；非完整碰撞箱。 */
    public static final RegistryObject<Block> SIGNAL_SUMMONING_BLOCK =
            BLOCKS.register(
                    "signal_summoning_block",
                    () ->
                            new SignalSummoningBlock(
                                    BlockBehaviour.Properties.copy(Blocks.ENCHANTING_TABLE)));

    /** 黑市联络系统：与附魔台相同的硬度/爆炸抗性；需铁镐挖掘。 */
    public static final RegistryObject<Block> BLACK_MARKET_CONTACT =
            BLOCKS.register(
                    "black_market_contact",
                    () ->
                            new BlackMarketContactBlock(
                                    BlockBehaviour.Properties.copy(Blocks.ENCHANTING_TABLE)));

    /** 限次刷怪笼：外观与原版刷怪笼相同。 */
    public static final RegistryObject<Block> LIMITED_SPAWNER =
            BLOCKS.register(
                    "limited_spawner",
                    () -> new LimitedSpawnerBlock(BlockBehaviour.Properties.copy(Blocks.SPAWNER)));

    /** 插件装备台：装上/拆下防弹盔甲插件；GeckoLib 外观。 */
    public static final RegistryObject<Block> PLUGIN_WORKBENCH =
            BLOCKS.register(
                    "plugin_workbench",
                    () ->
                            new PluginWorkbenchBlock(
                                    BlockBehaviour.Properties.copy(Blocks.SMITHING_TABLE)
                                            .noOcclusion()));

    /** 防爆钢块：硬度 100，爆炸抗性 600；需正确工具掉落。 */
    public static final RegistryObject<Block> EXPLOSION_PROOF_STEEL_BLOCK =
            BLOCKS.register(
                    "explosion_proof_steel_block",
                    () ->
                            new Block(
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .sound(SoundType.METAL)
                                            .strength(500.0F, 10.0F)
                                            .requiresCorrectToolForDrops()));

    /** 固定 4×5 战争门框：生存不可挖掘、无掉落、不可被活塞推动。 */
    public static final RegistryObject<Block> WAR_PORTAL_FRAME = BLOCKS.register("war_portal_frame",
            () -> new com.kkdfg.Tacz_morelevel.block.custom.WarPortalFrameBlock(
                    BlockBehaviour.Properties.copy(Blocks.BEDROCK).sound(SoundType.METAL).noLootTable()
                            .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    /** 门面由完整框架生成，不注册 BlockItem；光照只影响明亮程度，不提供彩色照明。 */
    public static final RegistryObject<Block> WAR_PORTAL = BLOCKS.register("war_portal",
            () -> new com.kkdfg.Tacz_morelevel.block.custom.WarPortalBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(-1.0F, 3600000.0F)
                            .noCollission().noOcclusion().noLootTable().lightLevel(state -> 11)
                            .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));

    // 辐射之地基础建材：沿用原版行为类和对应参数，不添加接触伤害。
    public static final RegistryObject<Block> RADIATION_STONE =
            BLOCKS.register("radiation_stone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> RADIATION_STONE_SLAB =
            BLOCKS.register("radiation_stone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.STONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_STONE_STAIRS =
            BLOCKS.register("radiation_stone_stairs", () -> new StairBlock(() -> RADIATION_STONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.STONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_STONE_BUTTON =
            BLOCKS.register("radiation_stone_button", () -> new ButtonBlock(BlockBehaviour.Properties.copy(Blocks.STONE_BUTTON), BlockSetType.STONE, 20, false));

    public static final RegistryObject<Block> RADIATION_STONE_PRESSURE_PLATE =
            BLOCKS.register("radiation_stone_pressure_plate", () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.MOBS, BlockBehaviour.Properties.copy(Blocks.STONE_PRESSURE_PLATE), BlockSetType.STONE));

    public static final RegistryObject<Block> RADIATION_COBBLESTONE =
            BLOCKS.register("radiation_cobblestone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.COBBLESTONE)));

    public static final RegistryObject<Block> RADIATION_COBBLESTONE_SLAB =
            BLOCKS.register("radiation_cobblestone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.COBBLESTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_COBBLESTONE_STAIRS =
            BLOCKS.register("radiation_cobblestone_stairs", () -> new StairBlock(() -> RADIATION_COBBLESTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.COBBLESTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_COBBLESTONE_WALL =
            BLOCKS.register("radiation_cobblestone_wall", () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.COBBLESTONE_WALL)));

    public static final RegistryObject<Block> RADIATION_SMOOTH_STONE =
            BLOCKS.register("radiation_smooth_stone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SMOOTH_STONE)));

    public static final RegistryObject<Block> RADIATION_SMOOTH_STONE_SLAB =
            BLOCKS.register("radiation_smooth_stone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SMOOTH_STONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_STONE_BRICKS =
            BLOCKS.register("radiation_stone_bricks", () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE_BRICKS)));

    public static final RegistryObject<Block> RADIATION_STONE_BRICK_SLAB =
            BLOCKS.register("radiation_stone_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.STONE_BRICK_SLAB)));

    public static final RegistryObject<Block> RADIATION_STONE_BRICK_STAIRS =
            BLOCKS.register("radiation_stone_brick_stairs", () -> new StairBlock(() -> RADIATION_STONE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.STONE_BRICK_STAIRS)));

    public static final RegistryObject<Block> RADIATION_STONE_BRICK_WALL =
            BLOCKS.register("radiation_stone_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.STONE_BRICK_WALL)));

    public static final RegistryObject<Block> RADIATION_CRACKED_STONE_BRICKS =
            BLOCKS.register("radiation_cracked_stone_bricks", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CRACKED_STONE_BRICKS)));

    public static final RegistryObject<Block> RADIATION_CHISELED_STONE_BRICKS =
            BLOCKS.register("radiation_chiseled_stone_bricks", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CHISELED_STONE_BRICKS)));

    // 黄绿色辐射黏土砖：只复用原版建材行为，和辐射石砖分别注册。
    public static final RegistryObject<Block> RADIATION_BRICKS =
            BLOCKS.register("radiation_bricks", () -> new Block(BlockBehaviour.Properties.copy(Blocks.BRICKS)));
    public static final RegistryObject<Block> RADIATION_BRICK_SLAB =
            BLOCKS.register("radiation_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.BRICK_SLAB)));
    public static final RegistryObject<Block> RADIATION_BRICK_STAIRS =
            BLOCKS.register("radiation_brick_stairs", () -> new StairBlock(() -> RADIATION_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.BRICK_STAIRS)));
    public static final RegistryObject<Block> RADIATION_BRICK_WALL =
            BLOCKS.register("radiation_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.BRICK_WALL)));
    public static final RegistryObject<Block> RADIATION_CRACKED_BRICKS =
            BLOCKS.register("radiation_cracked_bricks", () -> new Block(BlockBehaviour.Properties.copy(Blocks.BRICKS)));
    public static final RegistryObject<Block> RADIATION_MOSSY_BRICKS =
            BLOCKS.register("radiation_mossy_bricks", () -> new Block(BlockBehaviour.Properties.copy(Blocks.BRICKS)));

    // 与铁矿相同硬度和工具要求；掉落与矿脉由数据文件管理，不增加接触辐射。
    public static final RegistryObject<Block> RADIATION_IRON_ORE =
            BLOCKS.register("radiation_iron_ore", () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_ORE)));

    /** 辐射铁锭的九合一存储方块，参数沿用铁块。 */
    public static final RegistryObject<Block> RADIATION_IRON_BLOCK =
            BLOCKS.register("radiation_iron_block", () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    // 辐射铁建筑衍生物：原版形状与专用模型；掉落与配方后续补齐。
    /** 铁台阶与楼梯沿用辐射铁块的硬度和工具要求。 */
    public static final RegistryObject<Block> RADIATION_IRON_SLAB =
            BLOCKS.register("radiation_iron_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    public static final RegistryObject<Block> RADIATION_IRON_STAIRS =
            BLOCKS.register("radiation_iron_stairs", () -> new StairBlock(() -> RADIATION_IRON_BLOCK.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    /** 铁板、铆钉与锈蚀变体先注册普通完整方块，外观后续通过模型和贴图区分。 */
    public static final RegistryObject<Block> RADIATION_IRON_PLATE =
            BLOCKS.register("radiation_iron_plate", () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    public static final RegistryObject<Block> RADIATION_RIVETED_IRON_BLOCK =
            BLOCKS.register("radiation_riveted_iron_block", () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    public static final RegistryObject<Block> RADIATION_RUSTED_IRON_BLOCK =
            BLOCKS.register("radiation_rusted_iron_block", () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    /** 格栅保留完整支撑和碰撞面，关闭遮挡以供后续镂空贴图使用。 */
    public static final RegistryObject<Block> RADIATION_IRON_GRATE =
            BLOCKS.register("radiation_iron_grate", () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).noOcclusion()));

    /** 栏杆沿用原版连接逻辑。 */
    public static final RegistryObject<Block> RADIATION_IRON_BARS =
            BLOCKS.register("radiation_iron_bars", () -> new net.minecraft.world.level.block.IronBarsBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BARS)));

    /** 铁门和铁活板门采用原版铁质规则，由红石控制开关。 */
    public static final RegistryObject<Block> RADIATION_IRON_DOOR =
            BLOCKS.register("radiation_iron_door", () -> new DoorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_DOOR), BlockSetType.IRON));

    public static final RegistryObject<Block> RADIATION_IRON_TRAPDOOR =
            BLOCKS.register("radiation_iron_trapdoor", () -> new TrapDoorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_TRAPDOOR), BlockSetType.IRON));

    /** 单独收集建筑铁件，供物品注册及后续专门的数据生成逻辑使用。 */
    public static final java.util.List<RegistryObject<Block>> RADIATION_IRON_BUILDING_BLOCKS = java.util.List.of(
            RADIATION_IRON_SLAB,
            RADIATION_IRON_STAIRS,
            RADIATION_IRON_PLATE,
            RADIATION_RIVETED_IRON_BLOCK,
            RADIATION_RUSTED_IRON_BLOCK,
            RADIATION_IRON_GRATE,
            RADIATION_IRON_BARS,
            RADIATION_IRON_DOOR,
            RADIATION_IRON_TRAPDOOR);

    public static final RegistryObject<Block> RADIATION_DIRT =
            BLOCKS.register("radiation_dirt", () -> new com.kkdfg.Tacz_morelevel.block.custom.RadiationDirtBlock(BlockBehaviour.Properties.copy(Blocks.DIRT)));

    /** 地表草方块；随机刻传播与退化均限定为辐射泥土。 */
    public static final RegistryObject<Block> RADIATION_GRASS_BLOCK =
            BLOCKS.register("radiation_grass_block", () -> new com.kkdfg.Tacz_morelevel.block.custom.RadiationGrassSoilBlock(
                    BlockBehaviour.Properties.copy(Blocks.GRASS_BLOCK)));

    public static final RegistryObject<Block> RADIATION_SAND =
            BLOCKS.register("radiation_sand", () -> new SandBlock(0x70745B, BlockBehaviour.Properties.copy(Blocks.SAND)));

    // 辐射沙颜色变种：原版下落行为；颜色参数仅用于下落粒子。
    public static final RegistryObject<Block> RADIATION_YELLOW_SAND =
            BLOCKS.register("radiation_yellow_sand", () -> new SandBlock(0x635239, BlockBehaviour.Properties.copy(Blocks.SAND)));

    public static final RegistryObject<Block> RADIATION_RED_SAND =
            BLOCKS.register("radiation_red_sand", () -> new SandBlock(0x70433C, BlockBehaviour.Properties.copy(Blocks.RED_SAND)));

    public static final RegistryObject<Block> RADIATION_WHITE_SAND =
            BLOCKS.register("radiation_white_sand", () -> new SandBlock(0x737B69, BlockBehaviour.Properties.copy(Blocks.SAND)));

    public static final RegistryObject<Block> RADIATION_BLACK_SAND =
            BLOCKS.register("radiation_black_sand", () -> new SandBlock(0x151D11, BlockBehaviour.Properties.copy(Blocks.SAND)));

    // 每个颜色均包含原版的四种砂岩本体及六种建筑变体。
    public static final RegistryObject<Block> RADIATION_SANDSTONE =
            BLOCKS.register("radiation_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_CUT_SANDSTONE =
            BLOCKS.register("radiation_cut_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_CHISELED_SANDSTONE =
            BLOCKS.register("radiation_chiseled_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CHISELED_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_SMOOTH_SANDSTONE =
            BLOCKS.register("radiation_smooth_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_SANDSTONE_SLAB =
            BLOCKS.register("radiation_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_sandstone_stairs", () -> new StairBlock(() -> RADIATION_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SANDSTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_SANDSTONE_WALL =
            BLOCKS.register("radiation_sandstone_wall", () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_WALL)));

    public static final RegistryObject<Block> RADIATION_CUT_SANDSTONE_SLAB =
            BLOCKS.register("radiation_cut_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_SMOOTH_SANDSTONE_SLAB =
            BLOCKS.register("radiation_smooth_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_SMOOTH_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_smooth_sandstone_stairs", () -> new StairBlock(() -> RADIATION_SMOOTH_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_YELLOW_SANDSTONE =
            BLOCKS.register("radiation_yellow_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_YELLOW_CUT_SANDSTONE =
            BLOCKS.register("radiation_yellow_cut_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_YELLOW_CHISELED_SANDSTONE =
            BLOCKS.register("radiation_yellow_chiseled_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CHISELED_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_YELLOW_SMOOTH_SANDSTONE =
            BLOCKS.register("radiation_yellow_smooth_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_YELLOW_SANDSTONE_SLAB =
            BLOCKS.register("radiation_yellow_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_YELLOW_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_yellow_sandstone_stairs", () -> new StairBlock(() -> RADIATION_YELLOW_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SANDSTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_YELLOW_SANDSTONE_WALL =
            BLOCKS.register("radiation_yellow_sandstone_wall", () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_WALL)));

    public static final RegistryObject<Block> RADIATION_YELLOW_CUT_SANDSTONE_SLAB =
            BLOCKS.register("radiation_yellow_cut_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_YELLOW_SMOOTH_SANDSTONE_SLAB =
            BLOCKS.register("radiation_yellow_smooth_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_YELLOW_SMOOTH_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_yellow_smooth_sandstone_stairs", () -> new StairBlock(() -> RADIATION_YELLOW_SMOOTH_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_RED_SANDSTONE =
            BLOCKS.register("radiation_red_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_RED_CUT_SANDSTONE =
            BLOCKS.register("radiation_red_cut_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_RED_CHISELED_SANDSTONE =
            BLOCKS.register("radiation_red_chiseled_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CHISELED_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_RED_SMOOTH_SANDSTONE =
            BLOCKS.register("radiation_red_smooth_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_RED_SANDSTONE_SLAB =
            BLOCKS.register("radiation_red_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_RED_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_red_sandstone_stairs", () -> new StairBlock(() -> RADIATION_RED_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SANDSTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_RED_SANDSTONE_WALL =
            BLOCKS.register("radiation_red_sandstone_wall", () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_WALL)));

    public static final RegistryObject<Block> RADIATION_RED_CUT_SANDSTONE_SLAB =
            BLOCKS.register("radiation_red_cut_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_RED_SMOOTH_SANDSTONE_SLAB =
            BLOCKS.register("radiation_red_smooth_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_RED_SMOOTH_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_red_smooth_sandstone_stairs", () -> new StairBlock(() -> RADIATION_RED_SMOOTH_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_WHITE_SANDSTONE =
            BLOCKS.register("radiation_white_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_WHITE_CUT_SANDSTONE =
            BLOCKS.register("radiation_white_cut_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_WHITE_CHISELED_SANDSTONE =
            BLOCKS.register("radiation_white_chiseled_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CHISELED_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_WHITE_SMOOTH_SANDSTONE =
            BLOCKS.register("radiation_white_smooth_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_WHITE_SANDSTONE_SLAB =
            BLOCKS.register("radiation_white_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_WHITE_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_white_sandstone_stairs", () -> new StairBlock(() -> RADIATION_WHITE_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SANDSTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_WHITE_SANDSTONE_WALL =
            BLOCKS.register("radiation_white_sandstone_wall", () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_WALL)));

    public static final RegistryObject<Block> RADIATION_WHITE_CUT_SANDSTONE_SLAB =
            BLOCKS.register("radiation_white_cut_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_WHITE_SMOOTH_SANDSTONE_SLAB =
            BLOCKS.register("radiation_white_smooth_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_WHITE_SMOOTH_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_white_smooth_sandstone_stairs", () -> new StairBlock(() -> RADIATION_WHITE_SMOOTH_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_BLACK_SANDSTONE =
            BLOCKS.register("radiation_black_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_BLACK_CUT_SANDSTONE =
            BLOCKS.register("radiation_black_cut_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_BLACK_CHISELED_SANDSTONE =
            BLOCKS.register("radiation_black_chiseled_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.CHISELED_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_BLACK_SMOOTH_SANDSTONE =
            BLOCKS.register("radiation_black_smooth_sandstone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE)));

    public static final RegistryObject<Block> RADIATION_BLACK_SANDSTONE_SLAB =
            BLOCKS.register("radiation_black_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_BLACK_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_black_sandstone_stairs", () -> new StairBlock(() -> RADIATION_BLACK_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SANDSTONE_STAIRS)));

    public static final RegistryObject<Block> RADIATION_BLACK_SANDSTONE_WALL =
            BLOCKS.register("radiation_black_sandstone_wall", () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.SANDSTONE_WALL)));

    public static final RegistryObject<Block> RADIATION_BLACK_CUT_SANDSTONE_SLAB =
            BLOCKS.register("radiation_black_cut_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.CUT_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_BLACK_SMOOTH_SANDSTONE_SLAB =
            BLOCKS.register("radiation_black_smooth_sandstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_SLAB)));

    public static final RegistryObject<Block> RADIATION_BLACK_SMOOTH_SANDSTONE_STAIRS =
            BLOCKS.register("radiation_black_smooth_sandstone_stairs", () -> new StairBlock(() -> RADIATION_BLACK_SMOOTH_SANDSTONE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.SMOOTH_SANDSTONE_STAIRS)));

    /** 沙类统一用于沙子标签及铲子挖掘分类。 */
    public static final java.util.List<RegistryObject<Block>> RADIATION_SANDS = java.util.List.of(
            RADIATION_SAND, RADIATION_YELLOW_SAND, RADIATION_RED_SAND, RADIATION_WHITE_SAND, RADIATION_BLACK_SAND);

    /** 砂岩采用专门的多面材质生成逻辑，物品和掉落沿用统一注册列表。 */
    public static final java.util.List<RegistryObject<Block>> RADIATION_SANDSTONE_BLOCKS = java.util.List.of(
            RADIATION_SANDSTONE, RADIATION_CUT_SANDSTONE, RADIATION_CHISELED_SANDSTONE, RADIATION_SMOOTH_SANDSTONE, RADIATION_SANDSTONE_SLAB,
            RADIATION_SANDSTONE_STAIRS, RADIATION_SANDSTONE_WALL, RADIATION_CUT_SANDSTONE_SLAB, RADIATION_SMOOTH_SANDSTONE_SLAB, RADIATION_SMOOTH_SANDSTONE_STAIRS,
            RADIATION_YELLOW_SANDSTONE, RADIATION_YELLOW_CUT_SANDSTONE, RADIATION_YELLOW_CHISELED_SANDSTONE, RADIATION_YELLOW_SMOOTH_SANDSTONE, RADIATION_YELLOW_SANDSTONE_SLAB,
            RADIATION_YELLOW_SANDSTONE_STAIRS, RADIATION_YELLOW_SANDSTONE_WALL, RADIATION_YELLOW_CUT_SANDSTONE_SLAB, RADIATION_YELLOW_SMOOTH_SANDSTONE_SLAB, RADIATION_YELLOW_SMOOTH_SANDSTONE_STAIRS,
            RADIATION_RED_SANDSTONE, RADIATION_RED_CUT_SANDSTONE, RADIATION_RED_CHISELED_SANDSTONE, RADIATION_RED_SMOOTH_SANDSTONE, RADIATION_RED_SANDSTONE_SLAB,
            RADIATION_RED_SANDSTONE_STAIRS, RADIATION_RED_SANDSTONE_WALL, RADIATION_RED_CUT_SANDSTONE_SLAB, RADIATION_RED_SMOOTH_SANDSTONE_SLAB, RADIATION_RED_SMOOTH_SANDSTONE_STAIRS,
            RADIATION_WHITE_SANDSTONE, RADIATION_WHITE_CUT_SANDSTONE, RADIATION_WHITE_CHISELED_SANDSTONE, RADIATION_WHITE_SMOOTH_SANDSTONE, RADIATION_WHITE_SANDSTONE_SLAB,
            RADIATION_WHITE_SANDSTONE_STAIRS, RADIATION_WHITE_SANDSTONE_WALL, RADIATION_WHITE_CUT_SANDSTONE_SLAB, RADIATION_WHITE_SMOOTH_SANDSTONE_SLAB, RADIATION_WHITE_SMOOTH_SANDSTONE_STAIRS,
            RADIATION_BLACK_SANDSTONE, RADIATION_BLACK_CUT_SANDSTONE, RADIATION_BLACK_CHISELED_SANDSTONE, RADIATION_BLACK_SMOOTH_SANDSTONE, RADIATION_BLACK_SANDSTONE_SLAB,
            RADIATION_BLACK_SANDSTONE_STAIRS, RADIATION_BLACK_SANDSTONE_WALL, RADIATION_BLACK_CUT_SANDSTONE_SLAB, RADIATION_BLACK_SMOOTH_SANDSTONE_SLAB, RADIATION_BLACK_SMOOTH_SANDSTONE_STAIRS);

    public static final RegistryObject<Block> RADIATION_GRAVEL =
            BLOCKS.register("radiation_gravel", () -> new GravelBlock(BlockBehaviour.Properties.copy(Blocks.GRAVEL)));

    /** 顺序即方块创造栏的展示顺序；不包含已有功能方块。 */
    public static final java.util.List<RegistryObject<Block>> RADIATION_BLOCKS = java.util.stream.Stream.concat(java.util.List.of(
            RADIATION_STONE,
            RADIATION_IRON_ORE,
            RADIATION_IRON_BLOCK,
            RADIATION_STONE_SLAB,
            RADIATION_STONE_STAIRS,
            RADIATION_STONE_BUTTON,
            RADIATION_STONE_PRESSURE_PLATE,
            RADIATION_COBBLESTONE,
            RADIATION_COBBLESTONE_SLAB,
            RADIATION_COBBLESTONE_STAIRS,
            RADIATION_COBBLESTONE_WALL,
            RADIATION_SMOOTH_STONE,
            RADIATION_SMOOTH_STONE_SLAB,
            RADIATION_STONE_BRICKS,
            RADIATION_STONE_BRICK_SLAB,
            RADIATION_STONE_BRICK_STAIRS,
            RADIATION_STONE_BRICK_WALL,
            RADIATION_CRACKED_STONE_BRICKS,
            RADIATION_CHISELED_STONE_BRICKS,
            RADIATION_BRICKS,
            RADIATION_BRICK_SLAB,
            RADIATION_BRICK_STAIRS,
            RADIATION_BRICK_WALL,
            RADIATION_CRACKED_BRICKS,
            RADIATION_MOSSY_BRICKS,
            RADIATION_DIRT,
            RADIATION_GRASS_BLOCK,
            RADIATION_SAND,
            RADIATION_YELLOW_SAND,
            RADIATION_RED_SAND,
            RADIATION_WHITE_SAND,
            RADIATION_BLACK_SAND,
            RADIATION_GRAVEL).stream(), RADIATION_SANDSTONE_BLOCKS.stream()).toList();

    // 辐射木：原版形状、开关及生长行为；复制参数不会复制 FireBlock 的燃烧表。
    public static final RegistryObject<Block> RADIATION_LOG =
            BLOCKS.register("radiation_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LOG)) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
            });

    public static final RegistryObject<Block> RADIATION_WOOD =
            BLOCKS.register("radiation_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.OAK_WOOD)) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
            });

    public static final RegistryObject<Block> RADIATION_STRIPPED_LOG =
            BLOCKS.register("radiation_stripped_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_LOG)) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
            });

    public static final RegistryObject<Block> RADIATION_STRIPPED_WOOD =
            BLOCKS.register("radiation_stripped_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_WOOD)) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
            });

    public static final RegistryObject<Block> RADIATION_PLANKS =
            BLOCKS.register("radiation_planks", () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 20;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
            });

    public static final RegistryObject<Block> RADIATION_PLANKS_SLAB =
            BLOCKS.register("radiation_planks_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 20;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
            });

    public static final RegistryObject<Block> RADIATION_PLANKS_STAIRS =
            BLOCKS.register("radiation_planks_stairs", () -> new StairBlock(() -> RADIATION_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 20;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
            });

    public static final RegistryObject<Block> RADIATION_FENCE =
            BLOCKS.register("radiation_fence", () -> new FenceBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 20;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
            });

    public static final RegistryObject<Block> RADIATION_FENCE_GATE =
            BLOCKS.register("radiation_fence_gate", () -> new FenceGateBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE_GATE), WoodType.OAK) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 20;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 5;
                }
            });

    public static final RegistryObject<Block> RADIATION_WOOD_BUTTON =
            BLOCKS.register("radiation_wood_button", () -> new ButtonBlock(BlockBehaviour.Properties.copy(Blocks.OAK_BUTTON), BlockSetType.OAK, 30, true));

    public static final RegistryObject<Block> RADIATION_WOOD_PRESSURE_PLATE =
            BLOCKS.register("radiation_wood_pressure_plate", () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, BlockBehaviour.Properties.copy(Blocks.OAK_PRESSURE_PLATE), BlockSetType.OAK));

    public static final RegistryObject<Block> RADIATION_DOOR =
            BLOCKS.register("radiation_door", () -> new DoorBlock(BlockBehaviour.Properties.copy(Blocks.OAK_DOOR), BlockSetType.OAK));

    public static final RegistryObject<Block> RADIATION_TRAPDOOR =
            BLOCKS.register("radiation_trapdoor", () -> new TrapDoorBlock(BlockBehaviour.Properties.copy(Blocks.OAK_TRAPDOOR), BlockSetType.OAK));

    public static final RegistryObject<Block> RADIATION_LEAVES =
            BLOCKS.register("radiation_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)) {
                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 60;
                }
                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                    return 30;
                }
            });

    public static final RegistryObject<Block> RADIATION_SAPLING =
            BLOCKS.register("radiation_sapling", () -> new SaplingBlock(new com.kkdfg.Tacz_morelevel.worldgen.RadiationTreeGrower(), BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)));

    /** 巨型树苗先复用普通树苗材质，生长目标单独关联巨型活树JSON。 */
    public static final RegistryObject<Block> RADIATION_GIANT_SAPLING =
            BLOCKS.register("radiation_giant_sapling", () -> new SaplingBlock(
                    new com.kkdfg.Tacz_morelevel.worldgen.RadiationGiantTreeGrower(),
                    BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)));

    public static final java.util.List<RegistryObject<Block>> RADIATION_WOOD_BLOCKS = java.util.List.of(
            RADIATION_LOG,
            RADIATION_WOOD,
            RADIATION_STRIPPED_LOG,
            RADIATION_STRIPPED_WOOD,
            RADIATION_PLANKS,
            RADIATION_PLANKS_SLAB,
            RADIATION_PLANKS_STAIRS,
            RADIATION_FENCE,
            RADIATION_FENCE_GATE,
            RADIATION_WOOD_BUTTON,
            RADIATION_WOOD_PRESSURE_PLATE,
            RADIATION_DOOR,
            RADIATION_TRAPDOOR,
            RADIATION_LEAVES,
            RADIATION_SAPLING,
            RADIATION_GIANT_SAPLING);

    // 辐射草丛独立清单，避免套用建筑方块的自掉落和立方体模型规则。
    public static final RegistryObject<Block> RADIATION_GRASS = BLOCKS.register("radiation_grass",
            () -> new com.kkdfg.Tacz_morelevel.block.custom.RadiationGrassBlock(BlockBehaviour.Properties.copy(Blocks.GRASS)));
    public static final RegistryObject<Block> RADIATION_TALL_GRASS = BLOCKS.register("radiation_tall_grass",
            () -> new net.minecraft.world.level.block.DoublePlantBlock(BlockBehaviour.Properties.copy(Blocks.TALL_GRASS)) {
                @Override public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 100; }
                @Override public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 60; }
            });
    public static final RegistryObject<Block> RADIATION_DEAD_GRASS = BLOCKS.register("radiation_dead_grass",
            () -> new net.minecraft.world.level.block.DeadBushBlock(BlockBehaviour.Properties.copy(Blocks.DEAD_BUSH)) {
                @Override public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 100; }
                @Override public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 60; }
            });
    // 三种一格高观赏花复用原版 FlowerBlock；炖菜参数先与虞美人一致，不附加接触伤害。
    public static final RegistryObject<Block> RADIATION_GHOST_PIPE = BLOCKS.register("radiation_ghost_pipe",
            () -> new net.minecraft.world.level.block.FlowerBlock(
                    () -> net.minecraft.world.effect.MobEffects.NIGHT_VISION, 5,
                    BlockBehaviour.Properties.copy(Blocks.POPPY)
                            .lightLevel(state -> 4)));
    public static final RegistryObject<Block> RADIATION_DATURA = BLOCKS.register("radiation_datura",
            () -> new net.minecraft.world.level.block.FlowerBlock(
                    () -> net.minecraft.world.effect.MobEffects.NIGHT_VISION, 5,
                    BlockBehaviour.Properties.copy(Blocks.POPPY)));
    public static final RegistryObject<Block> RADIATION_SPIDER_LILY = BLOCKS.register("radiation_spider_lily",
            () -> new net.minecraft.world.level.block.FlowerBlock(
                    () -> net.minecraft.world.effect.MobEffects.NIGHT_VISION, 5,
                    BlockBehaviour.Properties.copy(Blocks.POPPY)
                            .lightLevel(state -> 3)));

    // 同一清单供物品、创造栏、模型生成器使用，不再单独写花卉管理类。
    public static final java.util.List<RegistryObject<Block>> RADIATION_PLANT_BLOCKS = java.util.List.of(
            RADIATION_GRASS, RADIATION_TALL_GRASS, RADIATION_DEAD_GRASS,
            RADIATION_GHOST_PIPE, RADIATION_DATURA, RADIATION_SPIDER_LILY);

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private ModBlocks() {}
}
