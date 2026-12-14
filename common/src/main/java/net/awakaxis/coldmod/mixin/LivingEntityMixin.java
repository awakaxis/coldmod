package net.awakaxis.coldmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.awakaxis.coldmod.ColdModRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Iterator;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Unique
    private static boolean coldmod$shouldPreventRemoval(LivingEntity livingEntity, MobEffectInstance effectInstance) {
        boolean effectUnremovable = effectInstance.getEffect().value().equals(ColdModRegistry.MobEffects.COLD.value()) || effectInstance.getEffect().value().equals(ColdModRegistry.MobEffects.FROSTBITE.value());
        return livingEntity instanceof ServerPlayer serverPlayer ? effectUnremovable && !serverPlayer.hasInfiniteMaterials() : effectUnremovable;
    }

    @WrapWithCondition(method = "removeAllEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;onEffectRemoved(Lnet/minecraft/world/effect/MobEffectInstance;)V"))
    private boolean coldmod$shouldOnEffectRemoved(LivingEntity instance, MobEffectInstance effectInstance, @Share("shouldRemove") LocalBooleanRef shouldRemove) {
        boolean flag = coldmod$shouldPreventRemoval(instance, effectInstance);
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
