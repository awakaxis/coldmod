package net.awakaxis.coldmod;


import net.awakaxis.coldmod.platform.NeoForgePlatformHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class ColdModNeoforge {

    public ColdModNeoforge(IEventBus eventBus) {
        ColdModCommon.init();
        NeoForgePlatformHelper.getRegisters().forEach(deferredRegister -> deferredRegister.register(eventBus));
    }
}