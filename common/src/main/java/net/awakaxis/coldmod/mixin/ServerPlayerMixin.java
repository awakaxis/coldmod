package net.awakaxis.coldmod.mixin;

import com.mojang.authlib.GameProfile;
import net.awakaxis.coldmod.ServerPlayerExt;
import net.awakaxis.coldmod.temperature.PlayerTemperature;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin implements ServerPlayerExt {

    @Unique
    private PlayerTemperature coldmod$playerTemperature;

    @Override
    public PlayerTemperature coldmod$getTemperature() {
        return coldmod$playerTemperature;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void coldmod$init(MinecraftServer server, ServerLevel level, GameProfile gameProfile, ClientInformation clientInformation, CallbackInfo ci) {
        coldmod$playerTemperature = new PlayerTemperature((ServerPlayer) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void coldmod$tick(CallbackInfo ci) {
        coldmod$playerTemperature.tick();
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void coldmod$addAdditional(CompoundTag compound, CallbackInfo ci) {
        coldmod$playerTemperature.save(compound);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void coldmod$readAdditional(CompoundTag compound, CallbackInfo ci) {
        if (compound.contains(PlayerTemperature.PLAYER_TEMPERATURE_TAG)) {
            coldmod$playerTemperature.load(compound);
        }
    }


}
