package net.awakaxis.coldmod.temperature;

import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class PlayerTemperature {

    private final ServerPlayer serverPlayer;

    private boolean active = true;
    private int temperature;
    private int heatLowThreshold = 0;
    private int superColdTicks = 0;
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

    /**
     * Set <cold>superColdTicks</cold> based on the player's current environment.
     */
    private void updateSuperColdTicks() {
        ServerLevel serverLevel = this.serverPlayer.serverLevel();
        BlockPos playerPos = serverPlayer.blockPosition();
        BlockState blockState = serverLevel.getBlockState(playerPos);
        boolean flag = serverLevel.getBiome(playerPos).value().coldEnoughToSnow(playerPos) && (serverLevel.isRaining() || serverLevel.isThundering()); // todo: maybe tweak to just when thundering
        if (flag && isWater(blockState)) {
            this.superColdTicks = 40;
        } else if (superColdTicks == 0 && blockState.is(Blocks.POWDER_SNOW)) {
            this.superColdTicks = 10;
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

        for (ItemStack itemStack : this.serverPlayer.getArmorSlots()) modifier += getTemperatureModifierForStack(itemStack);

        this.heatLowThreshold = (int) Math.ceil(modifier * (superColdTicks > 0 ? 0.33 : serverLevel.isThundering() ? 0.5 : serverLevel.isRaining() ? 0.75 : 1));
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
        int val =
                superColdTicks > 0 ? 80 :
                serverLevel.isThundering() ? 10 :
                serverLevel.isRaining() || isWater(serverLevel.getBlockState(playerPos)) ? 5 :
                2;
        // TODO: if the player is in an enclosed room with a glass roof they'll lose temperature quicker than they should
        if (temperature > heatLowThreshold && serverLevel.getBiome(playerPos).value().coldEnoughToSnow(playerPos) && serverLevel.getBrightness(LightLayer.SKY, playerPos) >= 10) {
            temperature = Math.max(heatLowThreshold, temperature - val);
        }
    }

    private void updatePlayerTemperatureEffects() {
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

    private int getTemperatureModifierForStack(ItemStack itemStack) {
        if (!(itemStack.getItem() instanceof ArmorItem armorItem)) return 0;
        else {
            boolean flag = armorItem.getMaterial() == ArmorMaterials.LEATHER;
            ServerLevel serverLevel = this.serverPlayer.serverLevel();

            float mul = EnchantmentHelper.getItemEnchantmentLevel(serverLevel.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(ColdModRegistry.Enchantments.WARMING), itemStack);
            return (int) (switch (armorItem.getType()) {
                case HELMET, BOOTS -> flag ? 400 : 325;
                case CHESTPLATE -> flag ? 1200 : 1000;
                case LEGGINGS -> flag ? 1334 : 851;
                default -> 0;
            } * (1 + mul * 0.65));
        }
    }

    private static boolean isWater(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER) || state.is(Blocks.WATER_CAULDRON);
    }
}
