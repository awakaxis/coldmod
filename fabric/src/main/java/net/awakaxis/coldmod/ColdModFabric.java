package net.awakaxis.coldmod;

import net.fabricmc.api.ModInitializer;

public class ColdModFabric implements ModInitializer {
    
    @Override
    public void onInitialize() {
        ColdModCommon.init();
    }
}
