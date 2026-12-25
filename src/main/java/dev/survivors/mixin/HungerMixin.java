package dev.survivors.mixin;

import dev.survivors.Survivors;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class HungerMixin {
    @Shadow private float exhaustionLevel;
    @Shadow private int foodLevel;

    // The run provides its own healing. Vanilla regeneration must not stack with it.
    @Inject(method="tick",at=@At("HEAD"),cancellable=true)
    private void survivors$pauseHunger(ServerPlayer player,CallbackInfo ci) {
        if (!Survivors.playing(player)) return;
        foodLevel=20;
        exhaustionLevel=0;
        ci.cancel();
    }
}
