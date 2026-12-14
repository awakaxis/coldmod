package net.awakaxis.coldmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.awakaxis.coldmod.Constants;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Iterator;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @WrapWithCondition(method = "removeAllEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;onEffectRemoved(Lnet/minecraft/world/effect/MobEffectInstance;)V"))
    private boolean coldmod$shouldOnEffectRemoved(LivingEntity livingEntity, MobEffectInstance effectInstance, @Share("shouldRemove") LocalBooleanRef shouldRemove) {
        boolean flag = Constants.shouldPreventRemoval(effectInstance, livingEntity);
        shouldRemove.set(!flag);
        return !flag;
    }

    @WrapWithCondition(method = "removeAllEffects", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;remove()V"))
    private boolean coldmod$shouldRemove(Iterator instance, @Share("shouldRemove") LocalBooleanRef shouldRemove, @Share("actuallyRemoved") LocalBooleanRef actuallyRemoved) {
        if (!shouldRemove.get()) return false;

        actuallyRemoved.set(true);
        return true;
    }

    @ModifyReturnValue(method = "removeAllEffects", at = @At(value = "RETURN", ordinal = 1))
    private boolean coldmod$checkActuallyRemoved(boolean original, @Share("actuallyRemoved") LocalBooleanRef actuallyRemoved) {
        return original && actuallyRemoved.get();
    }
}
