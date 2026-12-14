package net.awakaxis.coldmod;

import net.minecraft.world.entity.player.Player;

public interface PlayerExt {
    static PlayerExt of(Player player) {
        return (PlayerExt) player;
    }

    boolean coldmod$isSlightlyShivering();
    void coldmod$setSlightlyShivering(boolean flag);

    int coldmod$getFreezingColdTicks();
    int coldmod$getMaxFreezingColdTicks();
    void coldmod$setFreezingColdTicks(int ticks);
}
