package net.awakaxis.coldmod;

import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.awakaxis.coldmod.platform.Services;
import net.minecraft.resources.ResourceLocation;

public class ColdModCommon {

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }

    public static void init() {
        ColdModRegistry.register();
        Constants.LOGGER.info("Hello cozy winter enjoyers");

        if (Services.PLATFORM.isDevelopmentEnvironment()) {
            for (TemperatureMobEffect.TemperatureLevel level : TemperatureMobEffect.TemperatureLevel.values()) {
                Constants.LOGGER.info(level.name());
                Constants.LOGGER.info(String.valueOf(level.getTemperatureRange()));
                Constants.LOGGER.info(String.valueOf(level.getMinTemperature()));
                Constants.LOGGER.info(String.valueOf(level.getMaxTemperature()));
            }
        }
    }
}