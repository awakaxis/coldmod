package net.awakaxis.coldmod.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.awakaxis.coldmod.ColdModCommon;
import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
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
        if (effect.getEffect().value().equals(ColdModRegistry.MobEffects.TEMPERATURE.value())) cir.setReturnValue(TemperatureMobEffect.getTemperatureLevel(effect).getDisplayName());
    }

    @ModifyExpressionValue(method = "getEffectName", at = @At(value = "CONSTANT", args = "intValue=9"))
    private int coldmod$modifyAmplifierCutoff(int original) {
        return (original == 9) ? 11 : original;
    }

    @WrapOperation(method = "renderLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectUtil;formatDuration(Lnet/minecraft/world/effect/MobEffectInstance;FF)Lnet/minecraft/network/chat/Component;"))
    private Component coldmod$modifyDurationText(MobEffectInstance effect, float durationFactor, float ticksPerSecond, Operation<Component> original) {
        if (effect.getEffect().value().equals(ColdModRegistry.MobEffects.TEMPERATURE.value())) return TemperatureMobEffect.getTemperatureLevel(effect).getSubtext();
        return original.call(effect, durationFactor, ticksPerSecond);
    }

    @ModifyExpressionValue(method = "renderIcons", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/MobEffectTextureManager;get(Lnet/minecraft/core/Holder;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"))
    private TextureAtlasSprite coldmod$modifyIcon(TextureAtlasSprite original, @Local(name = "mobEffectInstance", ordinal = 0) MobEffectInstance mobEffectInstance, @Local MobEffectTextureManager mobEffectTextureManager) {
        if (mobEffectInstance.is(ColdModRegistry.MobEffects.TEMPERATURE)) {
            return ((TextureAtlasHolderAccessor)mobEffectTextureManager).coldmod$getSprite(ColdModCommon.id("temperature-" + TemperatureMobEffect.getTemperatureLevel(mobEffectInstance).getName()));
        }
        return original;
    }
}
