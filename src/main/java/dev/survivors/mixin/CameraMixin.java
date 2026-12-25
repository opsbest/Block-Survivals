package dev.survivors.mixin;

import dev.survivors.client.SurvivorsClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"), index = 0)
    private float survivors$distance(float vanilla) {
        return SurvivorsClient.active ? SurvivorsClient.distance() : vanilla;
    }

    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"), index = 1)
    private float survivors$pitch(float vanilla) {
        return SurvivorsClient.active ? SurvivorsClient.pitch(vanilla) : vanilla;
    }

    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"), index = 0)
    private float survivors$yaw(float vanilla) {
        return SurvivorsClient.active ? SurvivorsClient.yaw(vanilla) : vanilla;
    }
}
