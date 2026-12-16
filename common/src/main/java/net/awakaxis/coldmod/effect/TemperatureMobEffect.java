package net.awakaxis.coldmod.effect;

import com.mojang.serialization.Codec;
import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.Constants;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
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
        if (TemperatureLevel.FREEZING.isOrColder(amplifier)) {
            incrementFrostbite(livingEntity, 1);
        } else if (TemperatureLevel.TOASTY.isOrWarmer(amplifier)) {
            decrementFrostbite(livingEntity, 1);
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return TemperatureLevel.FREEZING.isOrColder(amplifier) ? duration % 70 == 0 : duration % 35 == 0;
    }

    private void decrementFrostbite(LivingEntity livingEntity, int i) {
        incrementFrostbite(livingEntity, -i);
    }

    private void incrementFrostbite(LivingEntity livingEntity, int i) {
        int frostbiteAmp = -1;
        MobEffectInstance mobEffectInstance = livingEntity.getEffect(ColdModRegistry.MobEffects.FROSTBITE);

        if (mobEffectInstance != null) frostbiteAmp = mobEffectInstance.getAmplifier();

        frostbiteAmp += i;

        if (frostbiteAmp >= -1 && frostbiteAmp <= FrostbiteMobEffect.MAX_AMPLIFIER) {
            if (frostbiteAmp == -1) {
                livingEntity.removeEffect(ColdModRegistry.MobEffects.FROSTBITE);
            } else {
                livingEntity.forceAddEffect(new MobEffectInstance(ColdModRegistry.MobEffects.FROSTBITE, -1, frostbiteAmp, false, false, true), null);
            }

            if (i > 0)
                livingEntity.level().playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), ColdModRegistry.SoundEvents.FROSTBITE_APPLY.get(), livingEntity.getSoundSource(), 1.0F, 1.0F);
            else // TODO
                livingEntity.level().playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), ColdModRegistry.SoundEvents.FROSTBITE_APPLY.get(), livingEntity.getSoundSource(), 1.0F, 1.0F);
        }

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

        public boolean isOrWarmer(int amplifier) {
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
