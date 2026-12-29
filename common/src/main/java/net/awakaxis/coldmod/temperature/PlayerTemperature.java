package net.awakaxis.coldmod.temperature;

import net.awakaxis.coldmod.ColdModConfig;
import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.Constants;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.awakaxis.coldmod.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public class PlayerTemperature {

    public static final String PLAYER_TEMPERATURE_TAG = "playerTemperature";
    private static final String TEMPERATURE_TAG = "temperature";
    private static final String TOASTY_TICKS_TAG = "toastyTicks";
    private static final String SUPER_COLD_TICKS_TAG = "superColdTicks";
    private static final String ACTIVE_TAG = "active";

    private final ServerPlayer serverPlayer;

    private boolean active = true;
    private int temperature;
    private int heatLowThreshold = 0;
    private int superColdTicks = 0;
    private int toastyTicks = 0;
    private TemperatureMobEffect.TemperatureLevel previousLevel = null;

    public PlayerTemperature(ServerPlayer serverPlayer) {
        this.serverPlayer = serverPlayer;
        this.temperature = TemperatureMobEffect.TemperatureLevel.NEUTRAL.getMinTemperature() + TemperatureMobEffect.TemperatureLevel.NEUTRAL.getTemperatureRange() - 1;
    }

    public void tick() {
        if (!active) return;
        updateSuperColdTicks();
        updateHeatLowThreshold();

        applyLowerThreshold();
        applyEntropy();
        applyEnvironmentHeatLoss();

        applyHeatSources();
        applyWarmWater();

        updatePlayerTemperatureEffects();
    }

    public void setActive(boolean flag) {
        this.active = flag;
    }

    public int getHeatLowThreshold() {
        return this.heatLowThreshold;
    }

    public void setTemperature(int temperature) {
        this.temperature = temperature;
        updatePlayerTemperatureEffects();
    }

    public int getTemperature() {
        return this.temperature;
    }

    public void setToastyTicks(int toastyTicks) {
        this.toastyTicks = toastyTicks;
    }

    public void save(CompoundTag root) {
        CompoundTag playerTemperature = new CompoundTag();
        playerTemperature.putInt(TEMPERATURE_TAG, this.temperature);
        playerTemperature.putInt(TOASTY_TICKS_TAG, this.toastyTicks);
        playerTemperature.putInt(SUPER_COLD_TICKS_TAG, this.superColdTicks);
        playerTemperature.putBoolean(ACTIVE_TAG, this.active);
        root.put(PLAYER_TEMPERATURE_TAG, playerTemperature);
    }

    public void load(CompoundTag root) {
        CompoundTag playerTemperature = root.getCompound(PLAYER_TEMPERATURE_TAG);
        this.temperature = playerTemperature.getInt(TEMPERATURE_TAG);
        this.toastyTicks = playerTemperature.getInt(TOASTY_TICKS_TAG);
        this.superColdTicks = playerTemperature.getInt(SUPER_COLD_TICKS_TAG);
        this.active = playerTemperature.getBoolean(ACTIVE_TAG);
    }

    /**
     * Set <cold>superColdTicks</cold> based on the player's current environment.
     */
    private void updateSuperColdTicks() {
        ServerLevel serverLevel = this.serverPlayer.serverLevel();
        BlockPos playerPos = serverPlayer.blockPosition();
        BlockState blockState = serverLevel.getBlockState(playerPos);
        Holder<Biome> biomeHolder = serverLevel.getBiome(playerPos);
        boolean flag = !biomeHolder.is(ColdModRegistry.Tags.WARM_WATER_BIOMES) && biomeHolder.value().coldEnoughToSnow(playerPos) && (serverLevel.isRaining() || serverLevel.isThundering()); // todo: maybe tweak to just when thundering
        if (flag && isWater(blockState) && isOutdoors(serverLevel, playerPos)) {
            this.superColdTicks = ColdModConfig.CONFIG.WATER_COLD_TICKS.get();
        } else if (superColdTicks == 0 && blockState.is(Blocks.POWDER_SNOW)) {
            this.superColdTicks = ColdModConfig.CONFIG.POWDER_SNOW_COLD_TICKS.get();
        } else if (this.superColdTicks > 0) {
            this.superColdTicks--;
        }
    }

    /**
     * Update the low threshold for temperature based on the player's equipment and status effects.
     */
    private void updateHeatLowThreshold() {
        ServerLevel serverLevel = this.serverPlayer.serverLevel();
        int modifier = 0;

        int i = 0;
        for (ItemStack itemStack : this.serverPlayer.getArmorSlots()) {
            modifier += getTemperatureModifierForStack(itemStack, i);
            i++;
        }

        if (serverPlayer.hasEffect(ColdModRegistry.MobEffects.WARM_MEAL)) modifier *= 2;

        this.heatLowThreshold = (int) Math.ceil(modifier * (
                superColdTicks > 0 ? ColdModConfig.CONFIG.SUPER_COLD_MULTIPLIER.get() :
                serverLevel.isThundering() ? ColdModConfig.CONFIG.THUNDERING_MULTIPLIER.get() :
                serverLevel.isRaining() ? ColdModConfig.CONFIG.RAINING_MULTIPLIER.get() : 1
        ));
    }

    /**
     * Raises temperature if it is below <code>heatLowThreshold</code>.
     */
    private void applyLowerThreshold() {
        if (temperature < heatLowThreshold) {
            temperature = Math.min(heatLowThreshold, temperature + 4);
        }
    }

    /**
     * Raises / lowers temperature towards {@link net.awakaxis.coldmod.effect.TemperatureMobEffect.TemperatureLevel#NEUTRAL}.
     */
    private void applyEntropy() {
        final TemperatureMobEffect.TemperatureLevel NEUTRAL = TemperatureMobEffect.TemperatureLevel.NEUTRAL;
        if (temperature > NEUTRAL.getMaxTemperature()) {
            temperature -= 1;
        } else if (temperature < NEUTRAL.getMinTemperature()) {
            temperature += 1;
        }
    }

    /**
     * Lowers temperature down to {@link net.awakaxis.coldmod.effect.TemperatureMobEffect.TemperatureLevel#FRIGID}, or <code>heatLowThreshold</code> unless its snowing.
     */
    private void applyEnvironmentHeatLoss() {
        ServerLevel serverLevel = this.serverPlayer.serverLevel();
        BlockPos playerPos = this.serverPlayer.blockPosition();
        Holder<Biome> biomeHolder = serverLevel.getBiome(playerPos);
        int val =
                superColdTicks > 0 ? ColdModConfig.CONFIG.SUPER_COLD_HEAT.get() :
                serverLevel.isThundering() ? ColdModConfig.CONFIG.THUNDERING_HEAT.get() :
                serverLevel.isRaining() || (isWater(serverLevel.getBlockState(playerPos)) && !biomeHolder.is(ColdModRegistry.Tags.WARM_WATER_BIOMES)) ? ColdModConfig.CONFIG.RAINING_HEAT.get() :
                ColdModConfig.CONFIG.PASSIVE_HEAT.get();
        // TODO: if the player is in an enclosed room with a glass roof they'll lose temperature quicker than they should
        if (temperature > heatLowThreshold && biomeHolder.value().coldEnoughToSnow(playerPos) && isOutdoors(serverLevel, playerPos)) {
            temperature = Math.max(heatLowThreshold, temperature - val);
        }
    }

    private void applyHeatSources() {
        ServerLevel serverLevel = this.serverPlayer.serverLevel();
        Vec3 playerPos = this.serverPlayer.position();
        BlockPos playerBlockPos = this.serverPlayer.blockPosition();
        PoiManager poiManager = serverLevel.getPoiManager();

        float heatSum = 0;
        List<PoiRecord> records = poiManager.getInRange(poiTypeHolder -> poiTypeHolder.is(ColdModRegistry.Tags.HEAT_SOURCES), playerBlockPos, 16, PoiManager.Occupancy.ANY).sorted(Comparator.comparingDouble(o -> o.getPos().distSqr(playerBlockPos))).toList();
        int i = 0;
        for (PoiRecord record : records) {
            BlockPos recordPos = record.getPos();
            BlockState recordState = serverLevel.getBlockState(recordPos);
            HeatProviders.HeatProvider provider = HeatProviders.providerForState(recordState);
            boolean flag = recordState.is(BlockTags.CAULDRONS) && recordPos.equals(new BlockPos(578,246, -1603));
            if (provider == null || (provider.getHeatForState(recordState) == 0 && !flag)) {
                if (provider == null && !recordState.is(Blocks.AIR) && Services.PLATFORM.isDevelopmentEnvironment()) {
                    Constants.LOGGER.warn("PoiType {} exists in #coldmod:heat_sources but has no HeatProvider registered!", record.getPoiType());
                }
                continue;
            }

            // the closest point on the block's surface with respect to the player's position
            Vec3 blockFacePos = new Vec3(
                    Math.clamp(playerPos.x, recordPos.getX(), recordPos.getX() + 1),
                    Math.clamp(playerPos.y, recordPos.getY(), recordPos.getY() + 1),
                    Math.clamp(playerPos.z, recordPos.getZ(), recordPos.getZ() + 1)
            );

            double clampedDistToPlayer = playerPos.distanceTo(blockFacePos);

            // the mysterious cauldron of instant freezing o-0
            if (flag && clampedDistToPlayer <= 0.5) {
                temperature = 1;
                return;
            }

            if (clampedDistToPlayer > provider.maxDistance()) continue;

            // scale the poi's heat value by distance to the player & reduce further for each subsequent heat source considered this tick.
            float heatContribution = provider.getHeatForState(recordState);
            heatContribution *= (float) ((provider.maxDistance() - clampedDistToPlayer) / provider.maxDistance());
            heatContribution /= 1f + i * ColdModConfig.CONFIG.HEAT_SOURCE_FALLOFF.get();

            heatSum += Math.max(0, heatContribution);
            if (temperature + Math.ceil(heatSum) > TemperatureMobEffect.TemperatureLevel.TOASTY.getMaxTemperature()) break;
            i++;
        }
        temperature = (int) Math.min(temperature + Math.ceil(heatSum), TemperatureMobEffect.TemperatureLevel.TOASTY.getMaxTemperature());
    }

    private void applyWarmWater() {
        ServerLevel serverLevel = this.serverPlayer.serverLevel();
        BlockPos playerPos = this.serverPlayer.blockPosition();
        Holder<Biome> biomeHolder = serverLevel.getBiome(playerPos);

        if (isWater(serverLevel.getBlockState(playerPos)) && biomeHolder.is(ColdModRegistry.Tags.WARM_WATER_BIOMES)) {
            temperature = Math.min(temperature + ColdModConfig.CONFIG.WARM_WATER_HEAT.get(), TemperatureMobEffect.TemperatureLevel.TOASTY.getMaxTemperature());
        }
    }

    private void updatePlayerTemperatureEffects() {
        if (toastyTicks > 0) {
            this.serverPlayer.forceAddEffect(TemperatureMobEffect.createInstance(TemperatureMobEffect.TemperatureLevel.TOASTY), null);
            toastyTicks--;
            return;
        }
        for (TemperatureMobEffect.TemperatureLevel level : TemperatureMobEffect.TemperatureLevel.values()) {
            if (this.temperature >= level.getMinTemperature()) {
                if (level != this.previousLevel) {
                    this.serverPlayer.forceAddEffect(TemperatureMobEffect.createInstance(level), null);
                    this.previousLevel = level;
                }
                return;
            }
        }
    }

    private int getTemperatureModifierForStack(ItemStack itemStack, int slot) {
        if (itemStack.isEmpty()) return 0;
        ServerLevel serverLevel = this.serverPlayer.serverLevel();

        float baseMul = itemStack.is(ColdModRegistry.Tags.WARM_ARMORS) ? 1.6f : 1f;
        float enchantMul = EnchantmentHelper.getItemEnchantmentLevel(serverLevel.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(ColdModRegistry.Enchantments.WARMING), itemStack);
        return (int) (switch (slot) {
            case 0, 3 -> 325; // boots, helmet
            case 2 -> 1000; // chestplate
            case 1 -> 851; // leggings
            default -> 0;
        } * baseMul * (1 + enchantMul * 0.5));
    }

    private static boolean isWater(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER) || state.is(Blocks.WATER_CAULDRON);
    }

    private static boolean isOutdoors(ServerLevel serverLevel, BlockPos playerPos) {
        return serverLevel.getBrightness(LightLayer.SKY, playerPos) >= ColdModConfig.CONFIG.OUTSIDE_LIGHT_LEVEL.get();
    }
}
