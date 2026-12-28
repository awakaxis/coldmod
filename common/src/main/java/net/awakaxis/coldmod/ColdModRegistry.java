package net.awakaxis.coldmod;

import net.awakaxis.coldmod.commands.ColdModCommand;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.awakaxis.coldmod.effect.FrostbiteMobEffect;
import net.awakaxis.coldmod.mixin.PoiTypesAccessor;
import net.awakaxis.coldmod.platform.Services;
import net.awakaxis.coldmod.temperature.HeatProviders;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;

import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ColdModRegistry {
    public static class MobEffects {

        public static final Holder<MobEffect> TEMPERATURE = Services.PLATFORM.registerForHolder(
                BuiltInRegistries.MOB_EFFECT,
                ColdModCommon.id("temperature"),
                () -> new TemperatureMobEffect(MobEffectCategory.NEUTRAL, 0x5661ed)
        );

        public static final ResourceLocation FROSTBITE_ATTRIBUTE_ID = ColdModCommon.id("effect.frostbite");
        public static final Holder<MobEffect> FROSTBITE = Services.PLATFORM.registerForHolder(
                BuiltInRegistries.MOB_EFFECT,
                ColdModCommon.id("frostbite"),
                () -> new FrostbiteMobEffect(MobEffectCategory.HARMFUL, 0x005998)
                        .addAttributeModifier(Attributes.MAX_HEALTH, FROSTBITE_ATTRIBUTE_ID, -1f, AttributeModifier.Operation.ADD_VALUE)
        );

        public static final Holder<MobEffect> WARM_MEAL = Services.PLATFORM.registerForHolder(
                BuiltInRegistries.MOB_EFFECT,
                ColdModCommon.id("warm_meal"),
                () -> new FrostbiteMobEffect(MobEffectCategory.BENEFICIAL, 0xb5803c)
        );

        private static void register() {
            Constants.LOGGER.info("Registered MobEffects.");
        }
    }

    public static class SoundEvents {
        private static final ResourceLocation FROSTBITE_LOCATION = ColdModCommon.id("event.mob_effect.frostbite");
        public static final Supplier<SoundEvent> FROSTBITE_APPLY = Services.PLATFORM.register(
                BuiltInRegistries.SOUND_EVENT,
                FROSTBITE_LOCATION,
                () -> SoundEvent.createVariableRangeEvent(FROSTBITE_LOCATION)
        );

        private static void register() {
            Constants.LOGGER.info("Registered SoundEvents.");
        }
    }

    public static class Enchantments {

        public static final ResourceKey<Enchantment> WARMING = key("warming");

        private static ResourceKey<Enchantment> key(String name) {
            return ResourceKey.create(Registries.ENCHANTMENT, ColdModCommon.id(name));
        }
    }

    public static class PoiTypes {

        public static final ResourceKey<PoiType> HEAT_PROVIDERS = key("heat_providers");

        private static ResourceKey<PoiType> key(String name) {
            return ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, ColdModCommon.id(name));
        }

        public static void register() {
            // any heat providing states that already have PoiTypes should simply be added to #coldmod:heat_sources instead
            Services.PLATFORM.registerPoiType(HEAT_PROVIDERS, () -> new PoiType(HeatProviders.getBakedTemperatureStates().stream().filter(blockState -> !PoiTypesAccessor.getTypeByState().containsKey(blockState)).collect(Collectors.toSet()), 0, 16));

            Constants.LOGGER.info("Registered PoiTypes.");
        }
    }

    public static class Tags {

        public static final TagKey<PoiType> HEAT_SOURCES = TagKey.create(Registries.POINT_OF_INTEREST_TYPE, ColdModCommon.id("heat_sources"));

        public static final TagKey<Biome> WARM_WATER_BIOMES = TagKey.create(Registries.BIOME, ColdModCommon.id("warm_water_biomes"));

        public static final TagKey<Item> WARM_ARMORS = TagKey.create(Registries.ITEM, ColdModCommon.id("warm_armors"));
        public static final TagKey<Item> WARM_FOODS = TagKey.create(Registries.ITEM, ColdModCommon.id("warm_foods"));
        public static final TagKey<Item> TOASTY_FOODS = TagKey.create(Registries.ITEM, ColdModCommon.id("toasty_foods"));
    }

    public static void register() {
        MobEffects.register();
        SoundEvents.register();

        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(3, blockState -> blockState.getValue(AbstractFurnaceBlock.LIT) ? ColdModConfig.getOrDefault(ColdModConfig.CONFIG.WARM_HEAT) : 0),
                Blocks.FURNACE,
                Blocks.BLAST_FURNACE
        );

        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(6, blockState -> blockState.getValue(AbstractFurnaceBlock.LIT) ? ColdModConfig.getOrDefault(ColdModConfig.CONFIG.WARM_HEAT) : 0), Blocks.SMOKER);

        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(4, blockState -> blockState.getValue(CampfireBlock.LIT) ? ColdModConfig.getOrDefault(ColdModConfig.CONFIG.VERY_WARM_HEAT) : 0), Blocks.CAMPFIRE);
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(3.5, blockState -> blockState.getValue(CampfireBlock.LIT) ? ColdModConfig.getOrDefault(ColdModConfig.CONFIG.COLD_HEAT) : 0), Blocks.SOUL_CAMPFIRE);
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(4, blockState -> ColdModConfig.getOrDefault(ColdModConfig.CONFIG.VERY_WARM_HEAT)), Blocks.FIRE);
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(3.5, blockState -> ColdModConfig.getOrDefault(ColdModConfig.CONFIG.VERY_COLD_HEAT)), Blocks.SOUL_FIRE);

        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(1, blockState -> ColdModConfig.getOrDefault(ColdModConfig.CONFIG.HOT_HEAT)), Blocks.LAVA_CAULDRON);
        // we have to register providers for empty cauldrons and layered cauldrons otherwise PlayerTemperature will throw
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(0, blockState -> 0), Blocks.CAULDRON, Blocks.WATER_CAULDRON, Blocks.POWDER_SNOW_CAULDRON);

        PoiTypes.register();

        Services.PLATFORM.registerArgumentType(ColdModCommon.id("temperature_level"), ColdModCommand.TemperatureLevelArgument.class, SingletonArgumentInfo.contextFree(ColdModCommand.TemperatureLevelArgument::temperatureLevel));

        Constants.LOGGER.info("Finished registering.");
    }
}
