package dev.survivors.mixin;

import dev.survivors.client.SurvivorsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class StrideMixin {
    @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",at=@At("TAIL"))
    private void survivors$stride(AvatarRenderState s, CallbackInfo ci) {
        var p = Minecraft.getInstance().player;
        if (!SurvivorsClient.active || p==null || s.id!=p.getId() || s.isCrouching || s.isPassenger
                || s.isVisuallySwimming || s.isFallFlying || s.isUsingItem) return;
        PlayerModel m=(PlayerModel)(Object)this;
        var sword=m.getArm(s.mainArm);
        var free=m.getArm(s.mainArm.getOpposite());
        int side=s.mainArm==HumanoidArm.RIGHT?1:-1;
        float speed=Math.min(1,s.walkAnimationSpeed), time=s.ageInTicks;
        float phase=s.walkAnimationPos*.6662f;
        float stride=(float)Math.cos(phase)*speed, lift=(float)Math.sin(phase)*speed;
        boolean sprint=p.isSprinting();
        float bob=(float)Math.cos(2*phase)*speed*(sprint?.88f:.46f);
        float lean=speed*(sprint?.33f:.105f);
        float roll=-stride*(sprint?.11f:.06f);
        float breathing=(float)Math.sin(time*.1f)*(1-speed);
        if (SurvivorsClient.rollPhase()<1) {
            float curl=(float)Math.sin(Math.PI*SurvivorsClient.rollPhase());
            m.head.xRot=1.1f*curl;
            m.body.xRot=.45f*curl;
            m.rightLeg.xRot=-1.68f*curl;
            m.leftLeg.xRot=-1.39f*curl;
            m.rightArm.xRot=m.leftArm.xRot=-1.93f*curl;
            m.leftArm.yRot=.32f;
            m.rightArm.yRot=-.32f;
            return;
        }
        if (SurvivorsClient.drawing()) {
            float pull=SurvivorsClient.charge();
            sword.xRot=-1.52f;
            sword.yRot=side*(.18f+.23f*pull);
            sword.x-=side*pull*2.5f;
            free.xRot=-1.54f;
            free.yRot=side*(.4f+pull*.78f);
            free.z=4*pull;
            m.body.yRot=-side*(.28f+pull*.3f);
            return;
        }
        if (SurvivorsClient.flying()) {
            float dive=Math.clamp((float)-p.getDeltaMovement().y,0,1);
            sword.xRot=-2.91f+1.4f*dive;
            sword.zRot=side*(.32f+.12f*(float)Math.sin(time*.5f));
            free.xRot=.9f-2.3f*dive;
            free.zRot=-side*.85f;
            m.rightLeg.xRot=-1.23f+1.42f*dive;
            m.leftLeg.xRot=.78f-1.68f*dive;
            m.body.xRot=.12f+.5f*dive;
            m.head.xRot=.55f;
            return;
        }
        if (!p.onGround()) {
            m.rightLeg.xRot=-.73f;
            m.leftLeg.xRot=.49f;
            free.zRot=-side*.76f;
            bob=0;
        } else {
            float reach=sprint?1.26f:.9f;
            m.rightLeg.xRot=reach*stride+.24f*Math.max(0,lift);
            m.leftLeg.xRot=-reach*stride+.24f*Math.max(0,-lift);
            m.rightLeg.y-=Math.max(0,lift)*(sprint?2.4f:1);
            m.leftLeg.y-=Math.max(0,-lift)*(sprint?2.4f:1);
            m.rightArm.xRot=-stride*(sprint?1.22f:.72f);
            m.leftArm.xRot=-m.rightArm.xRot;
            sword.xRot=sword.xRot*.55f+(sprint?.56f:-.38f);
            sword.zRot=side*(.18f+.16f*speed);
            free.zRot=-side*(.12f+.19f*speed);
        }
        float land=(float)Math.sin(Math.PI*SurvivorsClient.landing());
        bob+=land*2.3f+breathing*.18f;
        lean+=land*.48f;
        m.body.xRot+=lean;
        m.body.zRot+=roll;
        m.body.yRot+=stride*.22f;
        m.head.zRot-=roll*.45f;
        m.body.y+=bob;
        m.head.y+=bob;
        m.head.z-=lean*6;
        m.rightArm.y+=bob-roll*5;
        m.leftArm.y+=bob+roll*5;
        m.rightArm.z+=stride;
        m.leftArm.z-=stride;
        float t=SurvivorsClient.swingPhase();
        if (t<1) {
            float cut=(float)Math.sin(Math.PI*Math.pow(t,.72));
            float sweep=(float)Math.cos(Math.PI*t);
            int direction=SurvivorsClient.combo()==1?-side:side;
            sword.xRot=-.35f-cut*1.45f;
            sword.yRot=direction*sweep*cut*2;
            sword.zRot=side*cut*(SurvivorsClient.combo()==2?1.38f:.72f);
            free.xRot=.86f*cut;
            free.zRot=-side*.68f*cut;
            m.body.xRot+=.28f*cut;
            m.body.zRot+=direction*.18f*cut;
        }
    }
}
