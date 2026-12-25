package dev.survivors;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.arrow.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Vanilla projectile visuals. Only this run's enemies can be hit. */
final class Shots {
    private final List<Flight> flights=new ArrayList<>();
    private final Game game;
    Shots(Game game) { this.game=game; }

    private int lv(Upgrade u) { return game.lv(u); }
    private static class Flight {
        AbstractArrow arrow;
        Vec3 last;
        float power;
        ArrowKind kind;
        int age;

    }

    private Vec3 aim(ServerPlayer p,float yaw) {
        Vec3 forward=Vec3.directionFromRotation(0,yaw);
        Vec3 target=forward;
        double best=.945;
        for (Mob m:game.near(p,30)) {
            Vec3 d=m.getBoundingBox().getCenter().subtract(p.getEyePosition());
            double score=d.multiply(1,0,1).normalize().dot(forward)-d.length()*.0009;
            if (score>best && p.hasLineOfSight(m)) {
                best=score;
                target=d.normalize();
            }
        }
        return target;
    }

    void fire(ServerPlayer p,float yaw,float power,ArrowKind kind) {
        launch(p,aim(p,yaw),power,kind,power>=.99f?lv(Upgrade.VOLLEY):0);
    }

    void fan(ServerPlayer p,float yaw,int count) {
        launch(p,Vec3.directionFromRotation(0,yaw),.75f,ArrowKind.STANDARD,count);
    }

    private void launch(ServerPlayer p,Vec3 aim,float power,ArrowKind kind,int spread) {
        for (int i=-spread;i<=spread;i++) {
            Flight f=new Flight();
            f.arrow=new Arrow(p.level(),p,new ItemStack(Items.ARROW),new ItemStack(Items.BOW));
            f.arrow.setNoGravity(true);
            f.arrow.setNoPhysics(true);
            f.arrow.pickup=AbstractArrow.Pickup.DISALLOWED;
            f.arrow.addTag("survivors.shot");
            f.last=f.arrow.position();
            f.power=power*(i==0?1:.58f);
            f.kind=kind==ArrowKind.BLAST && (i!=0 || power<.5f) ? ArrowKind.STANDARD : kind;
            Vec3 dir=aim.yRot(i*.16f);
            f.arrow.shoot(dir.x,dir.y,dir.z,1.15f+power*1.15f,0);
            if (p.level().addFreshEntity(f.arrow)) flights.add(f);
        }
        p.level().playSound(null,p.blockPosition(),SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS,1,.9f+power*.25f);
    }

    void clear() {
        for (Flight f:flights) f.arrow.discard();
        flights.clear();
    }

    void tick(ServerPlayer p) {
        for (Iterator<Flight> it=flights.iterator();it.hasNext();) {
            Flight f=it.next();
            if (advance(p,f)) {
                f.arrow.discard();
                it.remove();
            }
        }
    }

    private boolean advance(ServerPlayer p,Flight f) {
        if (f.arrow.isRemoved() || ++f.age>44 || p.level()!=f.arrow.level()) return true;
        ServerLevel w=p.level();
        Vec3 to=f.arrow.position(),from=f.last;
        if (to.equals(from)) return false;
        var wall=w.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        boolean blocked=wall.getType()!=HitResult.Type.MISS;
        if (blocked) to=wall.getLocation();
        var effect=f.kind==ArrowKind.BLAST?ParticleTypes.FLAME:ParticleTypes.CRIT;
        for (int i=1;i<=3;i++) {
            Vec3 at=from.lerp(to,i/3d);
            w.sendParticles(effect,at.x,at.y,at.z,1,0,0,0,0);
        }
        Mob closest=null;
        Vec3 point=to;
        double nearest=Double.MAX_VALUE;
        for (Mob m:game.targets()) {
            if (!m.isAlive()) continue;
            var box=m.getBoundingBox().inflate(.3);
            Vec3 at=box.contains(from)?from:box.clip(from,to).orElse(null);
            if (at==null) continue;
            if (from.distanceToSqr(at)<nearest) {
                closest=m;
                point=at;
                nearest=from.distanceToSqr(at);
            }
        }
        f.last=f.arrow.position();
        if (closest==null && !blocked) {
            if (f.age>=24) return true;
            f.arrow.setDeltaMovement(f.arrow.getDeltaMovement().add(0,-.018,0));
            return false;
        }
        impact(p,f,closest,point);
        return true;
    }

    private void impact(ServerPlayer p,Flight f,Mob target,Vec3 at) {
        var w=p.level();
        float base=(6+14*f.power)*(1+.2f*lv(Upgrade.BOW_POWER));
        if (target!=null) {
            game.hit(w,p,target,game.damage(base));
            w.playSound(null,target.blockPosition(),SoundEvents.ARROW_HIT,SoundSource.PLAYERS,.7f,1.2f);
        }
        if (f.kind==ArrowKind.BLAST) {
            for(int i=0;i<32;i++) {
                double a=i*Math.PI/16, r=4.4+.7*(lv(Upgrade.BLAST)-1);
                w.sendParticles(ParticleTypes.FLAME,at.x+r*Math.cos(a),at.y+.1,at.z+r*Math.sin(a),2,.05,.05,.05,.03);
            }
            w.sendParticles(ParticleTypes.EXPLOSION,at.x,at.y,at.z,1,0,0,0,0);
            w.sendParticles(ParticleTypes.FLAME,at.x,at.y,at.z,14,.18,.18,.18,.13);
            w.playSound(null,at.x,at.y,at.z,SoundEvents.GENERIC_EXPLODE.value(),SoundSource.PLAYERS,.55f,1.4f);
        }
        boolean bounce=target!=null && lv(Upgrade.ARC_BOW)>0;
        for (Mob m:game.targets()) {
            if (!m.isAlive()) continue;
            double d=m.getBoundingBox().getCenter().distanceTo(at);
            if (bounce && m!=target && d<6) {
                game.line(w,at,m.getEyePosition());
                game.hit(w,p,m,game.damage(4*lv(Upgrade.ARC_BOW)));
                bounce=false;
            }
            if (f.kind==ArrowKind.BLAST) {
                double radius=4.4+.70*(lv(Upgrade.BLAST)-1);
                if (d<radius) {
                    Vec3 center=m.getBoundingBox().getCenter();
                    Vec3 start=at.add(center.subtract(at).normalize().scale(.05));
                    if (w.clip(new ClipContext(start,center,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS) {
                        float force=(float)(1-d/radius);
                        game.hit(w,p,m,game.damage((9+15*force)*(.5f+.5f*f.power)));
                        if (!game.isBoss(m)) m.knockback(.85*force,at.x-m.getX(),at.z-m.getZ());
                    }
                }
            }
        }
    }
}
