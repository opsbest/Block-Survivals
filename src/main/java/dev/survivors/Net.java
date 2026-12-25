package dev.survivors;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class Net {
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath("survivors", path); }

    /** active, seconds, kills, level, xp, needed, upgrade levels, cooldown, airborne, swing tick, combo, boss ID, reserved, reward status, enchanted equipment mask, roll stamp/cooldown/yaw, draw ticks, bow cooldown, arrow type, arena, then enemy IDs */
    public record State(int[] data) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(id("state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC =
            StreamCodec.of((b, p) -> b.writeVarIntArray(p.data), b -> new State(b.readVarIntArray()));
        public Type<State> type() { return TYPE; }
    }

    /** level, rerolls, then pairs of (upgrade index, next level), then 0 = level, 1 = boss, 2 + item ID = forge */
    public record Cards(int[] data) implements CustomPacketPayload {
        public static final Type<Cards> TYPE = new Type<>(id("cards"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Cards> CODEC =
            StreamCodec.of((b, p) -> b.writeVarIntArray(p.data), b -> new Cards(b.readVarIntArray()));
        public Type<Cards> type() { return TYPE; }
    }

    public static final int ENEMIES=15;
    public record Action(int kind,float value) implements CustomPacketPayload {
        public static final int START=0,ROLL=1,DRAW=2,FIRE=3,CANCEL=4,CYCLE=5,CLAIM=6;
        public static final Type<Action> TYPE=new Type<>(id("action"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Action> CODEC=
            StreamCodec.of((b,p)->b.writeByte(p.kind).writeFloat(p.value),b->new Action(b.readUnsignedByte(),b.readFloat()));
        public Type<Action> type() { return TYPE; }
    }

    /** left click: direction the player is aiming at */
    public record Attack(float yaw, boolean leap) implements CustomPacketPayload {
        public static final Type<Attack> TYPE = new Type<>(id("attack"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Attack> CODEC =
            StreamCodec.of((b, p) -> b.writeFloat(p.yaw).writeBoolean(p.leap), b -> new Attack(b.readFloat(), b.readBoolean()));
        public Type<Attack> type() { return TYPE; }
    }

    /** 0..2 = card, -1 = skip, -2 = reroll */
    public record Pick(int choice) implements CustomPacketPayload {
        public static final Type<Pick> TYPE = new Type<>(id("pick"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Pick> CODEC =
            StreamCodec.of((b, p) -> b.writeInt(p.choice), b -> new Pick(b.readInt()));
        public Type<Pick> type() { return TYPE; }
    }
}
