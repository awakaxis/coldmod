package net.awakaxis.coldmod.platform;

import net.awakaxis.coldmod.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public <T> Supplier<T> register(Registry<T> registry, ResourceLocation resourceLocation, Supplier<T> supplier) {
        T thing = Registry.register(registry, resourceLocation, supplier.get());
        return () -> thing;
    }

    @Override
    public <T> Holder<T> registerForHolder(Registry<T> registry, ResourceLocation resourceLocation, Supplier<T> supplier) {
        return Registry.registerForHolder(registry, resourceLocation, supplier.get());
    }
}
