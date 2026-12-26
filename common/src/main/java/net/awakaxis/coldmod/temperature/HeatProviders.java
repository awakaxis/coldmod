package net.awakaxis.coldmod.temperature;

import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class HeatProviders {
    private static final Map<Block, HeatProvider> PROVIDERS = new HashMap<>();
    private static ImmutableSet<BlockState> bakedStates = null;

    private HeatProviders() {}

    public static void registerForBlock(HeatProvider provider, Block... blocks) {
        for (Block block : blocks) {
            PROVIDERS.put(block, provider);
        }
    }

    /**
     * Evaluates the {@link HeatFunction} with each state of each registered block, collects and returns any non-zero values.
     * @return a set of every state that produces some temperature value
     */
    public static Set<BlockState> getBakedTemperatureStates() {
        if (bakedStates != null) return bakedStates;

        final Set<BlockState> states = new HashSet<>();
        for (Map.Entry<Block, HeatProvider> entry : PROVIDERS.entrySet()) {
            entry.getKey().getStateDefinition().getPossibleStates().stream().filter(state -> entry.getValue().heatFunction().apply(state) != 0).forEach(states::add);
        }

        return bakedStates = ImmutableSet.copyOf(states);
    }

    public static @Nullable HeatProvider providerForState(BlockState blockState) {
        return PROVIDERS.get(blockState.getBlock());
    }


    public record HeatProvider(double maxDistance, HeatFunction heatFunction) {
        public int getHeatForState(BlockState state) {
            return heatFunction.apply(state);
        }
    }

    @FunctionalInterface
    public interface HeatFunction {
        int apply(BlockState blockState);
    }
}
