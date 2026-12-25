package dev.survivors;

import static dev.survivors.ModLanguage.tr;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/** One run for one player. */
public class Game {
    public static final String WAVE_TAG = "survivors.wave";
    private int setRank, wardReady, echoes, nextBoss=1800, bossCount;
    private boolean resurrected, enraged;
    private int trophies;
    private Encounter encounter;
    private final Deque<Integer> bosses=new ArrayDeque<>();
    private int lastBoss=-1;
    private int enchanted, nextLevel, retaliation, frostCooldown;
    private Upgrade forge;
    private boolean deferred;
    private float xpFraction;

    private int rewardStatus() {
        if (forge!=null) return 3;
        if (trophies>0) return 2;
        return pending>0 ? 1 : 0;
    }

    public void claim(ServerPlayer p) {
        if (!rolling() && drawing<0 && rewardStatus()!=0 && !airborne && offer==null) offerCards(p);
    }
    private final int initialFood;
    private final float initialSaturation;

    private final Shots shots=new Shots(this);
    private ArrowKind arrow=ArrowKind.STANDARD;
    private int rolled=-200, drawing=-1, bowReady, shadowUntil=-1;
    private float rollYaw;
    private boolean rolling() { return ticks-rolled<9; }
    private int rollCooldown() { return Math.max(0,Upgrade.rollTicks(lv(Upgrade.QUICKSTEP))-(ticks-rolled)); }
    List<Mob> targets() { return mobs; }
    boolean isBoss(Mob m) { return boss==m; }

    public void action(ServerPlayer p, Net.Action a) {
        if (offer!=null || airborne || rolling()) return;
        switch(a.kind()) {
            case Net.Action.CLAIM -> claim(p);
            case Net.Action.ROLL -> {
                if (!p.onGround() || p.isPassenger() || rollCooldown()>0) return;
                drawing=-1;
                rollYaw=net.minecraft.util.Mth.wrapDegrees(a.value());
                rolled=ticks;
                shadowUntil=ticks+36;
                p.heal(lv(Upgrade.RECOVERY)*.5f);
                sound(p,SoundEvents.PLAYER_ATTACK_SWEEP,1.5f);
                pushRoll(p);
                if (lv(Upgrade.ICE_ROLL)>0) {
                    for (Mob m:near(p,4.5)) m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,45,2));
                    blast(p.level(),p,p.position(),4.5,5*lv(Upgrade.ICE_ROLL),ParticleTypes.SNOWFLAKE);
                }
            }
            case Net.Action.DRAW -> {
                if (drawing>=0 || ticks<bowReady) return;
                drawing=ticks;
                sound(p,SoundEvents.CROSSBOW_LOADING_START.value(),1.25f);
            }
            case Net.Action.FIRE -> {
                if (drawing<0) return;
                float power=Math.clamp((ticks-drawing)/(float)Upgrade.drawTicks(lv(Upgrade.QUICK)),.1f,1);
                drawing=-1;
                bowReady=ticks+(arrow==ArrowKind.STANDARD || (arrow==ArrowKind.BLAST && power<.5f) ? 7:12);
                p.swing(InteractionHand.MAIN_HAND,true);
                shots.fire(p,a.value(),power,arrow);
            }
            case Net.Action.CANCEL -> drawing=-1;
            case Net.Action.CYCLE -> {
                if (lv(Upgrade.BLAST)==0) return;
                arrow=arrow==ArrowKind.STANDARD?ArrowKind.BLAST:ArrowKind.STANDARD;
                sound(p,SoundEvents.BUNDLE_INSERT,1.4f);
            }
            default -> {return;}
        }
        sync(p,true);
    }

    private void pushRoll(ServerPlayer p) {
        int age=ticks-rolled;
        Vec3 v=Vec3.directionFromRotation(0,rollYaw).scale(.82-.055*age);
        p.setDeltaMovement(v.x,p.getDeltaMovement().y,v.z);
        p.hurtMarked=true;
        p.level().sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY()+.12,p.getZ(),4,.24,.04,.24,.03);
    }

    private final UUID owner;
    private final boolean courtyard;
    private final int[] levels = new int[Upgrade.values().length];
    private final List<Mob> mobs = new ArrayList<>();
    private final Random random = new Random();
    private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal(tr("Şampiyon","Champion")),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private Mob boss;
    private List<Upgrade> offer;
    private int ticks, kills, level = 1, xp, lastXp, pending, rerolls = 3;

    private int combo, lastSwing = -100, slashStep = 99, slashCombo;
    private float slashYaw;
    private double slashRange;

    private int launch = -400, impact = -200, maceReduction;
    private static final double SLAM_RADIUS = 4.5;
    private Vec3 center;
    private boolean airborne;

    public boolean blockHit(ServerPlayer p, net.minecraft.world.damagesource.DamageSource source) {
        if (source.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD)
                || source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)) return false;
        if (rolling() || airborne || ticks-impact<10 || offer!=null) return true;
        if (!(source.getEntity() instanceof Mob m) || !mobs.contains(m)) return false;
        boolean shield = lv(Upgrade.WARD)>0 && ticks>=wardReady;
        if (shield || random.nextFloat()<.06f*lv(Upgrade.DODGE)+.04f*lv(Upgrade.AEGIS)) {
            if (shield) wardReady=ticks+20*(15-3*lv(Upgrade.WARD));
            sound(p,SoundEvents.SHIELD_BLOCK.value(),1.2f);
            p.level().sendParticles(ParticleTypes.ENCHANTED_HIT,p.getX(),p.getY()+1,p.getZ(),10,.4,.5,.4,.04);
            return true;
        }
        if (lv(Upgrade.RETALIATE)>0 && ticks>=retaliation && p.invulnerableTime<=10) {
            retaliation=ticks+20;
            blast(p.level(),p,p.position(),4,lv(Upgrade.RETALIATE)*5,ParticleTypes.ENCHANTED_HIT);
        }
        if (lv(Upgrade.THORNS)>0 && m.isAlive() && p.invulnerableTime<=10)
            m.hurtServer(p.level(),p.damageSources().thorns(p),3*lv(Upgrade.THORNS));
        return false;
    }

    public boolean revive(ServerPlayer p) {
        if (lv(Upgrade.PHOENIX)==0 || resurrected) return false;
        resurrected=true;
        p.setHealth(p.getMaxHealth()*.65f);
        p.clearFire();
        p.invulnerableTime=60;
        p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,60,3));
        p.level().broadcastEntityEvent(p,(byte)35);
        sound(p,SoundEvents.TOTEM_USE,1);
        return true;
    }

    private void sound(ServerPlayer p, net.minecraft.sounds.SoundEvent event, float pitch) {
        p.level().playSound(null,p.blockPosition(),event,SoundSource.PLAYERS,.75f,pitch);
    }

    private int maceDelay() { return Math.max(120, Upgrade.maceTicks(lv(Upgrade.MASTERY))-maceReduction); }

    public void leap(ServerPlayer p) {
        if (rolling() || drawing>=0 || lv(Upgrade.MACE)==0 || offer != null || airborne || ticks - launch < maceDelay() || !p.onGround() || p.isPassenger() || p.getAbilities().flying) return;
        launch = ticks;
        maceReduction = 0;
        airborne = true;
        Vec3 forward = Vec3.directionFromRotation(0, p.getYRot());
        p.setDeltaMovement(forward.scale(0.42).add(0, 1.55, 0));
        p.hurtMarked = true;
        p.level().sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY(), p.getZ(), 32, .7, .15, .7, .12);
        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1, .6f);
        sync(p, true);
    }

    private void slam(ServerLevel world, ServerPlayer p) {
        int age = ticks - launch;
        if (airborne) {
            p.resetFallDistance();
            if (age > 3 && p.onGround()) {
                airborne = false;
                impact = ticks;
                center = p.position();
                p.swing(InteractionHand.MAIN_HAND, true);
                world.playSound(null, p.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1, .85f);
                if (lv(Upgrade.STORM)>0) {
                    for (Mob m:near(p,11).stream().limit(2*lv(Upgrade.STORM)).toList()) {
                        line(world,m.getEyePosition().add(0,6,0),m.getEyePosition());
                        hit(world,p,m,damage(8));
                    }
                    sound(p,SoundEvents.TRIDENT_THUNDER.value(),1.6f);
                }
                for (Mob m : near(p, SLAM_RADIUS)) {
                    hit(world, p, m, damage((12+2*lv(Upgrade.SWORD))*(1+.20f*lv(Upgrade.LANDING))));
                    m.knockback(1.15, p.getX() - m.getX(), p.getZ() - m.getZ());
                }
                sync(p, true);
            } else if (age > 70 || p.isInWater() || p.getAbilities().flying) {
                airborne = false;
            } else {
                if (age == 20) {
                    Vec3 v = p.getDeltaMovement();
                    p.setDeltaMovement(v.x, -1.85, v.z);
                    p.hurtMarked = true;
                }
                world.sendParticles(ParticleTypes.GUST, p.getX(), p.getY(), p.getZ(), 1, .15, .1, .15, 0);
            }
        }
        int wave = ticks - impact;
        if (wave < 7) {
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * i / 16, r = SLAM_RADIUS * (wave+1) / 7;
                world.sendParticles(ParticleTypes.CLOUD, center.x + r * Math.cos(a), center.y + .25,
                        center.z + r * Math.sin(a), 2, .1, .15, .1, .035);
            }
        }
    }

    /** Manual 3-hit combo: left slash, right slash, then a full spin. */
    public void attack(ServerPlayer p, float yaw) {
        int cooldown = Upgrade.swingTicks(lv(Upgrade.HASTE));
        if (rolling() || drawing>=0 || airborne || offer != null || !Float.isFinite(yaw) || ticks - lastSwing < cooldown) return;
        combo = ticks - lastSwing > 20 ? 0 : (combo + 1) % 3;
        lastSwing = ticks;
        ServerLevel world = p.level();
        boolean spin = combo == 2;
        int sword = lv(Upgrade.SWORD);
        slashYaw = yaw;
        slashCombo = combo;
        slashRange = 3.2 + (sword+lv(Upgrade.REACH)) * 0.35 + (spin ? 0.6 : 0);
        slashStep = 0;
        p.swing(InteractionHand.MAIN_HAND, true);
        world.playSound(null, p.getX(), p.getY(), p.getZ(), spin ? SoundEvents.PLAYER_ATTACK_CRIT : SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 1f, 0.9f + combo * 0.15f);
        double dx = -Math.sin(Math.toRadians(yaw)), dz = Math.cos(Math.toRadians(yaw));
        boolean connected = false;
        for (Mob m : near(p, slashRange)) {
            double mx = m.getX() - p.getX(), mz = m.getZ() - p.getZ(), len = Math.max(0.001, Math.hypot(mx, mz));
            double forward=mx*dx+mz*dz;
            if (!p.hasLineOfSight(m)) continue;
            if (!spin && len>1.2 && forward/len<.35) continue;
            connected = true;
            if (lv(Upgrade.EMBER)>0) m.igniteForSeconds(lv(Upgrade.EMBER));
            if (lv(Upgrade.POISON)>0) m.addEffect(new MobEffectInstance(MobEffects.POISON,40*lv(Upgrade.POISON),0));
            boolean crit = random.nextFloat()<lv(Upgrade.CRIT)*.1f;
            if (crit) world.sendParticles(ParticleTypes.CRIT,m.getX(),m.getY()+1,m.getZ(),12,.4,.5,.4,.09);
            float base=5+sword*2;
            if (ticks<=shadowUntil) base*=1+.3f*lv(Upgrade.SHADOW);
            if (spin) base*=1.8f;
            hit(world,p,m,damage(base*(crit?2:1)*(1+.18f*lv(Upgrade.CLEAVE))));
            m.knockback(spin ? 0.9 : 0.35, -mx / len, -mz / len);
            world.sendParticles(ParticleTypes.DAMAGE_INDICATOR, m.getX(), m.getY() + 1, m.getZ(), 3, 0.2, 0.2, 0.2, 0.1);
        }
        if (connected) shadowUntil=-1;
        if (connected && spin) {
            if (lv(Upgrade.FAN)>0) { shots.fan(p,yaw,lv(Upgrade.FAN)); }
            if (lv(Upgrade.ARC)>0) {
                Vec3 from=p.getEyePosition();
                for (Mob m:near(p,10).stream().limit(2).toList()) {
                    line(world,from,m.getEyePosition());
                    hit(world,p,m,damage(9*lv(Upgrade.ARC)));
                    from=m.getEyePosition();
                }
            }
            if (lv(Upgrade.FANGS)>0) {
                for (int j=1;j<=7;j++) world.sendParticles(ParticleTypes.ENCHANTED_HIT,p.getX()+dx*j,p.getY()+.3,p.getZ()+dz*j,3,.4,.2,.4,.02);
                for (Mob m:near(p,7)) {
                    double x=m.getX()-p.getX(), z=m.getZ()-p.getZ();
                    if (dx*x+dz*z>0 && Math.abs(x*dz-z*dx)<2) hit(world,p,m,damage(5*lv(Upgrade.FANGS)));
                }
            }
            p.heal(.5f*lv(Upgrade.LEECH));
            if (lv(Upgrade.ECHO)>0) echoes=ticks+5;
            if (lv(Upgrade.SUN)>0) blast(world,p,p.position(),5,30,ParticleTypes.END_ROD);
            weapons(world,p);
        }
        sync(p, true);
    }

    /** Draws the slash arc over 3 ticks so it visibly travels. */
    private void animateSlash(ServerLevel world, ServerPlayer p) {
        if (slashStep > 2) return;
        double arc = slashCombo == 2 ? 360 : 140;
        for (int i = 0; i < 5; i++) {
            double t = (slashStep * 5 + i) / 14.0;
            if (slashCombo == 1) t = 1 - t; // backhand goes the other way
            double a = Math.toRadians(slashYaw - arc / 2 + arc * t);
            double x = p.getX() - Math.sin(a) * slashRange * 0.75, z = p.getZ() + Math.cos(a) * slashRange * 0.75;
            world.sendParticles(ParticleTypes.SWEEP_ATTACK, x, p.getY() + 1, z, 1, 0, 0, 0, 0);
            world.sendParticles(slashCombo == 2 ? ParticleTypes.ENCHANTED_HIT : ParticleTypes.CRIT, x, p.getY() + 1, z, 4, 0.2, 0.2, 0.2, 0.05);
        }
        slashStep++;
    }

    public static boolean inArena(ServerPlayer p) {
        return Math.abs(p.getX())<40 && Math.abs(p.getZ())<40
                && p.level().getBlockState(new BlockPos(0,79,0)).is(net.minecraft.world.level.block.Blocks.LODESTONE)
                && p.level().getBiome(new BlockPos(0,80,0)).is(net.minecraft.world.level.biome.Biomes.THE_VOID);
    }

    public Game(ServerPlayer p) {
        initialFood=p.getFoodData().getFoodLevel();
        initialSaturation=p.getFoodData().getSaturationLevel();
        p.getFoodData().setFoodLevel(20);
        owner=p.getUUID();
        courtyard=inArena(p);
        levels[Upgrade.SWORD.ordinal()] = 1;
        if (courtyard) {
            p.teleportTo(.5,80,-8.5);
            clearXP(p);
            p.removeAllEffects();
            p.clearFire();
            p.resetFallDistance();
        }
        lastXp = p.totalExperience;
        p.setHealth(p.getMaxHealth());
        sync(p, true);
    }

    private static void clearXP(ServerPlayer p) {
        p.setExperienceLevels(0);
        p.setExperiencePoints(0);
        p.totalExperience=0;
    }

    public UUID owner() { return owner; }
    int lv(Upgrade u) { return levels[u.ordinal()]; }
    private int needed() { return Math.min(360, 7+3*level+level*level/5); }
    float damage(float base) { return base * (1 + 0.2f * lv(Upgrade.POWER) + (enraged?.2f*lv(Upgrade.RAGE):0)); }

    public void tick(ServerPlayer p) {
        if (offer != null) return; // waiting for a card choice
        ServerLevel world = p.level();
        ticks++;
        if (ticks-rolled<8) pushRoll(p);
        if (ticks-rolled==9 && lv(Upgrade.GUARD)>0)
            p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,20*lv(Upgrade.GUARD),0));
        if (drawing>=0 && ticks-drawing>240) drawing=-1;
        if (ticks-rolled==9 && lv(Upgrade.PULSE)>0) {
            blast(world,p,p.position(),5,4*lv(Upgrade.PULSE),ParticleTypes.GUST);
            for (Mob m:near(p,5)) if (!isBoss(m)) m.knockback(1.8,p.getX()-m.getX(),p.getZ()-m.getZ());
        }
        shots.tick(p);
        if (courtyard && (Math.hypot(p.getX()-.5, p.getZ()-.5)>31.8 || p.getY()<76)) {
            p.teleportTo(.5,80,-8.5);
            p.resetFallDistance();
            airborne = false;
        }
        enraged = p.getHealth() < p.getMaxHealth()*.5f;
        if (ticks%60==0 && p.getHealth()<p.getMaxHealth()) {
            p.heal(1.5f + .5f*lv(Upgrade.BLOOM) + .25f*setRank + (enraged?.5f:0));
            world.sendParticles(ParticleTypes.HAPPY_VILLAGER,p.getX(),p.getY()+1,p.getZ(),5,.4,.5,.4,.01);
        }
        prune(p);
        if (boss==null && ticks>=nextBoss) spawnBoss(world,p);
        if (boss==null && ticks%20==0) spawnWave(world,p);
        if (boss!=null) encounter.tick(p);
        if (echoes==ticks) blast(world,p,p.position(),4.5,6*lv(Upgrade.ECHO),ParticleTypes.ENCHANTED_HIT);
        animateSlash(world, p);
        slam(world, p);
        if (!airborne) spells(world, p);
        experience(world, p);
        if (boss != null) bossBar.setProgress(Math.max(0, boss.getHealth() / boss.getMaxHealth()));
        if (ticks % 5 == 0) sync(p, true);
        if (!rolling() && drawing<0 && !airborne && rewardStatus()!=0 && !deferred) offerCards(p);
    }

    private void onKill(ServerPlayer p) {
        if (kills%6==0 && lv(Upgrade.RING)>0) {
            for (Mob enemy:near(p,6)) enemy.igniteForSeconds(3);
            blast(p.level(),p,p.position(),6,6*lv(Upgrade.RING),ParticleTypes.FLAME);
        }
        if (kills%15==0 && lv(Upgrade.BEACON)>0) {
            p.heal(2*lv(Upgrade.BEACON));
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,140,lv(Upgrade.BEACON)-1));
            p.level().sendParticles(ParticleTypes.HEART,p.getX(),p.getY()+1,p.getZ(),10,.6,.4,.6,.06);
            sound(p,SoundEvents.BEACON_ACTIVATE,1.7f);
        }
        if (!airborne && ticks-launch<maceDelay()) maceReduction+=lv(Upgrade.CATALYST);
        if (kills%4==0 && lv(Upgrade.SOUL)>0) p.heal(lv(Upgrade.SOUL));
        if (kills%20==0 && lv(Upgrade.QUARRY)>0) p.heal(2*lv(Upgrade.QUARRY));
        if (kills%12==0 && lv(Upgrade.FURY)>0)
            p.addEffect(new MobEffectInstance(MobEffects.SPEED,40*lv(Upgrade.FURY),1));
        if (kills%6==0) p.heal(1+Math.min(2,level/12));
    }
    private void prune(ServerPlayer p) {
        Iterator<Mob> it = mobs.iterator();
        while (it.hasNext()) {
            Mob m = it.next();
            if (m.isDeadOrDying()) {
                kills++;
                onKill(p);
                xp++; // Every wave kill counts even before the orb reaches the player.
                if (m==boss) {
                    p.heal(p.getMaxHealth()*.35f);
                    rerolls+=2;
                    trophies++;
                    deferred=false;
                    sound(p,SoundEvents.BEACON_ACTIVATE,1.35f);
                    p.displayClientMessage(Component.literal(tr("§6Zafer!  §f+2 yenileme ve ödül kartı","§6Victory!  §f+2 rerolls and a reward card")),true);
                }
                ((ServerLevel) m.level()).sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 1, m.getZ(), 12, 0.3, 0.4, 0.3, 0.05);
            }
            else if (!m.isRemoved()) continue;
            if (m == boss) { boss = null; encounter=null; nextBoss=ticks+1800; bossBar.removeAllPlayers(); }
            it.remove();
        }
    }

    private <T extends Mob> T spawn(ServerLevel world, ServerPlayer p, EntityType<T> type) {
        BlockPos pos = null;
        for (int attempt=0; attempt<20; attempt++) {
            double angle = random.nextDouble()*Math.PI*2, dist = 14+random.nextDouble()*5;
            int x = (int)Math.floor(p.getX()+Math.cos(angle)*dist);
            int z = (int)Math.floor(p.getZ()+Math.sin(angle)*dist);
            if (courtyard && Math.hypot(x,z)>29) continue;
            int y = courtyard ? 80 : world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
            BlockPos candidate = new BlockPos(x,y,z);
            if (y<=world.getMinY() || !world.getBlockState(candidate.below()).isSolid()
                    || !world.noCollision(type.getSpawnAABB(x+.5,y,z+.5))) continue;
            pos = candidate;
            break;
        }
        if (pos==null) return null;
        T mob = type.create(world,null,pos,EntitySpawnReason.EVENT,false,false);
        if (mob == null) return null;
        mob.stopRiding();
        mob.ejectPassengers();
        mob.setPersistenceRequired();
        mob.addTag(WAVE_TAG);
        mob.setCanPickUpLoot(false);
        mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET)); // no burning in daylight
        mob.setDropChance(EquipmentSlot.HEAD, 0);
        mob.setTarget(p);
        if (!world.addFreshEntity(mob)) return null;
        mobs.add(mob);
        return mob;
    }

    private void spawnWave(ServerLevel world, ServerPlayer p) {
        int minute = ticks / 1200;
        int count = Math.min(Math.min(10,2+minute+ticks/900), 80-mobs.size());
        for (int i = 0; i < count; i++) {
            int kind = random.nextInt(Math.min(20, 2 + ticks / 180));
            EntityType<? extends Mob> type = switch (kind) {
                case 1 -> EntityType.SPIDER;
                case 2 -> EntityType.HUSK;
                case 3 -> random.nextInt(3)==0 ? EntityType.SKELETON : EntityType.ZOMBIE;
                case 4 -> EntityType.DROWNED;
                case 5 -> EntityType.SILVERFISH;
                case 6 -> random.nextInt(4)==0 ? EntityType.VINDICATOR : EntityType.HUSK;
                case 7 -> EntityType.ENDERMITE;
                case 8 -> EntityType.ZOMBIE_VILLAGER;
                case 9 -> random.nextInt(3)==0?EntityType.STRAY:EntityType.HUSK;
                case 10 -> random.nextInt(3)==0?EntityType.BOGGED:EntityType.SPIDER;
                case 11 -> random.nextInt(4)==0?EntityType.CAVE_SPIDER:EntityType.ZOMBIE;
                case 12 -> random.nextInt(4)==0?EntityType.WITCH:EntityType.HUSK;
                case 13 -> random.nextInt(3)==0?EntityType.PILLAGER:EntityType.ZOMBIE;
                case 14 -> random.nextBoolean()?EntityType.WITHER_SKELETON:EntityType.SPIDER;
                case 15 -> random.nextInt(3)==0?EntityType.PARCHED:EntityType.HUSK;
                case 16 -> EntityType.ZOMBIFIED_PIGLIN;
                case 17 -> random.nextInt(4)==0 ? EntityType.BREEZE : EntityType.SPIDER;
                case 18 -> random.nextInt(5)==0 ? EntityType.ZOGLIN : EntityType.HUSK;
                case 19 -> random.nextInt(4)==0 ? EntityType.BLAZE : EntityType.ZOMBIE;
                default -> EntityType.ZOMBIE;
            };
            Mob m=spawn(world,p,type);
            if (m!=null && type==EntityType.VINDICATOR) {
                // Scale the equipped axe as well as base damage, only for ordinary waves.
                m.getAttribute(Attributes.ATTACK_DAMAGE).addTransientModifier(new AttributeModifier(
                        Net.id("wave_axe"), -.65, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            if (m!=null && ticks>600 && random.nextInt(14)==0) {
                m.setGlowingTag(true);
                m.getAttribute(Attributes.SCALE).setBaseValue(1.25);
                m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40+minute*3);
                m.setHealth(m.getMaxHealth());
                m.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.GOLDEN_CHESTPLATE));
            }
        }
        for (Mob m : mobs) {
            if(m.getTarget()!=p) m.setTarget(p);
        }
    }

    private void spawnBoss(ServerLevel world, ServerPlayer p) {
        if (boss != null) return;
        if (bosses.isEmpty()) {
            var pool=new ArrayList<>(List.of(0,1,2,3,4,5,6,7));
            do { Collections.shuffle(pool,random); } while(pool.get(0)==lastBoss);
            bosses.addAll(pool);
        }
        int kind=bosses.getFirst();
        boss = switch(kind) {
            case 1 -> spawn(world,p,EntityType.VINDICATOR);
            case 2 -> spawn(world,p,EntityType.HUSK);
            case 3 -> spawn(world,p,EntityType.SPIDER);
            case 4 -> spawn(world,p,EntityType.WITHER_SKELETON);
            case 5 -> spawn(world,p,EntityType.ZOGLIN);
            case 6 -> spawn(world,p,EntityType.ZOMBIFIED_PIGLIN);
            case 7 -> spawn(world,p,EntityType.DROWNED);
            default -> spawn(world,p,EntityType.RAVAGER);
        };
        if (boss==null) return;
        lastBoss=bosses.removeFirst();
        encounter=new Encounter(boss,bossBar,kind,bossCount++,level,p,()->{
            if (mobs.size()>=85) return;
            switch(kind) {
                case 1 -> spawn(world,p,EntityType.PILLAGER);
                case 2 -> spawn(world,p,EntityType.HUSK);
                case 3 -> spawn(world,p,EntityType.CAVE_SPIDER);
                case 4 -> spawn(world,p,EntityType.SKELETON);
                case 5 -> spawn(world,p,EntityType.ENDERMITE);
                case 6 -> spawn(world,p,EntityType.ZOMBIFIED_PIGLIN);
                case 7 -> spawn(world,p,EntityType.DROWNED);
                default -> spawn(world,p,EntityType.SPIDER);
            }
        });
        bossBar.addPlayer(p);
    }

    List<Mob> near(ServerPlayer p, double radius) {
        return mobs.stream().filter(m -> m.isAlive() && m.distanceTo(p) <= radius)
                .sorted(Comparator.comparingDouble(m -> m.distanceTo(p))).toList();
    }

    void hit(ServerLevel world, ServerPlayer p, Mob m, float amount) {
        if (!m.isAlive()) return;
        if (m.isOnFire()) amount*=1+.15f*lv(Upgrade.CINDER);
        if (m.hasEffect(MobEffects.SLOWNESS)) amount*=1+.15f*lv(Upgrade.SHATTER);
        if (m==boss) {
            amount=encounter.incoming(amount*(1+.25f*lv(Upgrade.HUNTER)));
            if (amount<=0) return;
        }
        else if (m.getHealth()<=m.getMaxHealth()*.06f*lv(Upgrade.EXECUTE)) amount+=m.getMaxHealth()*2;
        m.invulnerableTime = 0;
        m.hurtServer(world, world.damageSources().playerAttack(p), amount);

    }

    void line(ServerLevel world, Vec3 a, Vec3 b) {
        for (int i = 1; i <= 8; i++) {
            Vec3 v = a.lerp(b, i / 8.0);
            world.sendParticles(ParticleTypes.CRIT, v.x, v.y, v.z, 1, 0, 0, 0, 0);
        }
    }

    private void blast(ServerLevel world,ServerPlayer p,Vec3 at,double radius,int power,
                       net.minecraft.core.particles.SimpleParticleType particles) {
        for (Mob m : mobs) if (m.isAlive() && m.position().distanceTo(at)<radius) hit(world,p,m,damage(power));
        for (int i=0;i<22;i++) {
            double a=i*Math.PI/11;
            world.sendParticles(particles,at.x+radius*Math.cos(a),at.y+.6,at.z+radius*Math.sin(a),2,.15,.25,.15,.04);
        }
        sound(p,SoundEvents.FIREWORK_ROCKET_BLAST,1.5f);
    }

    private void spells(ServerLevel world, ServerPlayer p) {
        if (lv(Upgrade.FROSTSTEP)>0 && p.isSprinting() && ticks>=frostCooldown) {
            frostCooldown=ticks+10;
            for (Mob m:near(p,2+lv(Upgrade.FROSTSTEP))) m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,35,1));
            world.sendParticles(ParticleTypes.SNOWFLAKE,p.getX(),p.getY()+.15,p.getZ(),12,1,.1,1,.03);
        }
        if (lv(Upgrade.WIND)>0 && ticks%(20*(8-lv(Upgrade.WIND)))==0) {
            for (Mob m:near(p,5)) if (m!=boss) m.knockback(1.6,p.getX()-m.getX(),p.getZ()-m.getZ());
            world.sendParticles(ParticleTypes.GUST,p.getX(),p.getY()+1,p.getZ(),8,1,.2,1,.1);
            sound(p,SoundEvents.PLAYER_ATTACK_SWEEP,.7f);
        }
        if (lv(Upgrade.METEOR)>0 && ticks%120==0) {
            var targets=near(p,15);
            if (!targets.isEmpty()) {
                Vec3 at=targets.getFirst().position();
                line(world,at.add(0,9,0),at);
                blast(world,p,at,4,12*lv(Upgrade.METEOR),ParticleTypes.FLAME);
                for (Mob m:mobs) if (m.position().distanceTo(at)<4) m.igniteForSeconds(2);
            }
        }
        if (lv(Upgrade.VORTEX)>0 && ticks%100==0) {
            var targets=near(p,12);
            if (!targets.isEmpty()) {
                Vec3 at=targets.getFirst().position();
                for (Mob m:targets) if (m!=boss && m.position().distanceTo(at)<6)
                    m.setDeltaMovement(at.subtract(m.position()).scale(.28).add(0,.18,0));
                blast(world,p,at,6,4*lv(Upgrade.VORTEX),ParticleTypes.PORTAL);
            }
        }
        int halo = lv(Upgrade.HALO);
        if (halo>0 && ticks%30==0) {
            for (Mob m : near(p,3+.5*halo)) {
                hit(world,p,m,damage(2+halo));
                world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,m.getX(),m.getY()+.8,m.getZ(),5,.3,.3,.3,.02);
            }
        }
        int stars = lv(Upgrade.NOVA);
        if (stars>0 && ticks%80==0) {
            for (Mob m : near(p,10).stream().limit(stars).toList()) {
                Vec3 at = m.getEyePosition();
                line(world,at.add(0,5,0),at);
                world.sendParticles(ParticleTypes.END_ROD,at.x,at.y,at.z,14,.3,.4,.3,.08);
                hit(world,p,m,damage(10));
            }
        }
    }

    private void weapons(ServerLevel world, ServerPlayer p) {
        int arrows = lv(Upgrade.ARROWS), bolt = lv(Upgrade.LIGHTNING), frost = lv(Upgrade.FROST);
        if (arrows > 0)
            for (Mob m : near(p, 16).stream().limit(arrows).toList()) {
                line(world, p.getEyePosition(), m.getEyePosition());
                hit(world, p, m, damage(7));
            }
        if (bolt > 0) {
            List<Mob> targets = new ArrayList<>(near(p, 14));
            Collections.shuffle(targets, random);
            for (Mob m : targets.stream().limit(bolt).toList()) {
                LightningBolt l = EntityType.LIGHTNING_BOLT.create(world, EntitySpawnReason.EVENT);
                l.snapTo(m.getX(), m.getY(), m.getZ());
                l.setVisualOnly(true);
                world.addFreshEntity(l);
                hit(world, p, m, damage(14));
            }
        }
        if (frost > 0) {
            double r = 3 + frost * 0.6;
            for (int i = 0; i < 48; i++) {
                double a = i * Math.PI / 24;
                world.sendParticles(ParticleTypes.SNOWFLAKE, p.getX() + Math.cos(a) * r, p.getY() + 0.3,
                        p.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
            for (Mob m : near(p, r)) {
                m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2));
                hit(world, p, m, damage(1 + frost));
            }
        }
        int axes = lv(Upgrade.AXES);
        if (axes > 0) {
            for (Mob m : near(p, 5).stream().limit(axes + 1).toList()) {
                Vec3 from=p.getEyePosition(),to=m.getEyePosition();
                for(int i=0;i<=9;i++){
                    Vec3 at=from.lerp(to,i/9d).add(0,Math.sin(i*Math.PI/9)*.8,0);
                    world.sendParticles(ParticleTypes.WAX_OFF,at.x,at.y,at.z,2,.07,.07,.07,.02);
                }
                world.sendParticles(ParticleTypes.SWEEP_ATTACK,to.x,to.y,to.z,1,0,0,0,0);
                if (m.isAlive()) world.playSound(null,m.blockPosition(),SoundEvents.AXE_STRIP,SoundSource.PLAYERS,.35f,1.4f);
                hit(world, p, m, damage(6));
                m.knockback(.7, p.getX() - m.getX(), p.getZ() - m.getZ());
            }
        }
    }

    private void experience(ServerLevel world, ServerPlayer p) {
        double radius = 7 + lv(Upgrade.MAGNET) * 3;
        for (ExperienceOrb orb : world.getEntitiesOfClass(ExperienceOrb.class, p.getBoundingBox().inflate(radius)))
            orb.setDeltaMovement(p.position().add(0, 0.8, 0).subtract(orb.position()).normalize().scale(0.9));
        int gained=Math.max(0,p.totalExperience-lastXp);
        float rate = level<5 ? .9f : level<10 ? .8f : level<20 ? .7f : .6f;
        float earned=gained*rate*(1+lv(Upgrade.WISDOM)*.25f)+xpFraction;
        int whole=(int)earned;
        xpFraction=earned-whole;
        xp=Math.min(2*needed(),xp+whole);
        lastXp = p.totalExperience;
        // Keep one unclaimed level and at most two bars of XP. Never chain screens.
        if (xp>=needed() && pending==0 && ticks>=nextLevel) {
            xp -= needed();
            level++;
            pending++;
            deferred=false;
            nextLevel=ticks+20*Math.min(22,4+(level+1)/2);
            p.heal(Math.max(2,p.getMaxHealth()*.1f)+3*lv(Upgrade.REPAIR));

            if (level%5==0) rerolls++;
        }
    }

    private void offerCards(ServerPlayer p) {
        deferred=false;
        offer=forge==null ? Rewards.draw(random,levels,level,offer,trophies>0) : List.of(forge.runes());
        if (offer.isEmpty()) { pending=0; offer=null; trophies=0; return; }
        sound(p,trophies>0?SoundEvents.BEACON_ACTIVATE:SoundEvents.PLAYER_LEVELUP,1.2f);
        int[] data = new int[3 + offer.size() * 2];
        data[data.length-1]=forge!=null?2+forge.ordinal():trophies>0?1:0;
        data[0] = level;
        data[1] = forge==null?rerolls:0;
        for (int i = 0; i < offer.size(); i++) {
            data[2 + i * 2] = offer.get(i).ordinal();
            data[3 + i * 2] = lv(offer.get(i)) + 1;
        }
        ServerPlayNetworking.send(p, new Net.Cards(data));
    }

    public void pick(ServerPlayer p, int choice) {
        if (offer == null) return;
        if (choice==-2) {
            if (forge==null && rerolls>0) { rerolls--; offerCards(p); }
            return;
        }
        if (choice < -1 || choice>=offer.size()) return;
        boolean enchanting=forge!=null;
        if (enchanting && choice==-1) { offer=null; deferred=true; return; }
        if (choice >= 0 && choice < offer.size()) {
            Upgrade u = offer.get(choice);
            levels[u.ordinal()]++;
            if (enchanting) {
                enchanted |= forge.glintMask();
                p.displayClientMessage(Component.literal("§d"+forge.name(lv(forge))+" · "+u.name(lv(u))),true);
                sound(p,SoundEvents.ARMOR_EQUIP_NETHERITE.value(),1.2f);
                p.level().sendParticles(ParticleTypes.ENCHANT,p.getX(),p.getY()+1,p.getZ(),60,1,1,1,.4);
                forge=null;
            }
            if (u.netherite(lv(u))) forge=u;
            if (u==Upgrade.BLAST && lv(u)==1) {
                arrow=ArrowKind.BLAST;
                p.displayClientMessage(Component.literal(tr("§6Patlayıcı ok açıldı · Sağ tıkla yarıya ger, B ile değiştir","§6Explosive Arrow · Draw halfway with right click. B to switch.")),true);
            }
            sound(p,u.gear()?SoundEvents.ANVIL_USE:SoundEvents.ENCHANTMENT_TABLE_USE,1.15f);
            if (u.gear()) {
                int armor=0, toughness=0;
                int pieces=0;
                setRank=4;
                for (Upgrade a:Upgrade.values()) if (a.gear()) {
                    armor+=a.armor(lv(a));
                    toughness+=a.toughness(lv(a));
                    setRank=Math.min(setRank,lv(a));
                    if (lv(a)>0) pieces++;
                }
                modify(p,Attributes.ARMOR,"armor",armor,AttributeModifier.Operation.ADD_VALUE);
                modify(p,Attributes.ARMOR_TOUGHNESS,"toughness",setRank+toughness,AttributeModifier.Operation.ADD_VALUE);
                p.displayClientMessage(Component.literal("§b"+u.name(lv(u))+"  §f"+pieces+"/4"+
                        (setRank>0 ? "  §aSet "+setRank+tr(" · Direnç ve iyileşme"," · Resistance and healing") : "")),true);
            }
            if (u==Upgrade.BOOTS || u==Upgrade.BLINK) modify(p, Attributes.MOVEMENT_SPEED, "speed", 0.1*lv(Upgrade.BOOTS)+.12*lv(Upgrade.BLINK), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            if (u == Upgrade.HEART) { modify(p, Attributes.MAX_HEALTH, "health", 4 * lv(u), AttributeModifier.Operation.ADD_VALUE); p.heal(4); }
        }
        offer = null;
        if (!enchanting) {
            if (trophies>0) trophies--;
            else pending--;
        }

        sync(p,true);
    }

    private void modify(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
                        String name, double amount, AttributeModifier.Operation op) {
        var instance = p.getAttribute(attribute);
        instance.removeModifier(Net.id(name));
        instance.addTransientModifier(new AttributeModifier(Net.id(name), amount, op));
    }

    private void sync(ServerPlayer p, boolean active) {
        int extra = 6 + levels.length;
        int[] data = new int[extra + Net.ENEMIES + (active ? mobs.size() : 0)];
        data[extra] = Math.max(0, maceDelay() - (ticks - launch));
        data[extra + 1] = airborne ? 1 : 0;
        data[extra + 2] = lastSwing;
        data[extra + 3] = combo;
        data[extra + 4] = boss==null ? 0 : boss.getId();
        data[extra + 5] = 0;
        data[extra + 6] = rewardStatus();
        data[extra + 7] = enchanted;
        data[extra + 8] = rolled;
        data[extra + 9] = rollCooldown();
        data[extra + 10] = Math.round(rollYaw);
        data[extra + 11] = drawing<0?-1:ticks-drawing;
        data[extra + 12] = Math.max(0,bowReady-ticks);
        data[extra + 13] = arrow.ordinal();
        data[extra + 14] = courtyard ? 1:0;
        if (active) for (int i = 0; i < mobs.size(); i++) data[extra + Net.ENEMIES + i] = mobs.get(i).getId();
        data[0] = active ? 1 : 0;
        data[1] = ticks / 20;
        data[2] = kills;
        data[3] = level;
        data[4] = Math.min(xp,needed());
        data[5] = needed();
        System.arraycopy(levels, 0, data, 6, levels.length);
        ServerPlayNetworking.send(p, new Net.State(data));
    }

    public void stop(ServerPlayer p) { stop(p,true); }
    void stop(ServerPlayer p,boolean notify) {
        shots.clear();
        mobs.forEach(Entity::discard);
        bossBar.removeAllPlayers();
        if (p == null) return;
        p.getAttribute(Attributes.ARMOR_TOUGHNESS).removeModifier(Net.id("toughness"));
        p.getAttribute(Attributes.ARMOR).removeModifier(Net.id("armor"));
        p.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(Net.id("speed"));
        p.getAttribute(Attributes.MAX_HEALTH).removeModifier(Net.id("health"));
        if(courtyard) { clearXP(p); p.removeAllEffects(); }
        p.getFoodData().setFoodLevel(initialFood);
        p.getFoodData().setSaturation(initialSaturation);
        if (!notify) return;
        sync(p, false);
        p.sendSystemMessage(Component.literal(tr("Tur bitti · %d sn · %d leş · Seviye %d","Run over · %ds · %d kills · Level %d").formatted(ticks/20,kills,level)));
    }
}
