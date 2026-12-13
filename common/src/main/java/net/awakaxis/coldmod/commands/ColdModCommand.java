package net.awakaxis.coldmod.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.awakaxis.coldmod.Constants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class ColdModCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(Constants.MOD_ID).requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(Commands.literal("debug")
                )
        );
    }
}
