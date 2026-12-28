package net.awakaxis.coldmod;


import net.awakaxis.coldmod.commands.ColdModCommand;
import net.awakaxis.coldmod.compat.CreateCompat;
import net.awakaxis.coldmod.compat.FarmersDelightCompat;
import net.awakaxis.coldmod.platform.NeoForgePlatformHelper;
import net.awakaxis.coldmod.platform.Services;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

@Mod(Constants.MOD_ID)
public class ColdModNeoforge {

    public ColdModNeoforge(IEventBus eventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, ColdModConfig.CONFIG_SPEC);

        if (Services.PLATFORM.isModLoaded("create")) {CreateCompat.registerHeatProviders();}
        if (Services.PLATFORM.isModLoaded("farmersdelight")) {FarmersDelightCompat.registerHeatProviders();}

        ColdModCommon.init();
        NeoForgePlatformHelper.getRegisters().forEach(deferredRegister -> deferredRegister.register(eventBus));
        NeoForgePlatformHelper.COMMAND_ARGUMENT_TYPE_REGISTRY.register(eventBus);

        NeoForge.EVENT_BUS.addListener(MobEffectEvent.Added.class, added -> {
            MobEffectInstance effectInstance = added.getEffectInstance();
            if (Constants.shouldPreventRemoval(effectInstance, added.getEntity())) {
                effectInstance.getCures().clear();
            }
        });

        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, registerCommandsEvent -> ColdModCommand.register(registerCommandsEvent.getDispatcher()));
    }
}