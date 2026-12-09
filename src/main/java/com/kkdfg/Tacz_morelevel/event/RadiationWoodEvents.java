package com.kkdfg.Tacz_morelevel.event;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.block.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 原版去皮表按方块实例匹配，因此为辐射原木显式补充转换关系。 */
@Mod.EventBusSubscriber(modid = Tacz_MoreLevel.MOD_ID)
public final class RadiationWoodEvents {
    private RadiationWoodEvents() {}

    @SubscribeEvent
    public static void strip(BlockEvent.BlockToolModificationEvent event) {
        if (event.getToolAction() != ToolActions.AXE_STRIP) return;
        Block source = event.getState().getBlock();
        Block target;
        if (source == ModBlocks.RADIATION_LOG.get()) target = ModBlocks.RADIATION_STRIPPED_LOG.get();
        else if (source == ModBlocks.RADIATION_WOOD.get()) target = ModBlocks.RADIATION_STRIPPED_WOOD.get();
        else return;
        // 仅提供目标状态，斧头原有流程负责音效、耐久及实际替换，也兼容模拟查询。
        event.setFinalState(target.defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, event.getState().getValue(RotatedPillarBlock.AXIS)));
    }
}
