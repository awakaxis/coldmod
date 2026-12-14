package net.awakaxis.coldmod.effect;

import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.Constants;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class ColdMobEffect extends MobEffect {
    public ColdMobEffect(MobEffectCategory category, int color) {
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
        return amplifier >= 2 && duration % 70 == 0;
    }

    public static Component getDisplayName(MobEffectInstance effectInstance) {
        return switch (effectInstance.getAmplifier()) {
            case 0 -> Component.translatable(String.format("effect.%s.cold.%s", Constants.MOD_ID, "chilly"));
            case 1 -> Component.translatable(String.format("effect.%s.cold.%s", Constants.MOD_ID, "frigid"));
            case 2 -> Component.translatable(String.format("effect.%s.cold.%s", Constants.MOD_ID, "frozen"));
            default -> Component.translatable(String.format("effect.%s.cold.%s", Constants.MOD_ID, "howdidwegethere"));
        };
    }

    public static Component getDisplaySubtext(MobEffectInstance effectInstance) {
        return switch (effectInstance.getAmplifier()) {
            case 0 -> Component.translatable(String.format("effect.%s.cold.%s.subtext", Constants.MOD_ID, "chilly"));
            case 1 -> Component.translatable(String.format("effect.%s.cold.%s.subtext", Constants.MOD_ID, "frigid"));
            case 2 -> Component.translatable(String.format("effect.%s.cold.%s.subtext", Constants.MOD_ID, "frozen"));
            default -> Component.translatable(String.format("effect.%s.cold.%s.subtext", Constants.MOD_ID, "howdidwegethere"));
        };
    }

}
