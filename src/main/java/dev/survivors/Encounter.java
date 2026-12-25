package dev.survivors;

import static dev.survivors.ModLanguage.tr;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/** One boss fight. Telegraph positions stay fixed once the warning begins. */
final class Encounter {
    private static final String[] NAMES = {"Hisar Yıkan", "Kızıl Cellat", "Kül Hükümdarı", "Ağ Kraliçesi", "Kara Muhafız", "Boz Boynuz", "Altın Han", "Gelgit Bekçisi"};
    private static final String[] ATTACKS = {"Hücum", "Yer sarsıntısı", "Kül yağmuru"};
    private static final String[] EN_NAMES={"Fortress Breaker","Crimson Executioner","Lord of Ash","Web Queen","Black Sentinel","Greyhorn","Golden Khan","Tidekeeper"};
    private static final String[] EN_ATTACKS={"Charge","Quake","Ashfall"};
    private String bossName(){return tr(NAMES[kind],EN_NAMES[kind]);}
    private final Mob boss;
    private final ServerBossEvent bar;
    private final Runnable summon;
    private final int kind,round;
    private final boolean firstFight;
    private int barrier, summons;
    private float spent;
    private int window;
    private int phase, clock, next, attack, strike, dash;
    private Vec3 target, origin, velocity;
    private boolean hit;

    Encounter(Mob boss,ServerBossEvent bar,int kind,int round,int level,ServerPlayer player,Runnable summon) {
        this.boss=boss;
        this.bar=bar;
        this.summon=summon;
        this.round=round;
        firstFight=round==0;
        this.kind=kind;
        attack=kind%3;
        int health=firstFight ? Math.min(260,200+level*4) : Math.min(1024,640+round*90+level*8);
        boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        boss.setHealth(boss.getMaxHealth());
        boss.getAttribute(Attributes.SCALE).setBaseValue(kind==0?1.18:kind==3?2.15:1.55);
        boss.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(.9);
        boss.getAttribute(Attributes.ARMOR).setBaseValue(firstFight ? 2 : Math.min(14,5+round));
        boss.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(firstFight ? 6 : Math.min(21,10+round*1.5));
        if(kind==1 || kind==4 || kind==6 || kind==7)
            boss.getAttribute(Attributes.ATTACK_DAMAGE).addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    Net.id("boss_weapon"),kind==1 ? -.55 : -.35,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        boss.setGlowingTag(true);
        boss.setCustomName(Component.literal(bossName()));
        advance(player);
    }

    // A burst can reach a phase threshold, but cannot erase the next phase.
    float incoming(float raw) {
        if (clock<barrier) return 0;
        if (clock-window>=20) { spent=0; window=clock; }
        float floor=phase==3 ? 0 : boss.getMaxHealth()*(3-phase)/3f;
        float budget=boss.getMaxHealth()*(firstFight ? .15f : .095f);
        float amount=Math.min(firstFight ? raw : raw/(1.15f+.12f*round),budget-spent);
        amount=Math.max(0,Math.min(amount,boss.getHealth()-floor+.5f));
        spent+=amount;
        return amount;
    }

    private void sound(SoundEvent event,float pitch) {
        boss.level().playSound(null,boss.blockPosition(),event,SoundSource.HOSTILE,1.3f,pitch);
    }

    private void advance(ServerPlayer p) {
        phase++;
        strike=dash=0;
        if (phase>1) barrier=clock+(firstFight ? 12 : 32);
        summons=clock+155;
        spent=0;
        boss.setNoAi(false);
        boss.setTarget(p);
        boss.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.265+.03*phase);
        bar.setColor(phase==1?BossEvent.BossBarColor.PURPLE:phase==2?BossEvent.BossBarColor.YELLOW:BossEvent.BossBarColor.RED);
        bar.setName(Component.literal(bossName()+tr("  ·  Evre ","  ·  Phase ")+phase+"/3"));
        p.displayClientMessage(bar.getName(),true);
        sound(SoundEvents.RAVAGER_ROAR,1.2f-phase*.14f);
        if (phase>1) for(int i=0;i<(firstFight ? 1 : phase);i++) summon.run();
        next=clock+(phase==1?25:42);
    }

    void tick(ServerPlayer p) {
        if (!boss.isAlive()) return;
        clock++;
        ServerLevel world=p.level();
        if (phase<3 && boss.getHealth()<=boss.getMaxHealth()*(3-phase)/3f+.5f) advance(p);
        if (clock<barrier) {
            if (clock%3==0) world.sendParticles(ParticleTypes.ENCHANT,boss.getX(),boss.getY()+1,boss.getZ(),26,1.5,1.2,1.5,.2);
            bar.setName(Component.literal(bossName()+tr(" · Evre "," · Phase ")+phase+tr("/3 · §bKalkan","/3 · §bShield")));
            return;
        }
        if (clock==barrier) bar.setName(Component.literal(bossName()+tr(" · Evre "," · Phase ")+phase+"/3"));
        if (!firstFight && clock>=summons) {
            for (int i=0;i<phase;i++) summon.run();
            summons=clock+190-phase*22;
        }
        if (dash>0) {
            dash--;
            boss.setDeltaMovement(velocity.x,boss.getDeltaMovement().y,velocity.z);
            boss.hurtMarked=true;
            world.sendParticles(ParticleTypes.CLOUD,boss.getX(),boss.getY()+.4,boss.getZ(),8,.5,.2,.5,.03);
            if (!hit && p.distanceTo(boss)<2.9) {
                hit=true;
                hurt(p,boss.position());
            }
            if (dash==0 || boss.horizontalCollision) finish(p);
            return;
        }
        if (clock==next) {
            origin=boss.position();
            target=p.position();
            velocity=target.subtract(origin).multiply(1,0,1).normalize().scale(1.05);
            boss.getNavigation().stop();
            boss.setNoAi(true);
            boss.setDeltaMovement(Vec3.ZERO);
            strike=clock+(firstFight ? 38 : 28)-3*phase;
            p.displayClientMessage(Component.literal("§c⚠ "+(kind==7 && attack==1 ? tr("Gelgit halkası","Tidal ring") : tr(ATTACKS[attack],EN_ATTACKS[attack]))+tr("  §f·  Bölgeden çık!","  §f·  Get out of the area!")),true);
            sound(SoundEvents.EVOKER_PREPARE_SUMMON,1+.1f*phase);
        }
        if (strike==0) return;
        if (clock<strike) {
            if (clock%3==0) {
                if (attack==0) {
                    Vec3 side=new Vec3(velocity.z,0,-velocity.x);
                    for (int i=0;i<=14;i++) {
                        mark(world,origin.add(velocity.scale(i)).add(side.scale(2)));
                        mark(world,origin.add(velocity.scale(i)).subtract(side.scale(2)));
                    }
                } else if (attack==1 && kind==7) {
                    ring(world,origin,3);
                    ring(world,origin,8);
                } else if (attack==1) ring(world,origin,5.5);
                else for (int j=0;j<phase;j++) ring(world,meteor(j),2.7);
            }
            return;
        }
        strike=0;
        sound(SoundEvents.WARDEN_SONIC_BOOM,1.25f);
        if (attack==1 && kind==7) {
            double d=p.position().distanceTo(origin);
            for(int i=0;i<64;i++){
                double a=i*Math.PI/32, r=3+(i%5)*1.25;
                world.sendParticles(ParticleTypes.SPLASH,origin.x+r*Math.cos(a),origin.y+.5,origin.z+r*Math.sin(a),6,.2,.8,.2,.05);
            }
            if(d>3 && d<8) hurt(p,origin);
            finish(p);
            return;
        }
        if (attack==0) {dash=13; hit=false; return;}
        for (int i=0;i<(attack==1?1:phase);i++) {
            Vec3 at=attack==1?origin:meteor(i);
            world.sendParticles(ParticleTypes.EXPLOSION,at.x,at.y+.5,at.z,5,1,.3,1,.1);
            world.sendParticles(ParticleTypes.FLAME,at.x,at.y+.4,at.z,45,1.5,.3,1.5,.1);
            if (p.position().distanceTo(at)<(attack==1?5.5:2.7)) hurt(p,at);
        }
        finish(p);
    }

    private Vec3 meteor(int i) {
        if(kind==6)return target.add(i*velocity.x*3,0,i*velocity.z*3);
        return i==0?target:target.add(i==1?4:-4,0,i==1?2:-2);
    }

    private void finish(ServerPlayer p) {
        dash=0;
        boss.setNoAi(false);
        boss.setTarget(p);
        next=clock+68-phase*12;
        attack=(attack+1)%3;
    }

    private void hurt(ServerPlayer p,Vec3 at) {
        int damage=firstFight ? 5+phase : Math.min(26,8+phase*3+round);
        if (!p.hurtServer(p.level(),p.damageSources().mobAttack(boss),damage)) return;
        p.knockback((kind==0 || kind==5) && !firstFight ? 1.55 : .9,at.x-p.getX(),at.z-p.getZ());
        var effect=switch(kind) {
            case 1 -> net.minecraft.world.effect.MobEffects.WEAKNESS;
            case 3 -> net.minecraft.world.effect.MobEffects.SLOWNESS;
            case 4 -> net.minecraft.world.effect.MobEffects.WITHER;
            default -> null;
        };
        if (kind==2) p.igniteForSeconds(2);
        if (kind==7) { p.setTicksFrozen(145); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS,35,0)); }
        if (kind==6) boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED,45,1));
        if (effect!=null) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect,50,0));
    }

    private void ring(ServerLevel w,Vec3 at,double r) {
        for (int i=0;i<32;i++) mark(w,at.add(r*Math.cos(i*Math.PI/16),0,r*Math.sin(i*Math.PI/16)));
    }

    private void mark(ServerLevel w, Vec3 at) {
        w.sendParticles(ParticleTypes.FLAME,at.x,at.y+.16,at.z,1,0,.04,0,0);
    }
}
