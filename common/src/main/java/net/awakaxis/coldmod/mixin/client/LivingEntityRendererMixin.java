package net.awakaxis.coldmod.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.awakaxis.coldmod.PlayerExt;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity> {

    @Shadow
    protected abstract boolean isShaking(T entity);

    @ModifyReturnValue(method = "isShaking", at = @At("RETURN"))
    private boolean coldmod$isShaking(boolean original, @Local(argsOnly = true) T entity) {
        return original || (entity instanceof PlayerExt playerExt && playerExt.coldmod$getFreezingColdTicks() > 0);
    }

    @ModifyVariable(method = "setupRotations", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float coldmod$applySmallShake(float yBodyRot, @Local(argsOnly = true) T entity) {
        if (!isShaking(entity) && entity instanceof PlayerExt playerExt && playerExt.coldmod$isSlightlyShivering()) {
            return yBodyRot + (float)(Math.cos((double)entity.tickCount * (double)3.25F) * Math.PI * (double)0.1F);
        }
        return yBodyRot;
    }
}
