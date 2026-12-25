package dev.survivors.mixin;

import dev.survivors.client.MobMotion;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.monster.zombie.AbstractZombieModel;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractZombieModel.class)
public abstract class ZombieMixin {
    @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/ZombieRenderState;)V", at=@At("TAIL"))
    private void survivors$lunge(ZombieRenderState s,CallbackInfo ci) {
        var a=MobMotion.get(s);
        if (a==null || s.deathTime>0) return;
        HumanoidModel<?> m=(HumanoidModel<?>)(Object)this;
        float swing=(float)Math.cos(a.gait())*a.weight();
        m.rightArm.xRot+=.32f-.55f*swing-.55f*a.attack();
        m.leftArm.xRot+=.57f+.43f*swing-.82f*a.attack();
        m.leftArm.zRot-=.22f+.53f*a.recoil();
        m.rightArm.zRot+=.15f+.38f*a.recoil();
        m.head.y+=.65f*(float)Math.sin(2*a.gait())*a.weight();
    }
}
