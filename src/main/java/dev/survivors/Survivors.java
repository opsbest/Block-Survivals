package dev.survivors;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class Survivors implements ModInitializer {
    static final Map<UUID, Game> GAMES = new HashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(Net.State.TYPE, Net.State.CODEC);
        PayloadTypeRegistry.playS2C().register(Net.Cards.TYPE, Net.Cards.CODEC);
        PayloadTypeRegistry.playC2S().register(Net.Pick.TYPE, Net.Pick.CODEC);

        PayloadTypeRegistry.playC2S().register(Net.Action.TYPE,Net.Action.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Net.Action.TYPE,(action,ctx)->ctx.server().execute(()->{
            ServerPlayer p=ctx.player();
            if (!Float.isFinite(action.value()) || !p.isAlive()) return;
            Game game=GAMES.get(p.getUUID());
            if (action.kind()==Net.Action.START) {
                if (game==null) Arena.open(p);
            } else if (game!=null) game.action(p,action);
        }));

        PayloadTypeRegistry.playC2S().register(Net.Attack.TYPE, Net.Attack.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Net.Attack.TYPE, (payload, context) -> context.server().execute(() -> {
            Game game = GAMES.get(context.player().getUUID());
            if (game == null) return;
            if (payload.leap()) game.leap(context.player());
            else game.attack(context.player(), payload.yaw());
        }));

        ServerPlayNetworking.registerGlobalReceiver(Net.Pick.TYPE, (payload, context) -> context.server().execute(() -> {
            Game game = GAMES.get(context.player().getUUID());
            if (game != null) game.pick(context.player(), payload.choice());
        }));

        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            Game game = GAMES.get(entity.getUUID());
            return game == null || !(entity instanceof ServerPlayer p) || !game.blockHit(p,source);
        });
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DEATH.register((entity,source,amount)->{
            Game game=GAMES.get(entity.getUUID());
            return game==null || !(entity instanceof ServerPlayer p) || !game.revive(p);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register(
            Commands.literal("survivors")
                .then(Commands.literal("start").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    var server=p.level().getServer();
                    if (!server.isSingleplayerOwner(p.nameAndId()) || server.isPublished()
                            || server.getPlayerCount()!=1 || Arena.member(p) || Arena.restricted(p.level())) return 0;
                    if (Game.inArena(p)) { Arena.open(p); return 1; }
                    end(p.getUUID(), p);
                    GAMES.put(p.getUUID(), new Game(p));
                    return 1;
                }))
                .then(Commands.literal("stop").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    end(p.getUUID(), p);
                    return 1;
                }))));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (Game game : List.copyOf(GAMES.values())) {
                ServerPlayer p = server.getPlayerList().getPlayer(game.owner());
                if (p==null || !GAMES.containsKey(game.owner())) continue;
                if (!p.isDeadOrDying()) game.tick(p);
                if (p.isDeadOrDying()) end(game.owner(), p);
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->Arena.rejectExtraPlayer(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> server.execute(() -> {
            if (Arena.member(handler.player)) { Arena.close(handler.player); return; }
            Game game=GAMES.remove(handler.player.getUUID());
            if (game!=null) game.stop(handler.player,false);
        }));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> { GAMES.clear(); Arena.reset(); });
    }

    public static boolean playing(ServerPlayer player) { return GAMES.containsKey(player.getUUID()); }

    private static void end(UUID id, ServerPlayer p) {
        if (p!=null && Arena.member(p)) { Arena.close(null); return; }
        Game game = GAMES.remove(id);
        if (game != null) game.stop(p);
    }
}
