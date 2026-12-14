package net.awakaxis.coldmod.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class FrostbiteMobEffect extends MobEffect {

    public static final int MAX_AMPLIFIER = 11;

    public FrostbiteMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void onEffectAdded(LivingEntity livingEntity, int amplifier) {}

    @Override
    public void onEffectStarted(LivingEntity livingEntity, int amplifier) {
        super.onEffectAdded(livingEntity, amplifier); // play the sound every time the effect starts, not just when it's added for the first time
    }
}
