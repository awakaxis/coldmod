package net.awakaxis.coldmod;

import net.awakaxis.coldmod.temperature.PlayerTemperature;
import net.minecraft.world.entity.player.Player;

public interface ServerPlayerExt {
    static ServerPlayerExt of(Player player) {
        return (ServerPlayerExt) player;
    }

    PlayerTemperature coldmod$getTemperature();
}
