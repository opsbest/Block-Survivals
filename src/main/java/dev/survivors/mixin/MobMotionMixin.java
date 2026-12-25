package dev.survivors.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.survivors.client.MobMotion;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class MobMotionMixin {
    @Inject(method="extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at=@At("TAIL"))
    private void survivors$capture(LivingEntity mob, LivingEntityRenderState s, float delta, CallbackInfo ci) {
        MobMotion.capture(mob,s,delta);
    }

    @Inject(method="setupRotations", at=@At("TAIL"))
    private void survivors$motion(LivingEntityRenderState s, PoseStack pose, float yaw, float scale, CallbackInfo ci) {
        if (s instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState avatar
                && dev.survivors.client.SurvivorsClient.rollPhase()<1
                && net.minecraft.client.Minecraft.getInstance().player!=null
                && avatar.id==net.minecraft.client.Minecraft.getInstance().player.getId()) {
            float t=dev.survivors.client.SurvivorsClient.rollPhase();
            pose.translate(0,.94-.1*Math.sin(Math.PI*t),0);
            pose.mulPose(Axis.XP.rotationDegrees(-360*t*t*(3-2*t)));
            pose.translate(0,-.94,0);
        }
        MobMotion m=MobMotion.get(s);
        if (m==null || s.deathTime>0) return;
        float sway=(float)Math.sin(m.gait())*m.weight();
        float bounce=(float)Math.abs(Math.cos(m.gait()))*m.weight();
        float heavy=m.heavy()?1.6f:1;
        float breath=(float)Math.sin(s.ageInTicks*.14f+m.gait())*.012f;
        pose.translate(0,bounce*(m.crawl()?.065:.045)+breath,-.21*m.attack()+.08*m.recoil());
        pose.mulPose(Axis.ZP.rotationDegrees(sway*(m.crawl()?8:4)+m.recoil()*7));
        pose.mulPose(Axis.XP.rotationDegrees(13*m.recoil()-m.attack()*10-heavy*m.weight()*3));
        pose.mulPose(Axis.YP.rotationDegrees(sway*(m.crawl()?7:4)*heavy));
    }
}
