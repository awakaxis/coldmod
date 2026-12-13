package net.awakaxis.coldmod.mixin.client;

import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.LocalPlayerExt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin implements LocalPlayerExt {

    @Unique
    int coldmod$ticksFreezingCold = 0;

    @Override
    public int coldmod$getTicksFreezingCold() {
        return coldmod$ticksFreezingCold;
    }

    @Override
    public int coldmod$getMaxTicksFreezingCold() {
        return 90;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void coldmod$tick(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        MobEffectInstance mobEffectInstance = self.getEffect(ColdModRegistry.MobEffects.COLD);
        if (mobEffectInstance != null && mobEffectInstance.getAmplifier() >= 2 && this.coldmod$ticksFreezingCold < coldmod$getMaxTicksFreezingCold()) {
            this.coldmod$ticksFreezingCold++;
        } else if (this.coldmod$ticksFreezingCold > 0) {
            this.coldmod$ticksFreezingCold--;
        }
    }
}
