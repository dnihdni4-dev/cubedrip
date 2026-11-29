package com.cubedrip.net;

import com.cubedrip.Cosmetics;
import com.cubedrip.Loadout;
import com.cubedrip.SocialProfile;
import com.cubedrip.net.CosmeticNetworking.*;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A szerver csak "postás": ellenőrzi, eltárolja és továbbküldi, ki mit visel, mit táncol
 * és milyen névjegyet kapcsolt össze. A kliens a saját configjában ment, belépéskor elküldi.
 */
public final class ServerHandler {

    private static final Map<UUID, Loadout> LOADOUTS = new ConcurrentHashMap<>();
    private static final Map<UUID, SocialProfile> PROFILES = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_EMOTE = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_PROFILE = new ConcurrentHashMap<>();

    public static void init() {
        ServerPlayNetworking.registerGlobalReceiver(LoadoutC2S.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            Loadout clean = payload.loadout().sanitized();
            LOADOUTS.put(player.getUuid(), clean);
            LoadoutS2C out = new LoadoutS2C(player.getUuid(), clean);
            for (ServerPlayerEntity other : PlayerLookup.all(player.getServer())) {
                ServerPlayNetworking.send(other, out);
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(ProfileC2S.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            long now = player.getServer().getTicks();
            Long last = LAST_PROFILE.get(player.getUuid());
            if (last != null && now - last < 10) return; // max 2 / mp
            LAST_PROFILE.put(player.getUuid(), now);
            SocialProfile clean = payload.profile().sanitized();
            PROFILES.put(player.getUuid(), clean);
            ProfileS2C out = new ProfileS2C(player.getUuid(), clean);
            for (ServerPlayerEntity other : PlayerLookup.all(player.getServer())) {
                ServerPlayNetworking.send(other, out);
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(EmoteC2S.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            String emote = payload.emote();
            if (!emote.isEmpty() && !Cosmetics.isValid(emote, Cosmetics.Category.EMOTE)) return;
            long now = player.getServer().getTicks();
            Long last = LAST_EMOTE.get(player.getUuid());
            if (!emote.isEmpty() && last != null && now - last < 5) return;
            if (!emote.isEmpty()) LAST_EMOTE.put(player.getUuid(), now);

            EmoteS2C out = new EmoteS2C(player.getUuid(), emote);
            for (ServerPlayerEntity other : PlayerLookup.tracking(player)) {
                if (other != player) ServerPlayNetworking.send(other, out);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity joined = handler.player;
            for (Map.Entry<UUID, Loadout> e : LOADOUTS.entrySet()) {
                if (!e.getKey().equals(joined.getUuid())) {
                    ServerPlayNetworking.send(joined, new LoadoutS2C(e.getKey(), e.getValue()));
                }
            }
            for (Map.Entry<UUID, SocialProfile> e : PROFILES.entrySet()) {
                if (!e.getKey().equals(joined.getUuid())) {
                    ServerPlayNetworking.send(joined, new ProfileS2C(e.getKey(), e.getValue()));
                }
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.player.getUuid();
            LOADOUTS.remove(id);
            PROFILES.remove(id);
            LAST_EMOTE.remove(id);
            LAST_PROFILE.remove(id);
        });
    }

    private ServerHandler() {}
}
