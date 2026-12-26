package net.awakaxis.coldmod.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.awakaxis.coldmod.ColdModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "getTooltipLines", at = @At(value = "INVOKE", target = "Ljava/util/Objects;requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;"))
    private void coldmod$appendTooltips(Item.TooltipContext tooltipContext, Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable<List<Component>> cir, @Local List<Component> list) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.is(ColdModRegistry.Tags.WARM_FOODS) && self.is(ColdModRegistry.Tags.TOASTY_FOODS)) {
            list.add(Component.literal("It's a warm and toasty meal..").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        } else if (self.is(ColdModRegistry.Tags.WARM_FOODS)) {
            list.add(Component.literal("It's a warm meal..").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        } else if (self.is(ColdModRegistry.Tags.TOASTY_FOODS)) {
            list.add(Component.literal("It's a toasty meal..").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }
}
