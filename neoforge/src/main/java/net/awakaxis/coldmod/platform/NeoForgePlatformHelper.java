package net.awakaxis.coldmod.platform;

import com.mojang.brigadier.arguments.ArgumentType;
import net.awakaxis.coldmod.Constants;
import net.awakaxis.coldmod.platform.services.IPlatformHelper;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.HashMap;
import java.util.Set;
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

    public static final DeferredRegister<ArgumentTypeInfo<?, ?>> COMMAND_ARGUMENT_TYPE_REGISTRY = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, Constants.MOD_ID);
    @Override
    public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void registerArgumentType(ResourceLocation resourceLocation, Class<A> clazz, ArgumentTypeInfo<A, T> argumentTypeInfo) {
        COMMAND_ARGUMENT_TYPE_REGISTRY.register(resourceLocation.getPath(), () -> ArgumentTypeInfos.registerByClass(clazz, argumentTypeInfo));
    }

    @Override
    public void registerPoiType(ResourceKey<PoiType> key, PoiType poiType) {
        DeferredRegister<PoiType> deferredRegister = (DeferredRegister<PoiType>) registers.computeIfAbsent(BuiltInRegistries.POINT_OF_INTEREST_TYPE, registry1 -> DeferredRegister.create(registry1, key.location().getNamespace()));
        deferredRegister.register(key.location().getPath(), () -> poiType);
        PoiTypes.registerBlockStates(BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(key), poiType.matchingStates());
    }
}