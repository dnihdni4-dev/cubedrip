package com.cubedrip;

import java.util.*;

/**
 * Közös (szerver + kliens) lista az összes kozmetikumról.
 * Új tárgy hozzáadása: ide egy sor + a kliens oldali modell / textúra / animáció.
 */
public final class Cosmetics {

    public enum Category { HAT, CLOTHING, BACK, AURA, EMOTE }

    public enum Rarity {
        COMMON("Gyakori", 0xFFB0B0B0),
        RARE("Ritka", 0xFF55AAFF),
        EPIC("Epikus", 0xFFC77DFF),
        LEGENDARY("Legendás", 0xFFFFAA00),
        HOLIDAY("Karácsonyi", 0xFFFF5555),
        FEMBOY("Femboy", 0xFFFF7EC8);

        public final String label;
        public final int color;

        Rarity(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    public record Def(String id, Category category, String name, String desc, Rarity rarity) {}

    private static final Map<String, Def> BY_ID = new LinkedHashMap<>();
    private static final Map<Category, List<Def>> BY_CAT = new EnumMap<>(Category.class);

    static {
        // ---- Fejfedők (3D kockás modellek) ----
        add("santa_hat", Category.HAT, "Karácsonyi sapka", "Ho-ho-ho! Lelógó csúcs, puha pomponnal.", Rarity.HOLIDAY);
        add("xmas_tree_hat", Category.HAT, "Karácsonyfa sapka", "Világító díszek és arany csillag a tetején.", Rarity.HOLIDAY);
        add("reindeer_antlers", Category.HAT, "Rénszarvas agancs", "Agancs + világító piros orr, mint Rudolfnak.", Rarity.HOLIDAY);
        add("beanie", Category.HAT, "Téli bojtos sapka", "Kötött csíkos sapka bojttal.", Rarity.COMMON);
        add("top_hat", Category.HAT, "Cilinder", "Elegáns fekete cilinder piros szalaggal.", Rarity.RARE);
        add("crown", Category.HAT, "Királyi korona", "Arany korona drágakövekkel.", Rarity.LEGENDARY);
        add("party_hat", Category.HAT, "Parti kalap", "Színes csíkos bulis süveg.", Rarity.COMMON);
        add("wizard_hat", Category.HAT, "Varázslósüveg", "Hajlott csúcs, csillogó csillagokkal.", Rarity.EPIC);
        add("viking_helmet", Category.HAT, "Viking sisak", "Fém sisak hatalmas szarvakkal.", Rarity.EPIC);
        add("cowboy_hat", Category.HAT, "Cowboy kalap", "Felhajtott karimás vadnyugati kalap.", Rarity.RARE);
        add("chef_hat", Category.HAT, "Szakácssapka", "Magas, puffos fehér séfsapka.", Rarity.COMMON);
        add("propeller_cap", Category.HAT, "Propelleres sapka", "A propeller tényleg pörög!", Rarity.RARE);
        add("halo", Category.HAT, "Glória", "Lebegő, világító arany gyűrű.", Rarity.LEGENDARY);
        add("cat_ears", Category.HAT, "Cicafül", "Fekete cicafülek rózsaszín belsővel.", Rarity.COMMON);
        add("headphones", Category.HAT, "Gamer fejhallgató", "Párnázott fülek, mikrofon, villogó LED.", Rarity.RARE);
        add("elf_hat", Category.HAT, "Manósapka", "Hosszú, lengő csúcs csilingelő csengővel.", Rarity.HOLIDAY);
        add("bunny_ears", Category.HAT, "Nyuszifül", "Puha, lelógó fülek, minden lépésre ugrálnak.", Rarity.RARE);
        add("frog_hat", Category.HAT, "Békasapka", "Kerek szemű, mosolygós béka a fejeden.", Rarity.EPIC);

        add("cat_headphones", Category.HAT, "Cicafüles fejhallgató", "Pink-fehér fejhallgató világító cicafülekkel.", Rarity.FEMBOY);
        add("hair_bow", Category.HAT, "Nagy masni", "Óriási pink masni lengő szalagokkal.", Rarity.FEMBOY);

        // ---- Ruházat (Femboy kollekció) ----
        add("femboy_pink", Category.CLOTHING, "Femboy szett - pink", "Rakott szoknya, csíkos térdzokni és szíves choker.", Rarity.FEMBOY);
        add("femboy_black", Category.CLOTHING, "Femboy szett - fekete", "Fekete szoknya, fekete-fehér térdzokni, choker.", Rarity.FEMBOY);
        add("thigh_socks", Category.CLOTHING, "Csíkos térdzokni", "Pink-fehér csíkos térdzokni kis masnival.", Rarity.FEMBOY);
        add("pleated_skirt", Category.CLOTHING, "Rakott szoknya", "Pink szoknya, ami minden lépésnél lebben.", Rarity.FEMBOY);
        add("choker", Category.CLOTHING, "Szíves choker", "Fekete choker világító szív medállal.", Rarity.FEMBOY);
        add("cat_hoodie", Category.CLOTHING, "Cicás kapucnis pulcsi", "Pink pulcsi cicafüles kapucnival és kenguruzsebbel.", Rarity.FEMBOY);

        // ---- Hát-kiegészítők ----
        add("backpack", Category.BACK, "Kalandor hátizsák", "Bőr hátizsák hálózsákkal, kulacccsal és lengő kulcstartóval.", Rarity.COMMON);
        add("angel_wings", Category.BACK, "Angyalszárnyak", "Háromsoros tollazat, lassan csapkodó szárnyak.", Rarity.LEGENDARY);
        add("dragon_wings", Category.BACK, "Sárkányszárnyak", "Bőrszárnyak csontos vázzal.", Rarity.EPIC);
        add("santa_sack", Category.BACK, "Ajándékos zsák", "Dagadó zsák masnis ajándékokkal - a Mikulás kölcsönadta.", Rarity.HOLIDAY);
        add("jetpack", Category.BACK, "Jetpack", "Nyomásmérők, tömlők és lobogó láng a fúvókákon.", Rarity.EPIC);
        add("royal_cape", Category.BACK, "Királyi palást", "Háromrészes, lobogó bársony palást hermelin gallérral.", Rarity.LEGENDARY);
        add("teddy_pack", Category.BACK, "Macis hátizsák", "Plüssmaci, ami a hátadon kapaszkodik.", Rarity.RARE);
        add("guitar", Category.BACK, "Gitár", "Akusztikus gitár szíjon - rocksztár mód.", Rarity.EPIC);

        // ---- Aurák (részecskék) ----
        add("snowfall", Category.AURA, "Hóesés", "Saját kis hófelhő a fejed felett.", Rarity.HOLIDAY);
        add("hearts", Category.AURA, "Szívek", "Szerelmes szívek szállnak körülötted.", Rarity.COMMON);
        add("flame_ring", Category.AURA, "Lánggyűrű", "Körbeforgó lángok a lábad körül.", Rarity.EPIC);
        add("enchanted", Category.AURA, "Varázsrúnák", "Varázsasztal-rúnák keringenek.", Rarity.RARE);
        add("music", Category.AURA, "Zene", "Hangjegyek pattognak a fejed felett.", Rarity.COMMON);
        add("cherry", Category.AURA, "Cseresznyevirág", "Lassan hulló rózsaszín szirmok.", Rarity.RARE);
        add("soul_fire", Category.AURA, "Lélektűz", "Kék lélekláng emelkedik a lábadtól.", Rarity.EPIC);
        add("stardust", Category.AURA, "Csillagpor", "Keringő csillagfény.", Rarity.LEGENDARY);
        add("totem", Category.AURA, "Totem", "Színes totem-szikrák.", Rarity.LEGENDARY);

        // ---- Táncok / emote-ok ----
        add("wave", Category.EMOTE, "Integetés", "Egy barátságos szia!", Rarity.COMMON);
        add("dab", Category.EMOTE, "Dab", "Klasszikus dab.", Rarity.COMMON);
        add("floss", Category.EMOTE, "Floss", "Csípő ide, karok oda. Ismétlődik.", Rarity.EPIC);
        add("disco", Category.EMOTE, "Diszkó láz", "Fel-le mutogatós 70-es évek tánc.", Rarity.RARE);
        add("robot", Category.EMOTE, "Robot", "Szaggatott, gépies mozdulatok.", Rarity.RARE);
        add("victory", Category.EMOTE, "Győzelem", "Ugrás, karok az égbe!", Rarity.COMMON);
        add("clap", Category.EMOTE, "Tapsolás", "Ritmikus taps.", Rarity.COMMON);
        add("spin", Category.EMOTE, "Pörgés", "Kitárt karokkal dupla pörgés.", Rarity.RARE);
        add("sit", Category.EMOTE, "Leülés", "Leülsz a földre és pihensz.", Rarity.COMMON);
        add("chicken", Category.EMOTE, "Csirketánc", "Szárnycsapkodás és guggolás.", Rarity.EPIC);
        add("facepalm", Category.EMOTE, "Facepalm", "Amikor valaki lávába ugrik a gyémántokkal...", Rarity.COMMON);
        add("heart_hands", Category.EMOTE, "Szívecske", "Szívet formálsz a kezeddel a fejed felett.", Rarity.FEMBOY);
        add("xmas_shuffle", Category.EMOTE, "Karácsonyi shuffle", "Ünnepi szökdelés jobbra-balra.", Rarity.HOLIDAY);
    }

    private static void add(String id, Category cat, String name, String desc, Rarity rarity) {
        Def def = new Def(id, cat, name, desc, rarity);
        BY_ID.put(id, def);
        BY_CAT.computeIfAbsent(cat, c -> new ArrayList<>()).add(def);
    }

    public static Def get(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static Collection<Def> all() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public static List<Def> byCategory(Category cat) {
        return Collections.unmodifiableList(BY_CAT.getOrDefault(cat, List.of()));
    }

    /** "" = semmi; különben létező és a megfelelő kategóriájú id kell. */
    public static boolean isValid(String id, Category cat) {
        if (id == null) return false;
        if (id.isEmpty()) return cat != Category.EMOTE;
        Def d = BY_ID.get(id);
        return d != null && d.category() == cat;
    }

    private Cosmetics() {}
}
