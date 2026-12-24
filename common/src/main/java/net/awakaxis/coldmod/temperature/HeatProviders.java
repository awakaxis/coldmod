package net.awakaxis.coldmod.temperature;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

public class HeatProviders {
    private static final Map<Block, Provider> PROVIDERS = new HashMap<>();

    public static void registerForBlock(Provider provider, Block... blocks) {
        for (Block block : blocks) {
            PROVIDERS.put(block, provider);
        }
    }

    public static int getHeatForState(BlockState state) {
        if (!PROVIDERS.containsKey(state.getBlock())) return 0;
        return PROVIDERS.get(state.getBlock()).apply(state);
    }

    @FunctionalInterface
    public interface Provider {
        int apply(BlockState blockState);
    }
}
