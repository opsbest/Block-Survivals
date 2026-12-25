package dev.survivors.client;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

public record MobMotion(float gait,float weight,float attack,float recoil,boolean crawl,boolean heavy,boolean aiming) {
    private static final Map<LivingEntityRenderState,MobMotion> MOTION = new WeakHashMap<>();

    public static MobMotion get(LivingEntityRenderState s) {
        return SurvivorsClient.active ? MOTION.get(s) : null;
    }

    public static void capture(LivingEntity mob,LivingEntityRenderState s,float delta) {
        if (!SurvivorsClient.enemy(mob.getId())) {
            MOTION.remove(s);
            return;
        }
        boolean crawl=mob.getType()==EntityType.SPIDER || mob.getType()==EntityType.SILVERFISH || mob.getType()==EntityType.ENDERMITE;
        boolean heavy=mob.getType()==EntityType.RAVAGER || mob.isCurrentlyGlowing();
        float t=s.walkAnimationPos*(crawl?1.26f:heavy?.55f:.8f)+mob.getId()*2.4f;
        float weight=Math.clamp(s.walkAnimationSpeed*1.5f,0,1);
        float hit=Math.max(0,(mob.hurtTime-delta)/10f);
        float attack=(float)Math.sin(mob.getAttackAnim(delta)*Math.PI);
        MOTION.put(s,new MobMotion(t,weight,attack,hit,crawl,heavy,mob.isUsingItem()));
    }
}
