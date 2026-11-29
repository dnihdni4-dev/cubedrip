package com.cubedrip.client.anim;

import java.util.HashMap;
import java.util.Map;

/** A mod saját táncai. Idő tickben (20 tick = 1 mp). */
public final class Emotes {

    private static final Map<String, Emote> ALL = new HashMap<>();

    public static Emote get(String id) {
        return ALL.get(id);
    }

    private static void reg(Emote e) {
        ALL.put(e.id, e.bake());
    }

    static {
        // ---------------------------------------------------------------- Integetés
        reg(new Emote("wave", 44, false)
                .rest(0)
                .key(7, k -> k.ra(-168, 0, 18).la(4, 0, -4).head(-6, -12, 4))
                .key(12, k -> k.ra(-166, 0, 42).la(4, 0, -4).head(-6, -12, -2))
                .key(17, k -> k.ra(-166, 0, 10).la(4, 0, -4).head(-6, -12, 4))
                .key(22, k -> k.ra(-166, 0, 42).la(4, 0, -4).head(-6, -12, -2))
                .key(27, k -> k.ra(-166, 0, 10).la(4, 0, -4).head(-6, -12, 4))
                .key(32, k -> k.ra(-166, 0, 36).la(4, 0, -4).head(-4, -8, 0))
                .rest(44));

        // ---------------------------------------------------------------- Dab
        reg(new Emote("dab", 34, false)
                .rest(0)
                .key(3, k -> k.ra(-20, 0, 40).la(-20, 0, -40).rootY(-1.2f).head(-5, 0, 0))
                .key(7, k -> k.ra(-8, 0, 128).la(-38, 0, 118).head(34, 28, 16).body(4, -6, 6).rootY(0.4f).sharp())
                .key(24, k -> k.ra(-8, 0, 132).la(-36, 0, 120).head(36, 30, 16).body(4, -6, 6).sharp())
                .rest(34));

        // ---------------------------------------------------------------- Floss (hurok)
        reg(new Emote("floss", 16, true)
                .key(0, k -> k.ra(-24, 0, -32).la(24, 0, -32).body(0, 0, -4).legs(0, 0, 0)
                        .rl(0, 0, 9).ll(0, 0, 9).head(0, 0, 4))
                .key(4, k -> k.ra(24, 0, 0).la(-24, 0, 0).rootY(0.5f))
                .key(8, k -> k.ra(24, 0, 32).la(-24, 0, 32).body(0, 0, 4)
                        .rl(0, 0, -9).ll(0, 0, -9).head(0, 0, -4))
                .key(12, k -> k.ra(-24, 0, 0).la(24, 0, 0).rootY(0.5f)));

        // ---------------------------------------------------------------- Diszkó láz (hurok)
        reg(new Emote("disco", 32, true)
                .key(0, k -> k.ra(-10, 0, 142).la(-10, 0, -12).head(-18, -22, 0).body(0, -10, -4)
                        .rl(0, 0, 6).ll(-14, 0, -4).sharp())
                .key(8, k -> k.ra(-60, -30, -38).la(-10, 0, -12).head(18, 14, 0).body(0, 8, 3)
                        .rl(-12, 0, 4).ll(0, 0, -6).rootY(0.8f).sharp())
                .key(16, k -> k.ra(-10, 0, 142).la(-10, 0, -12).head(-18, -22, 0).body(0, -10, -4)
                        .rl(0, 0, 6).ll(-14, 0, -4).sharp())
                .key(24, k -> k.ra(-60, -30, -38).la(-10, 0, -12).head(18, 14, 0).body(0, 8, 3)
                        .rl(-12, 0, 4).ll(0, 0, -6).rootY(0.8f).sharp()));

        // ---------------------------------------------------------------- Robot (hurok, szaggatott)
        reg(new Emote("robot", 40, true)
                .key(0, k -> k.ra(-90, 0, 0).la(0, 0, 0).sharp())
                .key(6, k -> k.ra(-90, 0, 0).la(0, 0, 0).sharp())
                .key(10, k -> k.ra(0, 0, 0).la(-90, 0, 0).head(0, 32, 0).body(0, 16, 0).sharp())
                .key(16, k -> k.ra(0, 0, 0).la(-90, 0, 0).head(0, 32, 0).body(0, 16, 0).sharp())
                .key(20, k -> k.ra(-90, 0, 0).la(-90, 0, 0).head(0, 0, 0).rootY(-0.8f).sharp())
                .key(26, k -> k.ra(-90, 0, 0).la(-90, 0, 0).rootY(-0.8f).sharp())
                .key(30, k -> k.ra(-45, 0, 0).la(0, 0, 0).head(0, -32, 0).body(0, -16, 0).sharp())
                .key(36, k -> k.ra(-45, 0, 0).la(0, 0, 0).head(0, -32, 0).body(0, -16, 0).sharp()));

        // ---------------------------------------------------------------- Győzelem
        reg(new Emote("victory", 40, false)
                .rest(0)
                .key(4, k -> k.arms(18, 0, 12).rootY(-1.8f).legs(-10, 0, 0).head(8, 0, 0))
                .key(9, k -> k.arms(-172, 0, 24).rootY(6.5f).rl(-24, 0, 4).ll(14, 0, -4).head(-22, 0, 0))
                .key(14, k -> k.arms(-170, 0, 26).rootY(0f).head(-14, 0, 0))
                .key(19, k -> k.arms(-148, 0, 34).head(-10, 0, 0).rootY(0.6f))
                .key(23, k -> k.arms(-176, 0, 20).head(-16, 0, 0))
                .key(27, k -> k.arms(-148, 0, 34).head(-10, 0, 0).rootY(0.6f))
                .key(31, k -> k.arms(-172, 0, 22).head(-14, 0, 0))
                .rest(40));

        // ---------------------------------------------------------------- Tapsolás (hurok)
        reg(new Emote("clap", 12, true)
                .key(0, k -> k.ra(-72, 18, 0).la(-72, -18, 0).head(4, 0, 0))
                .key(6, k -> k.ra(-74, -24, 0).la(-74, 24, 0).head(6, 0, 0).rootY(0.4f).sharp()));

        // ---------------------------------------------------------------- Pörgés
        reg(new Emote("spin", 36, false)
                .rest(0)
                .key(5, k -> k.ra(0, 0, 70).la(0, 0, -70).rootY(-1f).rootYaw(-20))
                .key(18, k -> k.ra(0, 0, 92).la(0, 0, -92).rootY(1.5f).rootYaw(360).head(-8, 0, 0))
                .key(28, k -> k.ra(0, 0, 88).la(0, 0, -88).rootY(0.5f).rootYaw(720).head(-4, 0, 0))
                .key(36, k -> k.rootYaw(720)));

        // ---------------------------------------------------------------- Leülés (hurok)
        reg(new Emote("sit", 60, true)
                .key(0, k -> k.rl(-88, 10, 0).ll(-88, -10, 0).ra(-34, 0, 10).la(-34, 0, -10)
                        .head(4, 0, 0).rootY(-10.5f))
                .key(30, k -> k.rl(-88, 12, 0).ll(-88, -8, 0).ra(-32, 0, 10).la(-34, 0, -10)
                        .head(0, 10, 0).body(-2, 0, 0).rootY(-10.5f)));

        // ---------------------------------------------------------------- Csirketánc (hurok)
        reg(new Emote("chicken", 32, true)
                .key(0, k -> k.ra(14, 0, 14).la(14, 0, -14).head(-10, 0, 0))
                .key(4, k -> k.ra(14, 0, 56).la(14, 0, -56).head(12, 0, 0).rootY(0.8f))
                .key(8, k -> k.ra(14, 0, 14).la(14, 0, -14).head(-10, 0, 0))
                .key(12, k -> k.ra(14, 0, 56).la(14, 0, -56).head(12, 0, 0).rootY(0.8f))
                .key(16, k -> k.ra(10, 0, 18).la(10, 0, -18).body(6, 0, 0).rootY(-1.6f).legs(-8, 0, 6))
                .key(20, k -> k.ra(10, 0, 22).la(10, 0, -22).rl(-30, 0, 0).rootY(0.4f).head(0, 0, 8))
                .key(24, k -> k.ra(10, 0, 18).la(10, 0, -18).body(6, 0, 0).rootY(-1.6f).legs(-8, 0, 6))
                .key(28, k -> k.ra(10, 0, 22).la(10, 0, -22).ll(-30, 0, 0).rootY(0.4f).head(0, 0, -8)));

        // ---------------------------------------------------------------- Facepalm
        reg(new Emote("facepalm", 46, false)
                .rest(0)
                .key(7, k -> k.ra(-148, -26, 0).head(28, 0, 0).body(4, 0, 0).sharp())
                .key(15, k -> k.ra(-148, -26, 0).head(30, -12, 0).body(4, 0, 0))
                .key(22, k -> k.ra(-148, -26, 0).head(30, 12, 0).body(4, 0, 0))
                .key(29, k -> k.ra(-148, -26, 0).head(30, -10, 0).body(4, 0, 0))
                .key(36, k -> k.ra(-148, -26, 0).head(28, 0, 0).body(4, 0, 0).sharp())
                .rest(46));

        // ---------------------------------------------------------------- Szívecske (hurok)
        reg(new Emote("heart_hands", 40, true)
                .key(0, k -> k.ra(-158, -24, -4).la(-158, 24, 4).head(-8, 0, 10).body(0, 0, 3).ll(-6, 0, -3))
                .key(10, k -> k.ra(-160, -26, -4).la(-160, 26, 4).head(-10, 8, 6).body(0, 4, 1).rootY(0.6f))
                .key(20, k -> k.ra(-158, -24, -4).la(-158, 24, 4).head(-8, 0, -10).body(0, 0, -3).rl(-6, 0, 3))
                .key(30, k -> k.ra(-160, -26, -4).la(-160, 26, 4).head(-10, -8, -6).body(0, -4, -1).rootY(0.6f)));

        // ---------------------------------------------------------------- Karácsonyi shuffle (hurok)
        reg(new Emote("xmas_shuffle", 24, true)
                .key(0, k -> k.rl(0, 0, 16).ll(0, 0, 0).body(0, 0, -5).ra(-26, 0, 32).la(18, 0, -10)
                        .head(0, 0, 6).sharp())
                .key(6, k -> k.rl(-10, 0, 4).ll(-10, 0, -4).ra(-10, 0, 20).la(-10, 0, -20).rootY(2.2f))
                .key(12, k -> k.ll(0, 0, -16).rl(0, 0, 0).body(0, 0, 5).ra(18, 0, 10).la(-26, 0, -32)
                        .head(0, 0, -6).sharp())
                .key(18, k -> k.rl(-10, 0, 4).ll(-10, 0, -4).ra(-10, 0, 20).la(-10, 0, -20).rootY(2.2f)));
    }

    private Emotes() {}
}
