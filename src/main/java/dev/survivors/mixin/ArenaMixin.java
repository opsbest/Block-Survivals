package dev.survivors.mixin;

import dev.survivors.Arena;
import dev.survivors.Game;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
abstract class ArenaMixin {
    @Inject(method="addEntity",at=@At("HEAD"),cancellable=true)
    private void survivors$onlyWaves(Entity entity,CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof Mob && Arena.restricted((ServerLevel)(Object)this)
                && !entity.getTags().contains(Game.WAVE_TAG)) cir.setReturnValue(false);
    }
}
