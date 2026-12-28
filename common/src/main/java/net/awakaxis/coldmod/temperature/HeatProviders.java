package net.awakaxis.coldmod.temperature;

import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

public class HeatProviders {
    private static final Map<Block, HeatProvider> PROVIDERS = new HashMap<>();
    private static final List<Pending> PENDING_DEFERRED = new ArrayList<>();
    private static ImmutableSet<BlockState> bakedStates = null;

    private HeatProviders() {}

    @SafeVarargs
    public static void registerForBlock(HeatProvider provider, Supplier< ? extends Block>... blocks) {
        for (Supplier<? extends Block> block : blocks) {
            PENDING_DEFERRED.add(new Pending(block, provider));
        }
    }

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


        for (Pending pending : PENDING_DEFERRED) {
            PROVIDERS.put(pending.supplier().get(), pending.heatProvider());
        }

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

    private record Pending(Supplier<? extends Block> supplier, HeatProvider heatProvider) {}
}