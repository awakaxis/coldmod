package net.awakaxis.coldmod;

import net.awakaxis.coldmod.commands.ColdModCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class ColdModFabric implements ModInitializer {
    
    @Override
    public void onInitialize() {
        ColdModCommon.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ColdModCommand.register(dispatcher));
    }
}
