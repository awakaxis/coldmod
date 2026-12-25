package net.awakaxis.coldmod;

import net.awakaxis.coldmod.commands.ColdModCommand;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.awakaxis.coldmod.effect.FrostbiteMobEffect;
import net.awakaxis.coldmod.platform.Services;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.function.Supplier;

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

    public static void register() {
        MobEffects.register();
        SoundEvents.register();

        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(3, blockState -> blockState.getValue(AbstractFurnaceBlock.LIT) ? 4 : 0),
                Blocks.FURNACE,
                Blocks.BLAST_FURNACE,
                Blocks.SMOKER
        );

        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(8, blockState -> blockState.getValue(CampfireBlock.LIT) ? 6 : 0), Blocks.CAMPFIRE);
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(3.5, blockState -> blockState.getValue(CampfireBlock.LIT) ? -6 : 0), Blocks.SOUL_CAMPFIRE);
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(8, blockState -> 6), Blocks.FIRE);
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(4.5, blockState -> -6), Blocks.SOUL_FIRE);
        HeatProviders.registerForBlock(new HeatProviders.HeatProvider(2.5, blockState -> 8), Blocks.LAVA_CAULDRON);

        Services.PLATFORM.registerArgumentType(ColdModCommon.id("temperature_level"), ColdModCommand.TemperatureLevelArgument.class, SingletonArgumentInfo.contextFree(ColdModCommand.TemperatureLevelArgument::temperatureLevel));

        Constants.LOGGER.info("Finished registering.");
    }
}
