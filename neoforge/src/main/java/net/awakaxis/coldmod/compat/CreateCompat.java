package net.awakaxis.coldmod.compat;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import net.awakaxis.coldmod.ColdModConfig;
import net.awakaxis.coldmod.temperature.HeatProviders;

public class CreateCompat {
    public static void registerHeatProviders() {
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(8, blockState -> switch (BlazeBurnerBlock.getHeatLevelOf(blockState)) {
            case NONE, SMOULDERING -> 0;
            case KINDLED, FADING -> ColdModConfig.getOrDefault(ColdModConfig.CONFIG.VERY_WARM_HEAT);
            case SEETHING -> ColdModConfig.getOrDefault(ColdModConfig.CONFIG.VERY_HOT_HEAT);
        }), AllBlocks.BLAZE_BURNER);
    }
}
