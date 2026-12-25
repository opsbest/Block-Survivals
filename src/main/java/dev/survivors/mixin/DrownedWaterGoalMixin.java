package dev.survivors.mixin;

import dev.survivors.Game;
import net.minecraft.world.entity.PathfinderMob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="net.minecraft.world.entity.monster.zombie.Drowned$DrownedGoToWaterGoal")
abstract class DrownedWaterGoalMixin {
    @Shadow @Final private PathfinderMob mob;

    @Inject(method="canUse", at=@At("HEAD"), cancellable=true)
    private void survivors$stayInFight(CallbackInfoReturnable<Boolean> cir) {
        if (mob.getTags().contains(Game.WAVE_TAG)) cir.setReturnValue(false);
    }
}
