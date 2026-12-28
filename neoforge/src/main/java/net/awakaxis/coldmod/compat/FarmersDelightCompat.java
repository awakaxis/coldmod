package net.awakaxis.coldmod.compat;

import net.awakaxis.coldmod.ColdModConfig;
import net.awakaxis.coldmod.temperature.HeatProviders;
import vectorwing.farmersdelight.common.block.AbstractStoveBlock;
import vectorwing.farmersdelight.common.registry.ModBlocks;

public class FarmersDelightCompat {
    public static void registerHeatProviders() {
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(3, blockState -> blockState.getValue(AbstractStoveBlock.LIT) ? ColdModConfig.getOrDefault(ColdModConfig.CONFIG.WARM_HEAT) : 0), ModBlocks.STOVE);
    }
}
