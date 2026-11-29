package com.cubedrip.client;

import com.cubedrip.Cosmetics;
import com.cubedrip.CubeDrip;
import com.cubedrip.Loadout;
import com.cubedrip.SocialProfile;
import com.cubedrip.net.CosmeticNetworking.LoadoutC2S;
import com.cubedrip.net.CosmeticNetworking.ProfileC2S;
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

/** Kliens oldali állapot: saját kinézet + névjegy, másoké, mentett outfitek, kedvenc táncok. */
public final class ClientCosmetics {

    public static final int OUTFIT_SLOTS = 6;
    public static final int WHEEL_SLOTS = 8;

    public record Outfit(String name, Loadout loadout) {}

    private static final Map<UUID, Loadout> OTHERS = new ConcurrentHashMap<>();
    private static final Map<UUID, SocialProfile> PROFILES = new ConcurrentHashMap<>();
    private static Loadout mine = Loadout.EMPTY;
    private static SocialProfile myProfile = SocialProfile.EMPTY;
    /** Menüben "próbafülke": rámutatva ideiglenesen ezt mutatja rajtad. */
    private static Loadout preview = null;
    private static final Outfit[] OUTFITS = new Outfit[OUTFIT_SLOTS];
    private static final List<String> FAVORITES = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cubedrip_cosmetics.json");

    // ------------------------------------------------------------ kinézet

    private static boolean isMe(UUID id) {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.player != null && id.equals(mc.player.getUuid());
    }

    public static Loadout of(PlayerEntity player) {
        if (isMe(player.getUuid())) return preview != null ? preview : mine;
        return OTHERS.getOrDefault(player.getUuid(), Loadout.EMPTY);
    }

    public static Loadout loadoutOf(UUID id) {
        if (isMe(id)) return preview != null ? preview : mine;
        return OTHERS.getOrDefault(id, Loadout.EMPTY);
    }

    public static Loadout mine() {
        return mine;
    }

    public static void setPreview(Loadout l) {
        preview = l;
    }

    public static void setMine(Loadout loadout) {
        mine = loadout.sanitized();
        save();
        sendMine();
    }

    public static void sendMine() {
        if (MinecraftClient.getInstance().getNetworkHandler() == null) return;
        if (ClientPlayNetworking.canSend(LoadoutC2S.ID)) ClientPlayNetworking.send(new LoadoutC2S(mine));
        if (ClientPlayNetworking.canSend(ProfileC2S.ID)) ClientPlayNetworking.send(new ProfileC2S(myProfile));
    }

    public static void setOther(UUID id, Loadout loadout) {
        if (isMe(id)) return;
        OTHERS.put(id, loadout.sanitized());
    }

    // ------------------------------------------------------------ névjegy

    public static SocialProfile profileOf(UUID id) {
        if (isMe(id)) return myProfile;
        return PROFILES.getOrDefault(id, SocialProfile.EMPTY);
    }

    public static SocialProfile myProfile() {
        return myProfile;
    }

    public static void setMyProfile(SocialProfile p) {
        myProfile = p.sanitized();
        save();
        if (MinecraftClient.getInstance().getNetworkHandler() != null && ClientPlayNetworking.canSend(ProfileC2S.ID)) {
            ClientPlayNetworking.send(new ProfileC2S(myProfile));
        }
    }

    public static void setOtherProfile(UUID id, SocialProfile p) {
        if (isMe(id)) return;
        PROFILES.put(id, p.sanitized());
    }

    public static void clearOthers() {
        OTHERS.clear();
        PROFILES.clear();
    }

    // ------------------------------------------------------------ outfitek / kedvencek

    public static Outfit outfit(int slot) {
        Outfit o = OUTFITS[slot];
        return o != null ? o : new Outfit("Kinézet " + (slot + 1), Loadout.EMPTY);
    }

    public static boolean outfitEmpty(int slot) {
        return OUTFITS[slot] == null;
    }

    public static void saveOutfit(int slot, String name, Loadout loadout) {
        OUTFITS[slot] = new Outfit(name == null || name.isBlank() ? "Kinézet " + (slot + 1) : name, loadout);
        save();
    }

    public static void renameOutfit(int slot, String name) {
        Outfit o = outfit(slot);
        OUTFITS[slot] = new Outfit(name, o.loadout());
    }

    public static void deleteOutfit(int slot) {
        OUTFITS[slot] = null;
        save();
    }

    public static List<String> favorites() {
        return FAVORITES;
    }

    public static boolean isFavorite(String id) {
        return FAVORITES.contains(id);
    }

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
            if (root.has("profile")) {
                JsonObject p = root.getAsJsonObject("profile");
                SocialProfile.Platform pl;
                try {
                    pl = SocialProfile.Platform.valueOf(str(p, "platform"));
                } catch (IllegalArgumentException ex) {
                    pl = SocialProfile.Platform.NONE;
                }
                myProfile = new SocialProfile(pl, str(p, "displayName"), str(p, "username"), str(p, "bio"),
                        str(p, "link"), str(p, "tag1"), str(p, "tag2"), num(p, "status", 0),
                        num(p, "banner", SocialProfile.EMPTY.banner()), num(p, "tag1Color", SocialProfile.EMPTY.tag1Color()),
                        num(p, "tag2Color", SocialProfile.EMPTY.tag2Color()),
                        p.has("premium") && p.get("premium").getAsBoolean()).sanitized();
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

        SocialProfile p = myProfile;
        JsonObject pj = new JsonObject();
        pj.addProperty("platform", p.platform().name());
        pj.addProperty("displayName", p.displayName());
        pj.addProperty("username", p.username());
        pj.addProperty("bio", p.bio());
        pj.addProperty("link", p.link());
        pj.addProperty("tag1", p.tag1());
        pj.addProperty("tag2", p.tag2());
        pj.addProperty("status", p.status());
        pj.addProperty("banner", p.banner());
        pj.addProperty("tag1Color", p.tag1Color());
        pj.addProperty("tag2Color", p.tag2Color());
        pj.addProperty("premium", p.premium());
        root.add("profile", pj);
        try {
            Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            CubeDrip.LOG.warn("Nem sikerült menteni a cosmetics configot", e);
        }
    }

    private static Loadout readLoadout(JsonObject o) {
        return new Loadout(str(o, "hat"), str(o, "back"), str(o, "aura"), str(o, "clothes"));
    }

    private static JsonObject writeLoadout(JsonObject o, Loadout l) {
        o.addProperty("hat", l.hat());
        o.addProperty("back", l.back());
        o.addProperty("aura", l.aura());
        o.addProperty("clothes", l.clothes());
        return o;
    }

    private static String str(JsonObject o, String key) {
        return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : "";
    }

    private static int num(JsonObject o, String key, int def) {
        try {
            return o.has(key) ? o.get(key).getAsInt() : def;
        } catch (Exception e) {
            return def;
        }
    }

    private ClientCosmetics() {}
}
