package com.cubedrip.client.render;

import java.util.HashMap;
import java.util.Map;

/**
 * Az összes 3D kockás modell. Fejfedők: fej-térben (fej: x -4..4, y -8..0, z -4..4, előre = -Z).
 * Hát-kiegészítők: test-térben (test: x -4..4, y 0..12, z -2..2, hát = +Z).
 */
public final class CosmeticModels {

    private static final Map<String, VoxelModel> MODELS = new HashMap<>();

    public static VoxelModel get(String id) {
        return MODELS.get(id);
    }

    // szín segéd
    private static final int WHITE = 0xFFF4F4F4, RED = 0xFFD42A2A, DARK_RED = 0xFFA81C1C,
            GOLD = 0xFFF5C542, DARK_GOLD = 0xFFD39B1F, BLACK = 0xFF1E1E24, GREEN = 0xFF1F7A3A,
            BROWN = 0xFF7A4E24;

    static {
        // ================================================================= FEJFEDŐK
        MODELS.put("santa_hat", new VoxelModel()
                .box(-4.6f, -9.4f, -4.6f, 4.6f, -7.4f, 4.6f, WHITE)          // szőrme karima
                .box(-4.1f, -11.4f, -4.1f, 4.1f, -9.4f, 4.1f, RED)
                .box(-3.3f, -13.1f, -3.0f, 3.3f, -11.4f, 3.7f, RED)
                .box(-2.5f, -14.6f, -1.6f, 2.5f, -13.1f, 4.0f, DARK_RED)
                .part(0, -14.6f, 3.2f, (t, l, o) -> {                        // lelógó csúcs, enyhén leng
                    o[0] = (float) Math.sin(t * 0.08f) * 4f + l * 25f;
                })
                .box(-1.7f, -15.8f, 1.0f, 1.7f, -14.6f, 5.0f, RED)
                .box(-1.2f, -15.6f, 5.0f, 1.2f, -13.4f, 6.8f, DARK_RED)
                .box(-1.6f, -13.6f, 6.0f, 1.6f, -10.4f, 9.2f, WHITE));      // pompon

        VoxelModel tree = new VoxelModel()
                .box(-4.5f, -9.0f, -4.5f, 4.5f, -7.6f, 4.5f, 0xFF7B4A22)     // törzs/talp
                .box(-4.2f, -11.0f, -4.2f, 4.2f, -9.0f, 4.2f, GREEN)
                .box(-3.3f, -13.0f, -3.3f, 3.3f, -11.0f, 3.3f, 0xFF248A43)
                .box(-2.4f, -15.0f, -2.4f, 2.4f, -13.0f, 2.4f, GREEN)
                .box(-1.4f, -17.0f, -1.4f, 1.4f, -15.0f, 1.4f, 0xFF248A43)
                // díszek (világítanak)
                .glow(-4.6f, -10.4f, -3.0f, -4.0f, -9.6f, -2.2f, 0xFFFF3B3B)
                .glow(3.0f, -10.6f, -4.6f, 3.8f, -9.8f, -4.0f, 0xFF4FA3FF)
                .glow(4.0f, -10.4f, 1.6f, 4.6f, -9.6f, 2.4f, 0xFFFFD84A)
                .glow(-1.0f, -12.4f, -3.7f, -0.2f, -11.6f, -3.1f, 0xFFFFD84A)
                .glow(-3.7f, -12.6f, 1.0f, -3.1f, -11.8f, 1.8f, 0xFF4FA3FF)
                .glow(1.2f, -14.4f, -2.8f, 2.0f, -13.6f, -2.2f, 0xFFFF3B3B)
                .glow(-0.4f, -11.2f, 3.6f, 0.4f, -10.4f, 4.4f, 0xFFFF3B3B);
        tree.part(0, -18.0f, 0, (t, l, o) -> {                               // forgó csillag
            o[1] = t * 3f;
            o[4] = (float) Math.sin(t * 0.1f) * 0.3f;
        })
                .glow(-1.4f, -18.6f, -0.4f, 1.4f, -17.4f, 0.4f, GOLD)
                .glow(-0.6f, -19.6f, -0.4f, 0.6f, -16.8f, 0.4f, GOLD)
                .glow(-0.4f, -18.4f, -1.0f, 0.4f, -17.6f, 1.0f, 0xFFFFF3A0);
        MODELS.put("xmas_tree_hat", tree);

        MODELS.put("reindeer_antlers", new VoxelModel()
                .mirror(-3.6f, -10.0f, -0.5f, -2.4f, -8.0f, 0.5f, 0xFF6B4423)
                .mirror(-5.0f, -12.0f, -0.5f, -3.0f, -10.0f, 0.5f, 0xFF7A5030)
                .mirror(-6.2f, -14.4f, -0.5f, -5.0f, -11.4f, 0.5f, 0xFF6B4423)
                .mirror(-4.2f, -14.0f, -0.5f, -3.2f, -12.0f, 0.5f, 0xFF7A5030)
                .mirror(-7.8f, -13.2f, -0.5f, -6.2f, -12.2f, 0.5f, 0xFF7A5030)
                .mirror(-6.0f, -15.4f, -0.5f, -5.2f, -14.4f, 0.5f, 0xFF8A6040)
                .glow(-1.0f, -3.4f, -5.0f, 1.0f, -1.6f, -4.1f, 0xFFFF2424));    // Rudolf orr

        MODELS.put("beanie", new VoxelModel()
                .box(-4.6f, -9.4f, -4.6f, 4.6f, -6.8f, 4.6f, 0xFFE8E0D0)
                .box(-4.3f, -10.8f, -4.3f, 4.3f, -9.4f, 4.3f, 0xFFCC3333)
                .box(-3.6f, -11.8f, -3.6f, 3.6f, -10.8f, 3.6f, 0xFF2E8B57)
                .box(-2.6f, -12.4f, -2.6f, 2.6f, -11.8f, 2.6f, 0xFFCC3333)
                .box(-1.5f, -14.4f, -1.5f, 1.5f, -12.4f, 1.5f, WHITE));

        MODELS.put("top_hat", new VoxelModel()
                .box(-6.5f, -9.0f, -6.5f, 6.5f, -8.2f, 6.5f, BLACK)
                .box(-3.8f, -10.8f, -3.8f, 3.8f, -9.0f, 3.8f, 0xFFB3202A)
                .box(-3.7f, -17.0f, -3.7f, 3.7f, -10.8f, 3.7f, 0xFF26262E)
                .box(-3.8f, -17.2f, -3.8f, 3.8f, -16.6f, 3.8f, 0xFF30303A));

        VoxelModel crown = new VoxelModel()
                .box(-4.0f, -10.4f, -4.0f, 4.0f, -9.4f, 4.0f, 0xFF9B1B30)       // bársony
                .box(-4.7f, -10.0f, -4.7f, 4.7f, -8.0f, 4.7f, GOLD);
        float[] pos = {-3.7f, 0f, 3.7f};
        for (float p : pos) {
            float h = p == 0 ? 3.2f : 2.4f;
            crown.box(p - 0.7f, -10f - h, -4.7f, p + 0.7f, -10f, -3.9f, DARK_GOLD)   // eleje
                    .box(p - 0.7f, -10f - h, 3.9f, p + 0.7f, -10f, 4.7f, DARK_GOLD)   // hátulja
                    .box(-4.7f, -10f - h, p - 0.7f, -3.9f, -10f, p + 0.7f, DARK_GOLD) // bal
                    .box(3.9f, -10f - h, p - 0.7f, 4.7f, -10f, p + 0.7f, DARK_GOLD);  // jobb
        }
        crown.glow(-0.8f, -9.6f, -5.0f, 0.8f, -8.4f, -4.6f, 0xFFE0115F)
                .glow(-3.2f, -9.4f, -4.9f, -2.2f, -8.6f, -4.6f, 0xFF1E88E5)
                .glow(2.2f, -9.4f, -4.9f, 3.2f, -8.6f, -4.6f, 0xFF43A047)
                .glow(-0.6f, -13.6f, -4.9f, 0.6f, -12.4f, -4.5f, 0xFFE0115F);
        MODELS.put("crown", crown);

        VoxelModel party = new VoxelModel();
        party.part(0, -8f, 0, (t, l, o) -> o[2] = 8f)
                .box(-3.6f, -10.0f, -3.6f, 3.6f, -8.2f, 3.6f, 0xFFFF5FA2)
                .box(-2.8f, -11.8f, -2.8f, 2.8f, -10.0f, 2.8f, 0xFFFFD23F)
                .box(-2.0f, -13.6f, -2.0f, 2.0f, -11.8f, 2.0f, 0xFF3FD0FF)
                .box(-1.2f, -15.2f, -1.2f, 1.2f, -13.6f, 1.2f, 0xFFFF5FA2)
                .box(-0.6f, -16.4f, -0.6f, 0.6f, -15.2f, 0.6f, 0xFFFFD23F)
                .glow(-1.0f, -17.8f, -1.0f, 1.0f, -16.2f, 1.0f, 0xFFFFFFFF);
        MODELS.put("party_hat", party);

        VoxelModel wizard = new VoxelModel()
                .box(-7.0f, -9.0f, -7.0f, 7.0f, -8.2f, 7.0f, 0xFF3E2475)
                .box(-4.0f, -11.4f, -4.0f, 4.0f, -9.0f, 4.0f, 0xFF4B2C8A)
                .box(-4.1f, -10.0f, -4.1f, 4.1f, -9.2f, 4.1f, GOLD)
                .box(-3.2f, -13.8f, -2.9f, 3.2f, -11.4f, 3.3f, 0xFF4B2C8A)
                .box(-2.4f, -16.0f, -1.6f, 2.4f, -13.8f, 3.0f, 0xFF55339A);
        wizard.part(0, -16f, 1.2f, (t, l, o) -> o[0] = -12f - (float) Math.sin(t * 0.07f) * 4f - l * 15f)
                .box(-1.6f, -18.4f, -0.4f, 1.6f, -16.0f, 2.8f, 0xFF4B2C8A)
                .box(-1.0f, -20.2f, 0.2f, 1.0f, -18.4f, 2.2f, 0xFF55339A)
                .glow(-0.5f, -21.0f, 0.7f, 0.5f, -20.2f, 1.7f, 0xFFFFE680);
        wizard.part(0, 0, 0, null)
                .glow(-2.0f, -12.8f, -3.1f, -1.0f, -11.8f, -2.8f, 0xFFFFE680)
                .glow(1.4f, -13.4f, -3.0f, 2.2f, -12.6f, -2.8f, 0xFFFFE680)
                .glow(-0.4f, -15.4f, -1.8f, 0.4f, -14.6f, -1.5f, 0xFFFFE680)
                .glow(3.3f, -12.4f, 0.0f, 3.5f, -11.6f, 0.8f, 0xFFFFE680);
        MODELS.put("wizard_hat", wizard);

        MODELS.put("viking_helmet", new VoxelModel()
                .box(-4.7f, -9.2f, -4.7f, 4.7f, -5.6f, 4.7f, 0xFF8E9399)
                .box(-3.9f, -10.4f, -3.9f, 3.9f, -9.2f, 3.9f, 0xFF9AA0A6)
                .box(-4.8f, -6.4f, -4.8f, 4.8f, -5.6f, 4.8f, 0xFF6F747A)            // perem
                .box(-0.6f, -10.6f, -4.9f, 0.6f, -5.6f, 4.9f, 0xFF6F747A)           // gerinc
                .box(-0.6f, -5.6f, -5.0f, 0.6f, -2.8f, -4.6f, 0xFF7C8187)           // orrvédő
                .mirror(-6.6f, -8.6f, -1.0f, -4.7f, -7.0f, 1.0f, 0xFFEDE3C8)        // szarvak
                .mirror(-7.9f, -10.8f, -0.8f, -6.4f, -8.2f, 0.8f, 0xFFE4D8B8)
                .mirror(-8.5f, -12.8f, -0.6f, -7.4f, -10.6f, 0.6f, 0xFFEDE3C8)
                .mirror(-8.3f, -14.0f, -0.4f, -7.6f, -12.8f, 0.4f, 0xFFD9CCA8));

        MODELS.put("cowboy_hat", new VoxelModel()
                .box(-7.2f, -9.0f, -6.6f, 7.2f, -8.2f, 6.6f, 0xFF8A5A2B)
                .mirror(-7.6f, -10.4f, -6.6f, -6.6f, -9.0f, 6.6f, 0xFF8A5A2B)        // felhajtott szél
                .box(-4.0f, -10.4f, -4.0f, 4.0f, -9.0f, 4.0f, 0xFF3B2614)            // szalag
                .box(-3.9f, -12.8f, -3.9f, 3.9f, -10.4f, 3.9f, BROWN)
                .mirror(-3.9f, -13.4f, -3.9f, -1.0f, -12.8f, 3.9f, BROWN));          // horpadás

        MODELS.put("chef_hat", new VoxelModel()
                .box(-4.4f, -10.2f, -4.4f, 4.4f, -7.8f, 4.4f, 0xFFF0F0F0)
                .box(-5.0f, -15.0f, -5.0f, 5.0f, -10.2f, 5.0f, 0xFFFFFFFF)
                .box(-4.0f, -16.0f, -4.0f, 4.0f, -15.0f, 4.0f, 0xFFFAFAFA)
                .box(-5.2f, -14.0f, -2.0f, 5.2f, -11.0f, 2.0f, 0xFFF6F6F6));

        VoxelModel prop = new VoxelModel()
                .box(-4.5f, -9.6f, -4.5f, 0f, -7.6f, 0f, 0xFFE53935)
                .box(0f, -9.6f, -4.5f, 4.5f, -7.6f, 0f, 0xFFFDD835)
                .box(-4.5f, -9.6f, 0f, 0f, -7.6f, 4.5f, 0xFF43A047)
                .box(0f, -9.6f, 0f, 4.5f, -7.6f, 4.5f, 0xFF1E88E5)
                .box(-4.0f, -8.2f, -7.4f, 4.0f, -7.6f, -4.5f, 0xFF1E88E5)            // ellenző
                .box(-0.4f, -11.0f, -0.4f, 0.4f, -9.6f, 0.4f, 0xFF616161);
        prop.part(0, -11.0f, 0, (t, l, o) -> o[1] = t * 45f)
                .box(-5.5f, -11.5f, -0.7f, 5.5f, -10.9f, 0.7f, 0xFFE53935)
                .box(-0.7f, -11.6f, -0.7f, 0.7f, -10.8f, 0.7f, 0xFFFDD835);
        MODELS.put("propeller_cap", prop);

        VoxelModel halo = new VoxelModel();
        halo.part(0, -12f, 0, (t, l, o) -> {
            o[4] = (float) Math.sin(t * 0.1f) * 0.7f;
            o[1] = t * 1.5f;
        })
                .glow(-4.0f, -12.4f, -4.0f, 4.0f, -11.6f, -3.0f, 0xFFFFE680)
                .glow(-4.0f, -12.4f, 3.0f, 4.0f, -11.6f, 4.0f, 0xFFFFE680)
                .glow(-4.0f, -12.4f, -3.0f, -3.0f, -11.6f, 3.0f, 0xFFFFD84A)
                .glow(3.0f, -12.4f, -3.0f, 4.0f, -11.6f, 3.0f, 0xFFFFD84A);
        MODELS.put("halo", halo);

        MODELS.put("cat_ears", new VoxelModel()
                .mirror(-4.2f, -10.4f, -1.6f, -1.6f, -8.2f, 0.2f, 0xFF2A2A2A)
                .mirror(-3.6f, -11.6f, -1.4f, -2.2f, -10.4f, 0.0f, 0xFF2A2A2A)
                .mirror(-3.6f, -10.2f, -1.8f, -2.2f, -8.4f, -1.5f, 0xFFF48FB1));

        MODELS.put("headphones", new VoxelModel()
                .box(-4.6f, -9.4f, -1.0f, 4.6f, -8.4f, 1.0f, 0xFF303030)
                .mirror(-5.2f, -9.4f, -1.0f, -4.6f, -6.0f, 1.0f, 0xFF303030)
                .mirror(-6.0f, -6.6f, -2.2f, -4.4f, -2.2f, 2.2f, 0xFFE0405A)
                .mirror(-5.4f, -6.0f, -1.6f, -4.4f, -2.8f, 1.6f, 0xFF262626)
                .mirrorGlow(-6.1f, -5.0f, -0.6f, -5.9f, -3.8f, 0.6f, 0xFF4DF0FF));

        // ================================================================= HÁT
        MODELS.put("backpack", new VoxelModel()
                .box(-3.5f, 1.0f, 2.0f, 3.5f, 10.0f, 5.0f, 0xFF8B5A2B)
                .box(-3.7f, 0.8f, 1.9f, 3.7f, 4.0f, 5.3f, 0xFF6E4420)               // fedél
                .box(-0.6f, 3.4f, 5.2f, 0.6f, 4.6f, 5.5f, GOLD)                     // csat
                .box(-2.5f, 6.0f, 5.0f, 2.5f, 9.0f, 6.2f, 0xFF7A4E24)               // zseb
                .mirror(-3.2f, 0.0f, -2.3f, -2.2f, 8.0f, -2.0f, 0xFF4A2E14)         // pántok elöl
                .mirror(-3.2f, -0.2f, -2.3f, -2.2f, 0.6f, 2.0f, 0xFF4A2E14));       // pánt a vállon

        MODELS.put("angel_wings", wings(0xFFFFFFFF, 0xFFE8EEF5, 0xFFDCE3EC, 0.09f, 14f));
        MODELS.put("dragon_wings", dragonWings());

        MODELS.put("santa_sack", new VoxelModel()
                .box(-4.0f, 0.5f, 2.2f, 3.2f, 9.5f, 7.0f, 0xFFB22222)
                .box(-3.4f, 9.5f, 2.6f, 2.6f, 10.5f, 6.4f, 0xFF9A1C1C)
                .box(-1.5f, -0.8f, 3.4f, 1.3f, 0.6f, 5.8f, 0xFFD9B65C)              // kötél
                .box(-3.2f, -3.2f, 3.0f, -0.4f, -0.4f, 5.8f, 0xFF2E7D32)            // ajándék 1
                .box(-1.95f, -3.3f, 2.9f, -1.65f, -0.4f, 5.9f, 0xFFE53935)
                .box(0.2f, -3.8f, 3.6f, 3.0f, -0.6f, 6.4f, 0xFF1E88E5)              // ajándék 2
                .box(0.2f, -2.35f, 3.5f, 3.0f, -2.05f, 6.5f, GOLD)
                .box(-4.2f, 0.0f, -2.3f, -3.0f, 10.0f, -2.0f, 0xFF6E4420));         // pánt

        VoxelModel jet = new VoxelModel()
                .box(-3.6f, 1.0f, 2.0f, -0.4f, 10.0f, 5.2f, 0xFFB0B5BC)
                .box(0.4f, 1.0f, 2.0f, 3.6f, 10.0f, 5.2f, 0xFFB0B5BC)
                .box(-0.4f, 3.0f, 2.4f, 0.4f, 8.0f, 4.6f, 0xFF6F747A)
                .box(-3.6f, 0.0f, 2.0f, -0.4f, 1.0f, 5.2f, 0xFFE53935)
                .box(0.4f, 0.0f, 2.0f, 3.6f, 1.0f, 5.2f, 0xFFE53935)
                .box(-3.0f, 10.0f, 2.6f, -1.0f, 11.6f, 4.6f, 0xFF4A4E54)
                .box(1.0f, 10.0f, 2.6f, 3.0f, 11.6f, 4.6f, 0xFF4A4E54)
                .glow(-2.4f, 4.0f, 5.2f, -1.6f, 5.0f, 5.4f, 0xFF4DF0FF);
        jet.part(0, 11.6f, 3.6f, (t, l, o) -> o[4] = (float) Math.sin(t * 2.3f) * 0.35f)
                .glow(-2.6f, 11.6f, 2.8f, -1.4f, 13.8f, 4.4f, 0xFFFF9A1F)
                .glow(1.4f, 11.6f, 2.8f, 2.6f, 13.8f, 4.4f, 0xFFFF9A1F)
                .glow(-2.3f, 13.8f, 3.1f, -1.7f, 15.0f, 4.1f, 0xFFFFE25A)
                .glow(1.7f, 13.8f, 3.1f, 2.3f, 15.0f, 4.1f, 0xFFFFE25A);
        MODELS.put("jetpack", jet);

        VoxelModel cape = new VoxelModel()
                .box(-5.0f, -0.6f, 1.6f, 5.0f, 1.4f, 3.4f, 0xFFF5F5F5)              // szőrme gallér
                .box(-3.0f, 0.2f, 3.4f, -2.2f, 1.0f, 3.5f, 0xFF1E1E1E)
                .box(1.0f, 0.2f, 3.4f, 1.8f, 1.0f, 3.5f, 0xFF1E1E1E);
        cape.part(0, 0.6f, 2.4f, (t, l, o) -> o[0] = 6f + Math.min(l, 1f) * 55f + (float) Math.sin(t * 0.09f) * 2f)
                .box(-5.0f, 0.6f, 2.0f, 5.0f, 16.0f, 3.0f, 0xFF8E1B2A)
                .box(-5.1f, 0.6f, 1.95f, -4.3f, 16.0f, 3.05f, GOLD)
                .box(4.3f, 0.6f, 1.95f, 5.1f, 16.0f, 3.05f, GOLD)
                .box(-5.1f, 15.2f, 1.95f, 5.1f, 16.1f, 3.05f, GOLD)
                .box(-1.0f, 6.0f, 2.95f, 1.0f, 8.0f, 3.1f, GOLD);
        MODELS.put("royal_cape", cape);
    }

    private static VoxelModel wings(int c1, int c2, int c3, float speed, float amp) {
        VoxelModel m = new VoxelModel();
        // jobb szárny (-X oldal)
        m.part(-1.5f, 3f, 2.4f, (t, l, o) -> o[1] = 28f + (float) Math.sin(t * speed) * amp)
                .box(-9.0f, 0.5f, 2.0f, -1.5f, 3.5f, 3.0f, c1)
                .box(-11.0f, 3.5f, 2.1f, -2.0f, 6.5f, 2.9f, c2)
                .box(-9.5f, 6.5f, 2.2f, -2.0f, 9.5f, 2.8f, c1)
                .box(-7.0f, 9.5f, 2.3f, -2.5f, 12.5f, 2.7f, c3)
                .box(-12.0f, 1.5f, 2.2f, -9.0f, 4.5f, 2.8f, c3);
        // bal szárny (+X oldal)
        m.part(1.5f, 3f, 2.4f, (t, l, o) -> o[1] = -28f - (float) Math.sin(t * speed) * amp)
                .box(1.5f, 0.5f, 2.0f, 9.0f, 3.5f, 3.0f, c1)
                .box(2.0f, 3.5f, 2.1f, 11.0f, 6.5f, 2.9f, c2)
                .box(2.0f, 6.5f, 2.2f, 9.5f, 9.5f, 2.8f, c1)
                .box(2.5f, 9.5f, 2.3f, 7.0f, 12.5f, 2.7f, c3)
                .box(9.0f, 1.5f, 2.2f, 12.0f, 4.5f, 2.8f, c3);
        return m;
    }

    private static VoxelModel dragonWings() {
        int bone = 0xFF2B1010, mem1 = 0xFF7A1E1E, mem2 = 0xFF8E2626, claw = 0xFFE8DCC0;
        VoxelModel m = new VoxelModel();
        for (int side = -1; side <= 1; side += 2) {
            final int s = side;
            m.part(1.5f * s, 2f, 2.4f, (t, l, o) -> o[1] = -s * (24f + (float) Math.sin(t * 0.16f) * 20f));
            m.box(s * 1.5f, 0.0f, 2.0f, s * 12.0f, 1.2f, 3.0f, bone)
                    .box(s * 11.0f, -1.2f, 2.0f, s * 12.4f, 0.0f, 3.0f, claw)
                    .box(s * 1.5f, 1.2f, 2.3f, s * 5.0f, 8.0f, 2.7f, mem1)
                    .box(s * 5.0f, 1.2f, 2.3f, s * 8.5f, 11.0f, 2.7f, mem2)
                    .box(s * 8.5f, 1.2f, 2.3f, s * 11.8f, 7.5f, 2.7f, mem1)
                    .box(s * 4.8f, 1.2f, 2.2f, s * 5.2f, 11.0f, 2.8f, bone)
                    .box(s * 8.3f, 1.2f, 2.2f, s * 8.7f, 11.6f, 2.8f, bone);
        }
        return m;
    }

    private CosmeticModels() {}
}
