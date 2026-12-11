package com.kkdfg.Tacz_morelevel.worldgen;

import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.kkdfg.Tacz_morelevel.block.ModBlocks;
import java.util.Set;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 独立战争门 POI；不会把原版下界门误认为出口。Forge 自动建立方块状态到 POI 的映射。 */
public final class ModPoiTypes {
    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(ForgeRegistries.POI_TYPES, Tacz_MoreLevel.MOD_ID);
    public static final RegistryObject<PoiType> WAR_PORTAL = POI_TYPES.register("war_portal",
            () -> new PoiType(Set.copyOf(ModBlocks.WAR_PORTAL.get().getStateDefinition().getPossibleStates()), 0, 1));

    private ModPoiTypes() {}

    public static void register(IEventBus bus) {
        POI_TYPES.register(bus);
    }
}
