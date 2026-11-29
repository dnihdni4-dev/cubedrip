package com.cubedrip.client;

import com.cubedrip.Cosmetics;
import com.cubedrip.CubeDrip;
import com.cubedrip.Loadout;
import com.cubedrip.net.CosmeticNetworking.LoadoutC2S;
import com.google.gson.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Kliens oldali állapot: saját kinézet, mások kinézete, mentett outfitek, kedvenc táncok. */
public final class ClientCosmetics {

    public static final int OUTFIT_SLOTS = 5;
    public static final int WHEEL_SLOTS = 8;

    public record Outfit(String name, Loadout loadout) {}

    private static final Map<UUID, Loadout> OTHERS = new ConcurrentHashMap<>();
    private static Loadout mine = Loadout.EMPTY;
    private static final Outfit[] OUTFITS = new Outfit[OUTFIT_SLOTS];
    private static final List<String> FAVORITES = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cubedrip_cosmetics.json");

    // ------------------------------------------------------------ lekérdezés

    public static Loadout of(PlayerEntity player) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null && player.getUuid().equals(mc.player.getUuid())) return mine;
        return OTHERS.getOrDefault(player.getUuid(), Loadout.EMPTY);
    }

    public static Loadout mine() {
        return mine;
    }

    public static void setMine(Loadout loadout) {
        mine = loadout.sanitized();
        save();
        sendMine();
    }

    public static void sendMine() {
        if (MinecraftClient.getInstance().getNetworkHandler() != null && ClientPlayNetworking.canSend(LoadoutC2S.ID)) {
            ClientPlayNetworking.send(new LoadoutC2S(mine));
        }
    }

    public static void setOther(UUID id, Loadout loadout) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null && id.equals(mc.player.getUuid())) return; // magunkat helyben kezeljük
        OTHERS.put(id, loadout.sanitized());
    }

    public static void clearOthers() {
        OTHERS.clear();
    }

    public static Outfit outfit(int slot) {
        Outfit o = OUTFITS[slot];
        return o != null ? o : new Outfit("Kinézet " + (slot + 1), Loadout.EMPTY);
    }

    public static void saveOutfit(int slot, String name, Loadout loadout) {
        OUTFITS[slot] = new Outfit(name == null || name.isBlank() ? "Kinézet " + (slot + 1) : name, loadout);
        save();
    }

    public static void renameOutfit(int slot, String name) {
        Outfit o = outfit(slot);
        OUTFITS[slot] = new Outfit(name, o.loadout());
    }

    public static List<String> favorites() {
        return FAVORITES;
    }

    public static boolean isFavorite(String id) {
        return FAVORITES.contains(id);
    }

    /** @return false ha tele a kerék */
    public static boolean toggleFavorite(String id) {
        if (FAVORITES.remove(id)) {
            save();
            return true;
        }
        if (FAVORITES.size() >= WHEEL_SLOTS) return false;
        FAVORITES.add(id);
        save();
        return true;
    }

    // ------------------------------------------------------------ mentés / betöltés

    public static void load() {
        for (Cosmetics.Def d : Cosmetics.byCategory(Cosmetics.Category.EMOTE)) {
            if (FAVORITES.size() < WHEEL_SLOTS) FAVORITES.add(d.id());
        }
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            if (root.has("loadout")) mine = readLoadout(root.getAsJsonObject("loadout")).sanitized();
            if (root.has("outfits")) {
                JsonArray arr = root.getAsJsonArray("outfits");
                for (int i = 0; i < Math.min(arr.size(), OUTFIT_SLOTS); i++) {
                    if (arr.get(i).isJsonNull()) continue;
                    JsonObject o = arr.get(i).getAsJsonObject();
                    OUTFITS[i] = new Outfit(str(o, "name"), readLoadout(o).sanitized());
                }
            }
            if (root.has("favorites")) {
                FAVORITES.clear();
                for (JsonElement e : root.getAsJsonArray("favorites")) {
                    String id = e.getAsString();
                    if (Cosmetics.isValid(id, Cosmetics.Category.EMOTE) && !FAVORITES.contains(id)
                            && FAVORITES.size() < WHEEL_SLOTS) FAVORITES.add(id);
                }
            }
        } catch (Exception e) {
            CubeDrip.LOG.warn("Nem sikerült beolvasni a cosmetics configot", e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        root.add("loadout", writeLoadout(new JsonObject(), mine));
        JsonArray arr = new JsonArray();
        for (Outfit o : OUTFITS) {
            if (o == null) {
                arr.add(JsonNull.INSTANCE);
            } else {
                JsonObject j = writeLoadout(new JsonObject(), o.loadout());
                j.addProperty("name", o.name());
                arr.add(j);
            }
        }
        root.add("outfits", arr);
        JsonArray fav = new JsonArray();
        FAVORITES.forEach(fav::add);
        root.add("favorites", fav);
        try {
            Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            CubeDrip.LOG.warn("Nem sikerült menteni a cosmetics configot", e);
        }
    }

    private static Loadout readLoadout(JsonObject o) {
        return new Loadout(str(o, "hat"), str(o, "sword"), str(o, "back"), str(o, "aura"));
    }

    private static JsonObject writeLoadout(JsonObject o, Loadout l) {
        o.addProperty("hat", l.hat());
        o.addProperty("sword", l.sword());
        o.addProperty("back", l.back());
        o.addProperty("aura", l.aura());
        return o;
    }

    private static String str(JsonObject o, String key) {
        return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : "";
    }

    private ClientCosmetics() {}
}
