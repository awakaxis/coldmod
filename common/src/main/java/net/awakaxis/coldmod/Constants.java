package net.awakaxis.coldmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constants {

	public static final String MOD_ID = "coldmod";
	public static final String MOD_NAME = "ColdMod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

	public static boolean shouldPreventRemoval(MobEffectInstance effectInstance, LivingEntity livingEntity) {
		boolean effectUnremovable = effectInstance.getEffect().value().equals(ColdModRegistry.MobEffects.TEMPERATURE.value()) || effectInstance.getEffect().value().equals(ColdModRegistry.MobEffects.FROSTBITE.value());
		return livingEntity instanceof ServerPlayer serverPlayer ? effectUnremovable && !serverPlayer.hasInfiniteMaterials() : effectUnremovable;
	}
}