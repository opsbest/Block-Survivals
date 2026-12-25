package dev.survivors.mixin;

import dev.survivors.Game;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Drowned;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Drowned.class)
abstract class DrownedMixin {
    @Inject(method="okTarget", at=@At("HEAD"), cancellable=true)
    private void survivors$allowDaylightAttack(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (target != null && ((Drowned)(Object)this).getTags().contains(Game.WAVE_TAG))
            cir.setReturnValue(true);
    }
}
