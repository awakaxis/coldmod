package net.awakaxis.coldmod;

import net.awakaxis.coldmod.effect.ColdModMobEffect;
import net.awakaxis.coldmod.platform.Services;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ColdModRegistry {
    public static class MobEffects {

        public static final Holder<MobEffect> FRIGID = Services.PLATFORM.registerForHolder(
                BuiltInRegistries.MOB_EFFECT,
                ColdModCommon.id("frigid"),
                () -> new ColdModMobEffect(MobEffectCategory.HARMFUL, 0x5661ed)
        );

        public static final ResourceLocation FROSTBITE_ATTRIBUTE_ID = ColdModCommon.id("effect.frostbite");
        public static final Holder<MobEffect> FROSTBITE = Services.PLATFORM.registerForHolder(
                BuiltInRegistries.MOB_EFFECT,
                ColdModCommon.id("frostbite"),
                () -> new ColdModMobEffect(MobEffectCategory.HARMFUL, 0x005998)
                        .addAttributeModifier(Attributes.MAX_HEALTH, FROSTBITE_ATTRIBUTE_ID, -1f, AttributeModifier.Operation.ADD_VALUE)
        );

        private static void register() {
            Constants.LOGGER.info("Registered mob effects.");
        }
    }

    public static void register() {
        MobEffects.register();
        Constants.LOGGER.info("Finished registering.");
    }
}
