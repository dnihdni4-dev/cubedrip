package com.cubedrip.net;

import com.cubedrip.CubeDrip;
import com.cubedrip.Loadout;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

import java.util.UUID;

public final class CosmeticNetworking {

    /** Kliens -> szerver: ezt viselem. */
    public record LoadoutC2S(Loadout loadout) implements CustomPayload {
        public static final Id<LoadoutC2S> ID = new Id<>(CubeDrip.id("loadout_c2s"));
        public static final PacketCodec<ByteBuf, LoadoutC2S> CODEC =
                Loadout.PACKET_CODEC.xmap(LoadoutC2S::new, LoadoutC2S::loadout);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    /** Szerver -> kliens: X játékos ezt viseli. */
    public record LoadoutS2C(UUID player, Loadout loadout) implements CustomPayload {
        public static final Id<LoadoutS2C> ID = new Id<>(CubeDrip.id("loadout_s2c"));
        public static final PacketCodec<ByteBuf, LoadoutS2C> CODEC = PacketCodec.tuple(
                Uuids.PACKET_CODEC, LoadoutS2C::player,
                Loadout.PACKET_CODEC, LoadoutS2C::loadout,
                LoadoutS2C::new);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    /** Kliens -> szerver: táncot indítok ("" = megállok). */
    public record EmoteC2S(String emote) implements CustomPayload {
        public static final Id<EmoteC2S> ID = new Id<>(CubeDrip.id("emote_c2s"));
        public static final PacketCodec<ByteBuf, EmoteC2S> CODEC =
                PacketCodecs.STRING.xmap(EmoteC2S::new, EmoteC2S::emote);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    /** Szerver -> kliens: X játékos táncot indított / megállt. */
    public record EmoteS2C(UUID player, String emote) implements CustomPayload {
        public static final Id<EmoteS2C> ID = new Id<>(CubeDrip.id("emote_s2c"));
        public static final PacketCodec<ByteBuf, EmoteS2C> CODEC = PacketCodec.tuple(
                Uuids.PACKET_CODEC, EmoteS2C::player,
                PacketCodecs.STRING, EmoteS2C::emote,
                EmoteS2C::new);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(LoadoutC2S.ID, LoadoutC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(EmoteC2S.ID, EmoteC2S.CODEC);
        PayloadTypeRegistry.playS2C().register(LoadoutS2C.ID, LoadoutS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(EmoteS2C.ID, EmoteS2C.CODEC);
    }

    private CosmeticNetworking() {}
}
