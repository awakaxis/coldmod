package net.awakaxis.coldmod;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.awakaxis.coldmod.commands.ColdModCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.neoforged.fml.config.ModConfig;

public class ColdModFabric implements ModInitializer {
    
    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.SERVER, ColdModConfig.CONFIG_SPEC);

        ColdModCommon.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ColdModCommand.register(dispatcher));
    }
}
