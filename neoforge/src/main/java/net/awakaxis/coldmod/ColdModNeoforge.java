package net.awakaxis.coldmod;


import net.awakaxis.coldmod.commands.ColdModCommand;
import net.awakaxis.coldmod.platform.NeoForgePlatformHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

@Mod(Constants.MOD_ID)
public class ColdModNeoforge {

    public ColdModNeoforge(IEventBus eventBus) {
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