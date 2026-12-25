package net.awakaxis.coldmod.mixin;

import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.FoodDataExt;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(FoodData.class)
public abstract class FoodDataMixin implements FoodDataExt {
    @Unique private Player coldmod$player = null;

    @ModifyVariable(method = "addExhaustion", at = @At("HEAD"), argsOnly = true)
    private float coldmod$modifyExhaustion(float original) {
        MobEffectInstance effectInstance = coldmod$player.getEffect(ColdModRegistry.MobEffects.TEMPERATURE);
        if (effectInstance != null) {
            if (TemperatureMobEffect.TemperatureLevel.WARM.isOrWarmer(effectInstance.getAmplifier())) {
                return original * 0.5f;
            } else if (TemperatureMobEffect.TemperatureLevel.CHILLY.isOrColder(effectInstance.getAmplifier())) {
                return original * 2f;
            }
        }
        return original;
    }

    @Override
    public void coldmod$setPlayer(Player player) {
        coldmod$player = player;
    }
}