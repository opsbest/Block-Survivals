package dev.survivors.mixin;

import dev.survivors.client.MobMotion;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class MobStrideMixin {
    @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at=@At("TAIL"))
    private void survivors$step(HumanoidRenderState s,CallbackInfo ci) {
        var a=MobMotion.get(s);
        if (a==null || s.deathTime>0) return;
        HumanoidModel<?> m=(HumanoidModel<?>)(Object)this;
        float step=(float)Math.cos(a.gait())*a.weight();
        float foot=(float)Math.sin(a.gait())*a.weight();
        m.body.yRot+=step*.31f;
        m.body.xRot+=a.weight()*.18f-a.recoil()*.35f;
        m.head.xRot+=a.recoil()*.42f;
        m.head.zRot+=.08f*(float)Math.sin(a.gait()+s.ageInTicks*.12f);
        m.rightLeg.xRot=step*1.1f;
        m.leftLeg.xRot=-step*.96f;
        m.leftLeg.y-=Math.max(0,-foot)*2;
        m.rightLeg.y-=Math.max(0,foot)*2;
        if (!a.aiming()) {
            m.rightArm.y-=foot*.75f;
            m.leftArm.y+=foot*.75f;
            m.rightArm.z+=step*1.4f;
            m.leftArm.z-=step*1.4f;
        }
    }
}
