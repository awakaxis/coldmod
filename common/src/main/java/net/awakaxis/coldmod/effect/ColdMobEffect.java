package net.awakaxis.coldmod.effect;

import net.awakaxis.coldmod.Constants;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

public class ColdMobEffect extends MobEffect {
    public ColdMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    public static Component getDisplayName(MobEffectInstance effectInstance) {
        return switch (effectInstance.getAmplifier()) {
            case 0 -> Component.translatable(String.format("effect.%s.cold.%s", Constants.MOD_ID, "chilly"));
            case 1 -> Component.translatable(String.format("effect.%s.cold.%s", Constants.MOD_ID, "frigid"));
            case 2 -> Component.translatable(String.format("effect.%s.cold.%s", Constants.MOD_ID, "frozen"));
            default -> Component.translatable(String.format("effect.%s.cold.%s", Constants.MOD_ID, "howdidwegethere"));
        };
    }

}
