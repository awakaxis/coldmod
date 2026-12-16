package net.awakaxis.coldmod.effect;

import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.Constants;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class TemperatureMobEffect extends MobEffect {
    public TemperatureMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (livingEntity.level().isClientSide) return true;
        int frostbiteAmp = -1;
        MobEffectInstance mobEffectInstance = livingEntity.getEffect(ColdModRegistry.MobEffects.FROSTBITE);

        if (mobEffectInstance != null) frostbiteAmp = mobEffectInstance.getAmplifier();

        if (frostbiteAmp < FrostbiteMobEffect.MAX_AMPLIFIER) {
            livingEntity.addEffect(new MobEffectInstance(ColdModRegistry.MobEffects.FROSTBITE, -1, frostbiteAmp + 1, false, false, true));
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return TemperatureLevel.FREEZING.isOrColder(amplifier) && duration % 70 == 0;
    }

    public static TemperatureLevel getTemperatureLevel(MobEffectInstance effectInstance) {
        return getTemperatureLevel(effectInstance.getAmplifier());
    }

    public static TemperatureLevel getTemperatureLevel(int amplifier) {
        return TemperatureLevel.values()[Math.min(amplifier, TemperatureLevel.values().length)];
    }

    /**
     * Ordinals map to effect amplifier.
     * Always colder as ordinal increases!
     */
    public enum TemperatureLevel implements StringRepresentable {
        TOASTY("toasty"),
        WARM("warm"),
        CHILLY("chilly"),
        FRIGID("frigid"),
        FREEZING("freezing");

        public static final Codec<TemperatureLevel> CODEC = StringRepresentable.fromEnum(TemperatureMobEffect.TemperatureLevel::values);

        private final String displayName;

        TemperatureLevel(String name) {
            this.displayName = name;
        }

        public boolean is(int amplifier) {
            return this.ordinal() == amplifier;
        }

        public boolean isOrColder(int amplifier) {
            return this.ordinal() >= amplifier;
        }

        public Component getDisplayName() {
            return Component.translatable(String.format("effect.%s.cold.%s", Constants.MOD_ID, this.displayName));
        }

        public Component getSubtext() {
            return Component.translatable(String.format("effect.%s.cold.%s.subtext", Constants.MOD_ID, this.displayName));
        }

        @Override
        public String getSerializedName() {
            return this.displayName;
        }
    }

}
