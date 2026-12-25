package dev.survivors.mixin;

import dev.survivors.client.SurvivorsClient;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
abstract class DropMixin {
    @Inject(method="drop",at=@At("HEAD"),cancellable=true)
    private void survivors$mace(boolean stack, CallbackInfoReturnable<Boolean> cir) {
        if (SurvivorsClient.active) {
            SurvivorsClient.leap();
            cir.setReturnValue(false);
        }
    }
}
