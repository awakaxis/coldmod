package net.awakaxis.coldmod.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.effect.ColdMobEffect;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EffectRenderingInventoryScreen.class)
public abstract class EffectRenderingInventoryScreenMixin {

    @Inject(method = "getEffectName", at = @At("HEAD"), cancellable = true)
    private void coldmod$getEffectName(MobEffectInstance effect, CallbackInfoReturnable<Component> cir) {
        if (effect.getEffect() == ColdModRegistry.MobEffects.COLD) cir.setReturnValue(ColdMobEffect.getDisplayName(effect));
    }

    @ModifyExpressionValue(method = "getEffectName", at = @At(value = "CONSTANT", args = "intValue=9"))
    private int coldmod$modifyAmplifierCutoff(int original) {
        return (original == 9) ? 255 : original;
    }
}
