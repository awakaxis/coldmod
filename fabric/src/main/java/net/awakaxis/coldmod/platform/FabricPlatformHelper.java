package net.awakaxis.coldmod.platform;

import com.mojang.brigadier.arguments.ArgumentType;
import net.awakaxis.coldmod.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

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

    @Override
    public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void registerArgumentType(ResourceLocation resourceLocation, Class<A> clazz, ArgumentTypeInfo<A, T> argumentTypeInfo) {
        ArgumentTypeRegistry.registerArgumentType(resourceLocation, clazz, argumentTypeInfo);
    }

    @Override
    public void registerPoiType(ResourceKey<PoiType> key, Supplier<PoiType> poiTypeSupplier) {
        PoiType poiType = poiTypeSupplier.get();
        Registry.register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, key, poiType);
        PoiTypes.registerBlockStates(BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(key), poiType.matchingStates());
    }
}
