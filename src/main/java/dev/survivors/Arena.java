package dev.survivors;

import static dev.survivors.ModLanguage.tr;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.*;

public final class Arena {
    private static ServerLevel world;
    private static ServerPlayer owner;
    private static final Map<UUID,Game> games=Survivors.GAMES;
    public static boolean restricted(ServerLevel w){return w==world;}
    static boolean member(ServerPlayer p){return p==owner;}

    static void open(ServerPlayer p) {
        var server=p.level().getServer();
        if (world!=null || server.getPlayerCount()!=1 || server.isPublished() || !Game.inArena(p) || !server.isSingleplayerOwner(p.nameAndId())) return;
        world=p.level();
        owner=p;
        var rules=world.getGameRules();
        for(var rule:List.of(GameRules.SPAWN_MOBS,GameRules.SPAWN_PATROLS,GameRules.SPAWN_PHANTOMS,
                GameRules.SPAWN_WANDERING_TRADERS,GameRules.MOB_GRIEFING,GameRules.PVP,GameRules.SPAWNER_BLOCKS_WORK))
            rules.set(rule,false,server);
        rules.set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER,0,server);
        clean();
        games.put(p.getUUID(),new Game(p));
    }

    static void rejectExtraPlayer(ServerPlayer p){
        if (world!=null && p!=owner)
            p.connection.disconnect(Component.literal(tr("Kiraz Köyü tek oyunculudur.","Cherry Village is single-player only.")));
    }

    private static void clean(){
        if (world==null) return;
        // discard() mutates the level's live entity index. Finish iterating first.
        List<Entity> pendingRemoval = new ArrayList<>();
        for(Entity e:world.getAllEntities())
            if(e instanceof Mob || e instanceof ExperienceOrb || e instanceof net.minecraft.world.entity.item.ItemEntity
                    || e instanceof net.minecraft.world.entity.projectile.Projectile) pendingRemoval.add(e);
        for (Entity e : pendingRemoval) if (!e.isRemoved()) e.discard();
    }

    static void close(ServerPlayer disconnected){
        if(world==null) return;
        Game game=games.remove(owner.getUUID());
        clean();
        if(game!=null) game.stop(owner,owner!=disconnected);
        reset();
    }
    static void reset(){world=null;owner=null;}
}
