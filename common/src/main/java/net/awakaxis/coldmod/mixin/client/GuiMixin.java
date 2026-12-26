package net.awakaxis.coldmod.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import net.awakaxis.coldmod.ColdModCommon;
import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.PlayerExt;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @ModifyExpressionValue(method = "renderCameraOverlays", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getTicksFrozen()I"))
    private int coldmod$modifyTicksFrozen(int original) {
        assert minecraft.player != null;
        return Math.max(original, PlayerExt.of(minecraft.player).coldmod$getFreezingColdTicks());
    }

    @ModifyExpressionValue(method = "renderCameraOverlays", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getPercentFrozen()F"))
    private float coldmod$modifyPercentFrozen(float original) {
        PlayerExt playerExt = PlayerExt.of(minecraft.player);
        assert playerExt != null;
        return Math.max(original, (float) playerExt.coldmod$getFreezingColdTicks() / playerExt.coldmod$getMaxFreezingColdTicks());
    }

    @ModifyExpressionValue(method = {"renderPlayerHealth", "renderHealthLevel"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
    private double coldmod$modifyMaxHealth(double original, @Local Player player) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null) {
            for (AttributeModifier modifier : attribute.getModifiers()) {
                if (modifier.is(ColdModRegistry.MobEffects.FROSTBITE_ATTRIBUTE_ID)) return original + -modifier.amount();
            }
        }
        return original;
    }

    @Inject(method = "renderHearts", at = @At(value = "JUMP", opcode = 167, ordinal = 5, shift = At.Shift.BEFORE))
    private void coldmod$renderHearts(GuiGraphics guiGraphics, Player player, int x, int y, int height, int offsetHeartIndex, float maxHealth, int currentHealth, int displayHealth, int absorptionAmount, boolean renderHighlight, CallbackInfo ci, @Local(ordinal = 13) int k1, @Local(ordinal = 14) int l1, @Local(ordinal = 15) int i2) {
        double value = 0;
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null) {
            for (AttributeModifier modifier : attribute.getModifiers()) {
                if (modifier.is(ColdModRegistry.MobEffects.FROSTBITE_ATTRIBUTE_ID)) value = -modifier.amount();
            }
        }
        if (value == 0) return;

        final float minFrostbite = (float) (maxHealth - value - 1);
        if (i2 < maxHealth && i2 >= minFrostbite) {
            RenderSystem.enableBlend();
            if (i2 == minFrostbite) { // current heart lies on the same container as a regular half-heart
                guiGraphics.blitSprite(ColdModCommon.id("hud/heart/frostbite_half_inverted"), k1, l1, 9, 9);
            } else {
                if (i2 + 1 == maxHealth) { // last frostbite heart is a half heart
                    guiGraphics.blitSprite(ColdModCommon.id("hud/heart/frostbite_half"), k1, l1, 9, 9);
                } else {
                    guiGraphics.blitSprite(ColdModCommon.id("hud/heart/frostbite_full"), k1, l1, 9, 9);
                }
            }
            RenderSystem.disableBlend();
        }
    }

    @ModifyExpressionValue(method = "renderEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/MobEffectTextureManager;get(Lnet/minecraft/core/Holder;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"))
    private TextureAtlasSprite coldmod$modifyIcon(TextureAtlasSprite original, @Local(name = "mobEffectInstance", ordinal = 0) MobEffectInstance mobEffectInstance, @Local MobEffectTextureManager mobEffectTextureManager) {
        if (mobEffectInstance.is(ColdModRegistry.MobEffects.TEMPERATURE)) {
            return ((TextureAtlasHolderAccessor)mobEffectTextureManager).coldmod$getSprite(ColdModCommon.id("temperature-" + TemperatureMobEffect.getTemperatureLevel(mobEffectInstance).getName()));
        }
        return original;
    }
}