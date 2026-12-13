package net.awakaxis.coldmod;

import net.minecraft.resources.ResourceLocation;

public class ColdModCommon {

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }

    public static void init() {
        ColdModRegistry.register();
        Constants.LOGGER.info("Hello cozy winter enjoyers");
    }
}