package net.awakaxis.coldmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.awakaxis.coldmod.*;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin implements PlayerExt {

    @Shadow
    protected FoodData foodData;

    @Unique private static final EntityDataAccessor<Boolean> coldmod$DATA_SLIGHTLY_SHIVERING = SynchedEntityData.defineId(Player.class, EntityDataSerializers.BOOLEAN);
    @Unique private static final EntityDataAccessor<Integer> coldmod$DATA_NORMALLY_SHIVERING = SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);

    @Inject(method = "<init>", at = @At("TAIL"))
    private void coldmod$init(CallbackInfo ci) {
        ((FoodDataExt) foodData).coldmod$setPlayer(((Player)(Object)this));
    }

    @Inject(method = "eat", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/critereon/ConsumeItemTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/ItemStack;)V"))
    private void coldmod$onConsumeItemTrigger(Level level, ItemStack food, FoodProperties foodProperties, CallbackInfoReturnable<ItemStack> cir) {
        Player self = ((Player) (Object) this);
        if (food.is(ColdModRegistry.Tags.WARM_FOODS)) {
            self.addEffect(new MobEffectInstance(ColdModRegistry.MobEffects.WARM_MEAL, ColdModConfig.CONFIG.WARM_MEAL_TICKS.get(), 0, false, true));
        }
        if (food.is(ColdModRegistry.Tags.TOASTY_FOODS)) {
            ServerPlayerExt.of((ServerPlayer) self).coldmod$getTemperature().setToastyTicks(ColdModConfig.CONFIG.TOASTY_FOOD_TICKS.get());
        }
    }

    @ModifyReturnValue(method = {"getDestroySpeed", "getDigSpeed"}, at = @At("RETURN"))
    private float coldmod$modifyDestroySpeed(float original) {
        MobEffectInstance effectInstance = ((Player) (Object) this).getEffect(ColdModRegistry.MobEffects.TEMPERATURE);
        return effectInstance != null && TemperatureMobEffect.TemperatureLevel.FREEZING.isOrColder(effectInstance.getAmplifier()) ? original * 0.3f : original;
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void coldmod$defineSynchedData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(coldmod$DATA_SLIGHTLY_SHIVERING, false);
        builder.define(coldmod$DATA_NORMALLY_SHIVERING, 0);
    }

    @Override
    public boolean coldmod$isSlightlyShivering() {
        return ((Player) (Object) this).getEntityData().get(coldmod$DATA_SLIGHTLY_SHIVERING);
    }

    @Override
    public void coldmod$setSlightlyShivering(boolean flag) {
        ((Player) (Object) this).getEntityData().set(coldmod$DATA_SLIGHTLY_SHIVERING, flag);
    }

    @Override
    public int coldmod$getFreezingColdTicks() {
        return ((Player) (Object) this).getEntityData().get(coldmod$DATA_NORMALLY_SHIVERING);
    }

    @Override
    public int coldmod$getMaxFreezingColdTicks() {
        return 90;
    }

    @Override
    public void coldmod$setFreezingColdTicks(int ticks) {
        ((Player) (Object) this).getEntityData().set(coldmod$DATA_NORMALLY_SHIVERING, ticks);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void coldmod$tick(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (self.level().isClientSide) return;
        MobEffectInstance mobEffectInstance = self.getEffect(ColdModRegistry.MobEffects.TEMPERATURE);

        int freezingColdTicks = coldmod$getFreezingColdTicks();
        int amplifier = mobEffectInstance != null ? mobEffectInstance.getAmplifier() : -1;

        coldmod$setSlightlyShivering(TemperatureMobEffect.TemperatureLevel.FRIGID.is(amplifier));

        if (TemperatureMobEffect.TemperatureLevel.FREEZING.isOrColder(amplifier)) {
            if (freezingColdTicks < coldmod$getMaxFreezingColdTicks()) {
                coldmod$setFreezingColdTicks(freezingColdTicks + 1);
            }
        } else if (freezingColdTicks > 0) {
            coldmod$setFreezingColdTicks(freezingColdTicks - 1);
        }
    }
}
