package net.awakaxis.coldmod;

import net.awakaxis.coldmod.temperature.PlayerTemperature;
import net.minecraft.server.level.ServerPlayer;

public interface ServerPlayerExt {
    static ServerPlayerExt of(ServerPlayer player) {
        return (ServerPlayerExt) player;
    }

    PlayerTemperature coldmod$getTemperature();
}
