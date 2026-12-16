package net.awakaxis.coldmod.commands;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.awakaxis.coldmod.ColdModRegistry;
import net.awakaxis.coldmod.Constants;
import net.awakaxis.coldmod.effect.TemperatureMobEffect;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.StringRepresentableArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collection;

public class ColdModCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {

        final LiteralArgumentBuilder<CommandSourceStack> temperatureRoot = Commands.literal("temperature")
                .then(Commands.literal("set")
                        .then(Commands.argument("targets", EntityArgument.entities())
                                .then(Commands.argument("level", TemperatureLevelArgument.temperatureLevel())
                                        .executes(context -> applyTemperature(context.getSource(), TemperatureLevelArgument.getTemperatureLevel(context, "level"), EntityArgument.getEntities(context, "targets")))
                                )
                        )
                )
                .then(Commands.literal("clear")
                        .executes(context -> clearTemperature(context.getSource(), ImmutableList.of(context.getSource().getEntityOrException())))
                        .then(Commands.argument("targets", EntityArgument.entities())
                                .executes(context -> clearTemperature(context.getSource(), EntityArgument.getEntities(context, "targets")))
                        )
                );

        dispatcher.register(Commands.literal(Constants.MOD_ID).requires(commandSourceStack -> commandSourceStack.hasPermission(2)).then(temperatureRoot));
        dispatcher.register(temperatureRoot.requires(commandSourceStack -> commandSourceStack.hasPermission(2)));
    }

    private static int applyTemperature(CommandSourceStack sourceStack, TemperatureMobEffect.TemperatureLevel level, Collection<? extends Entity> targets) {
        for (Entity entity : targets) {
            if (entity instanceof LivingEntity livingEntity) {
                livingEntity.forceAddEffect(new MobEffectInstance(ColdModRegistry.MobEffects.TEMPERATURE, -1, level.ordinal(), false, false, true), null);
            }
        }

        sourceStack.sendSuccess(() -> Component.literal(String.format("yayy temp set to %s (or not, i didnt actually check :3)", level.name())), true);
        return 0;
    }

    private static int clearTemperature(CommandSourceStack sourceStack, Collection<? extends Entity> targets) {
        for (Entity entity : targets) {
            if (entity instanceof LivingEntity livingEntity) {
                livingEntity.removeEffect(ColdModRegistry.MobEffects.TEMPERATURE);
                livingEntity.removeEffect(ColdModRegistry.MobEffects.FROSTBITE);
            }
        }

        sourceStack.sendSuccess(() -> Component.literal("yayy temperature cleared!! (or not, i didnt actually check :3)"), true);
        return 0;
    }

    public static class TemperatureLevelArgument extends StringRepresentableArgument<TemperatureMobEffect.TemperatureLevel> {

        private TemperatureLevelArgument() {
            super(TemperatureMobEffect.TemperatureLevel.CODEC, TemperatureMobEffect.TemperatureLevel::values);
        }

        public static TemperatureLevelArgument temperatureLevel() {
            return new TemperatureLevelArgument();
        }

        public static TemperatureMobEffect.TemperatureLevel getTemperatureLevel(CommandContext<CommandSourceStack> context, String argument) {
            return context.getArgument(argument, TemperatureMobEffect.TemperatureLevel.class);
        }
    }
}
