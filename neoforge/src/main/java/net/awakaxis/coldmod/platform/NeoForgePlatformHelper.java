package net.awakaxis.coldmod.platform;

import net.awakaxis.coldmod.platform.services.IPlatformHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.HashMap;
import java.util.function.Supplier;

public class NeoForgePlatformHelper implements IPlatformHelper {

    private static final HashMap<Registry<?>, DeferredRegister<?>> registers = new HashMap<>();

    public static Collection<DeferredRegister<?>> getRegisters() {
        return registers.values();
    }

    @Override
    public String getPlatformName() {

        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.isProduction();
    }

    @Override
    public <T> Supplier<T> register(Registry<T> registry, ResourceLocation resourceLocation, Supplier<T> supplier) {
        DeferredRegister<T> deferredRegister = (DeferredRegister<T>) registers.computeIfAbsent(registry, registry1 -> DeferredRegister.create(registry1, resourceLocation.getNamespace()));
        return deferredRegister.register(resourceLocation.getPath(), supplier);
    }

    @Override
    public <T> Holder<T> registerForHolder(Registry<T> registry, ResourceLocation resourceLocation, Supplier<T> supplier) {
        DeferredRegister<T> deferredRegister = (DeferredRegister<T>) registers.computeIfAbsent(registry, registry1 -> DeferredRegister.create(registry1, resourceLocation.getNamespace()));
        return deferredRegister.register(resourceLocation.getPath(), supplier);
    }
}