package net.awakaxis.coldmod.effect;

import com.mojang.serialization.Codec;
import net.awakaxis.coldmod.ColdModCommon;
import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.Constants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class TemperatureMobEffect extends MobEffect {
    public TemperatureMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    public static final ResourceLocation SPEED_MODIFIER = ColdModCommon.id("effect.cold.speed");
    public static final ResourceLocation ATTACK_SPEED_MODIFIER = ColdModCommon.id("effect.cold.attack_speed");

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

    public static MobEffectInstance createInstance(TemperatureLevel temperatureLevel) {
        return new MobEffectInstance(ColdModRegistry.MobEffects.TEMPERATURE, -1, temperatureLevel.ordinal(), false, false, true);
    }

    public static TemperatureLevel getTemperatureLevel(MobEffectInstance effectInstance) {
        return getTemperatureLevel(effectInstance.getAmplifier());
    }

    public static TemperatureLevel getTemperatureLevel(int amplifier) {
        return TemperatureLevel.values()[Math.min(amplifier, TemperatureLevel.values().length)];
    }

    @Override
    public void addAttributeModifiers(@NotNull AttributeMap attributeMap, int amplifier) {
        AttributeInstance movementSpeed = attributeMap.getInstance(Attributes.MOVEMENT_SPEED);
        AttributeInstance attackSpeed = attributeMap.getInstance(Attributes.ATTACK_SPEED);
        assert  movementSpeed != null;
        assert  attackSpeed != null;
        if (TemperatureLevel.TOASTY.isOrWarmer(amplifier)) movementSpeed.addOrReplacePermanentModifier(new AttributeModifier(SPEED_MODIFIER, 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        if (TemperatureLevel.FRIGID.isOrColder(amplifier)) movementSpeed.addOrReplacePermanentModifier(new AttributeModifier(SPEED_MODIFIER, -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        if (TemperatureLevel.FREEZING.isOrColder(amplifier)) {
            movementSpeed.addOrReplacePermanentModifier(new AttributeModifier(SPEED_MODIFIER, -0.25, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            attackSpeed.addOrReplacePermanentModifier(new AttributeModifier(ATTACK_SPEED_MODIFIER, -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributeMap) {
        Objects.requireNonNull(attributeMap.getInstance(Attributes.MOVEMENT_SPEED)).removeModifier(SPEED_MODIFIER);
        Objects.requireNonNull(attributeMap.getInstance(Attributes.ATTACK_SPEED)).removeModifier(ATTACK_SPEED_MODIFIER);
    }

    /**
     * Ordinals map to effect amplifier.
     * Always colder as ordinal increases!
     */
    public enum TemperatureLevel implements StringRepresentable {
        TOASTY("toasty", 2_500),
        WARM("warm", 4_000),
        NEUTRAL("neutral", 5_900),
        CHILLY("chilly", 5_700),
        FRIGID("frigid", 4_700),
        FREEZING("freezing", 2_500);

        public static final Codec<TemperatureLevel> CODEC = StringRepresentable.fromEnum(TemperatureMobEffect.TemperatureLevel::values);

        private final String displayName;
        private final int temperatureRange;
        private int minTemperature = -1;

        TemperatureLevel(String name, int temperatureRange) {
            this.displayName = name;
            this.temperatureRange = temperatureRange;
        }

        public boolean is(int amplifier) {
            return this.ordinal() == amplifier;
        }

        public boolean isOrColder(int amplifier) {
            return this.ordinal() <= amplifier;
        }

        public boolean isOrWarmer(int amplifier) {
            return this.ordinal() >= amplifier;
        }

        public int getTemperatureRange() {
            return this.temperatureRange;
        }

        public int getMinTemperature() {
            if (this.minTemperature != -1) return this.minTemperature;

            for (int i = TemperatureLevel.values().length - 1; i >= 0; i--) {
                if (i == this.ordinal()) {
                    return this.minTemperature += 2;
                }
                this.minTemperature += TemperatureLevel.values()[i].temperatureRange;
            }
            throw new IllegalArgumentException("TemperatureLevel ordinal is out of range");
        }

        public int getMaxTemperature() {
            return this.getMinTemperature() + temperatureRange - 1;
        }

        public String getName() {
            return this.displayName;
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
