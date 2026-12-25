package dev.survivors.mixin;

import dev.survivors.Game;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LootMixin {
    @Shadow protected abstract void dropExperience(ServerLevel world, Entity killer);

    @Inject(method="dropAllDeathLoot",at=@At("HEAD"),cancellable=true)
    private void survivors$xpOnly(ServerLevel world, DamageSource source, CallbackInfo ci) {
        if (!((LivingEntity)(Object)this).getTags().contains(Game.WAVE_TAG)) return;
        dropExperience(world,source.getEntity());
        ci.cancel();
    }
}
