package net.awakaxis.coldmod.temperature;

import net.awakaxis.coldmod.Constants;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;

public class PlayerTemperature {

    private final ServerPlayer serverPlayer;

    private int temperature;
    private int heatBonus = 0;
    private TemperatureMobEffect.TemperatureLevel previousLevel = null;

    public PlayerTemperature(ServerPlayer serverPlayer) {
        this.serverPlayer = serverPlayer;
        this.temperature = TemperatureMobEffect.TemperatureLevel.NEUTRAL.getMinTemperature() + TemperatureMobEffect.TemperatureLevel.NEUTRAL.getTemperatureRange() / 2 - 1;
    }

    public void tick() {
        updateHeatBonus();

        applyLowerThreshold();
        applyEntropy();
        applyEnvironmentHeatLoss();

        Constants.LOGGER.info("temperature @ end of tick: {}", temperature);

        updatePlayerTemperatureEffects();
    }

    public int getHeatBonus() {
        return this.heatBonus;
    }

    public int getTemperature() {
        return this.temperature;
    }

    private void updateHeatBonus() {
        ServerLevel serverLevel = this.serverPlayer.serverLevel();
        int modifier = 0;

        for (ItemStack itemStack : this.serverPlayer.getArmorSlots()) modifier += getTemperatureModifierForStack(itemStack);

        this.heatBonus = (int) Math.ceil(modifier * (serverLevel.isThundering() ? 0.5 : serverLevel.isRaining() ? 0.75 : 1)); //TODO: 0.25 if player has been in water recently
    }

    /**
     * Raises temperature if it is below <code>heatBonus</code>.
     */
    private void applyLowerThreshold() {
        if (temperature < heatBonus) {
            temperature += 10;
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
     * Lowers temperature down to <code>heatBonus</code>.
     */
    private void applyEnvironmentHeatLoss() {
        ServerLevel serverLevel = this.serverPlayer.serverLevel();
        BlockPos playerPos = this.serverPlayer.blockPosition();
        int val = serverLevel.isThundering() ? 10 : serverLevel.isRaining() ? 5 : 3;
        // TODO: if the player is in an enclosed room with a glass roof they'll lose temperature quicker than they should
        if (temperature - val >= heatBonus && serverLevel.getBiome(playerPos).value().coldEnoughToSnow(playerPos) && serverLevel.getBrightness(LightLayer.SKY, playerPos) >= 10) {
            temperature -= val;
        }
    }

    private void updatePlayerTemperatureEffects() {
        for (TemperatureMobEffect.TemperatureLevel level : TemperatureMobEffect.TemperatureLevel.values()) {
            if (this.temperature >= level.getMinTemperature()) {
                Constants.LOGGER.info("resolved temperature: {}", level.name());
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
            return switch (armorItem.getType()) {
                case HELMET, BOOTS -> flag ? 40 : 30;
                case CHESTPLATE -> flag ? 120 : 90;
                case LEGGINGS -> flag ? 100 : 75;
                default -> 0;
            };
        }
    }
}
