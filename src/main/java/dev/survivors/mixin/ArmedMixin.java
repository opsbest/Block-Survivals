package dev.survivors.mixin;

import dev.survivors.Upgrade;
import dev.survivors.client.SurvivorsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidMobRenderer.class)
public abstract class ArmedMixin {
    @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"))
    private static void survivors$pose(LivingEntity entity, HumanoidRenderState pose,
                                       float delta, ItemModelResolver models, CallbackInfo ci) {
        if (!SurvivorsClient.active || entity != Minecraft.getInstance().player) return;
        if (SurvivorsClient.level(Upgrade.HELMET)>0) pose.headEquipment = SurvivorsClient.equipment(Upgrade.HELMET);
        if (SurvivorsClient.level(Upgrade.CHEST)>0) pose.chestEquipment = SurvivorsClient.equipment(Upgrade.CHEST);
        if (SurvivorsClient.level(Upgrade.LEGS)>0) pose.legsEquipment = SurvivorsClient.equipment(Upgrade.LEGS);
        if (SurvivorsClient.level(Upgrade.GREAVES)>0) pose.feetEquipment = SurvivorsClient.equipment(Upgrade.GREAVES);
        boolean right = pose.mainArm == HumanoidArm.RIGHT;
        if (!entity.isUsingItem() || SurvivorsClient.flying()) {
            var weapon = SurvivorsClient.drawing()?new ItemStack(Items.BOW):SurvivorsClient.flying() ? new ItemStack(Items.MACE) : SurvivorsClient.equipment(Upgrade.SWORD);
            models.updateForLiving(pose.getMainHandItemState(), weapon,
                    right ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, entity);
        }
        pose.bodyRot += SurvivorsClient.twist() * (right ? 1 : -1);
        if (SurvivorsClient.rollPhase()<1) pose.bodyRot=SurvivorsClient.rollYaw();
        if (SurvivorsClient.flying()) pose.attackTime = 0.22f;
    }
}
