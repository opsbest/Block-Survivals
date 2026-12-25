package dev.survivors.mixin;

import dev.survivors.client.SurvivorsClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Left click (or holding it) swings the combo instead of punching blocks. */
@Mixin(Minecraft.class)
public abstract class AttackMixin {
    // Karma draws its own outlines. Iris 1.10.4 lacks the glowing entity passes.
    @Inject(method="shouldEntityAppearGlowing",at=@At("HEAD"),cancellable=true)
    private void survivors$outline(net.minecraft.world.entity.Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (SurvivorsClient.shaderActive() && entity instanceof net.minecraft.world.entity.Mob)
            cir.setReturnValue(false);
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void survivors$click(CallbackInfoReturnable<Boolean> cir) {
        if (!SurvivorsClient.active) return;
        SurvivorsClient.attack();
        cir.setReturnValue(false);
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void survivors$hold(boolean down, CallbackInfo ci) {
        if (!SurvivorsClient.active) return;
        if (down) SurvivorsClient.attack();
        ci.cancel();
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void survivors$bow(CallbackInfo ci) {
        if (SurvivorsClient.active) { SurvivorsClient.pressBow(); ci.cancel(); }
    }
}
