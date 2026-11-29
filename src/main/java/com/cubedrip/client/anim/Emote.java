package com.cubedrip.client.anim;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Kulcskockás tánc. Csatornák fokban (a modell részek forgatásai) + root (pixel / fok).
 * Mozgás interpoláció: nem-egyenletes Catmull-Rom (sima, folyamatos sebesség);
 * "sharp" kulcsoknál 0 érintő -> határozott megállás (robot, ütemek).
 *
 * Irányok (MC modell): kar pitch -90 = előre, -180 = fel; jobb kar roll + = kifelé, bal kar roll - = kifelé;
 * fej pitch + = le; láb pitch - = előre rúg. rootY + = fel (pixel), rootYaw = egész test forgatása.
 */
public final class Emote {

    public static final int HEAD = 0, BODY = 3, RIGHT_ARM = 6, LEFT_ARM = 9, RIGHT_LEG = 12, LEFT_LEG = 15,
            ROOT_Y = 18, ROOT_YAW = 19, CHANNELS = 20;

    public final String id;
    public final float length;
    public final boolean loop;
    final List<Key> keys = new ArrayList<>();
    private float[] times;
    private float[][] values;
    private boolean[] sharp;

    public static final class Key {
        final float time;
        final float[] v = new float[CHANNELS];
        boolean sharp;

        Key(float time) {
            this.time = time;
        }

        public Key head(float p, float y, float r) { return set(HEAD, p, y, r); }
        public Key body(float p, float y, float r) { return set(BODY, p, y, r); }
        public Key ra(float p, float y, float r) { return set(RIGHT_ARM, p, y, r); }
        public Key la(float p, float y, float r) { return set(LEFT_ARM, p, y, r); }
        public Key rl(float p, float y, float r) { return set(RIGHT_LEG, p, y, r); }
        public Key ll(float p, float y, float r) { return set(LEFT_LEG, p, y, r); }
        public Key rootY(float y) { v[ROOT_Y] = y; return this; }
        public Key rootYaw(float yaw) { v[ROOT_YAW] = yaw; return this; }
        public Key sharp() { sharp = true; return this; }

        /** Mindkét kart tükrözve állítja (bal kar yaw/roll ellentett). */
        public Key arms(float p, float y, float r) { ra(p, y, r); return la(p, -y, -r); }
        public Key legs(float p, float y, float r) { rl(p, y, r); return ll(p, -y, -r); }

        private Key set(int ch, float p, float y, float r) {
            v[ch] = p;
            v[ch + 1] = y;
            v[ch + 2] = r;
            return this;
        }
    }

    public interface KeyBuilder {
        void build(Key k);
    }

    public Emote(String id, float length, boolean loop) {
        this.id = id;
        this.length = length;
        this.loop = loop;
    }

    public Emote key(float time, KeyBuilder b) {
        Key k = new Key(time);
        b.build(k);
        keys.add(k);
        return this;
    }

    /** Üres (alap testtartás) kulcs. */
    public Emote rest(float time) {
        keys.add(new Key(time));
        return this;
    }

    Emote bake() {
        keys.sort(Comparator.comparingDouble(k -> k.time));
        int n = keys.size();
        times = new float[n];
        values = new float[n][];
        sharp = new boolean[n];
        for (int i = 0; i < n; i++) {
            times[i] = keys.get(i).time;
            values[i] = keys.get(i).v;
            sharp[i] = keys.get(i).sharp;
        }
        return this;
    }

    /** Minta az adott időpontban (tick, törtrésszel). */
    public void sample(float t, float[] out) {
        int n = times.length;
        if (n == 1) {
            System.arraycopy(values[0], 0, out, 0, CHANNELS);
            return;
        }
        if (loop) {
            t = ((t % length) + length) % length;
        } else if (t >= times[n - 1]) {
            System.arraycopy(values[n - 1], 0, out, 0, CHANNELS);
            return;
        } else if (t <= times[0]) {
            System.arraycopy(values[0], 0, out, 0, CHANNELS);
            return;
        }

        // szegmens keresése
        int i = n - 1;
        for (int k = 0; k < n - 1; k++) {
            if (t >= times[k] && t < times[k + 1]) {
                i = k;
                break;
            }
        }
        if (!loop && i == n - 1) i = n - 2;
        if (loop && t < times[0]) i = n - 1; // a hurok eleje előtti rész
        int j = i + 1;

        float t0 = time(i), t1 = time(j);
        if (loop && j >= n) t1 = length + times[0];
        float tt = t;
        if (loop && i == n - 1 && t < times[0]) tt = t + length;
        float h = Math.max(0.0001f, t1 - t0);
        float u = (tt - t0) / h;

        float u2 = u * u, u3 = u2 * u;
        float h00 = 2 * u3 - 3 * u2 + 1, h10 = u3 - 2 * u2 + u, h01 = -2 * u3 + 3 * u2, h11 = u3 - u2;

        float[] p0 = val(i), p1 = val(j);
        for (int c = 0; c < CHANNELS; c++) {
            float m0 = tangent(i, c), m1 = tangent(j, c);
            out[c] = h00 * p0[c] + h10 * h * m0 + h01 * p1[c] + h11 * h * m1;
        }
    }

    // ---- index segédek (hurokban körbeérnek)

    private float time(int idx) {
        int n = times.length;
        if (!loop) return times[Math.max(0, Math.min(n - 1, idx))];
        int wraps = Math.floorDiv(idx, n);
        return times[Math.floorMod(idx, n)] + wraps * length;
    }

    private float[] val(int idx) {
        int n = values.length;
        if (!loop) return values[Math.max(0, Math.min(n - 1, idx))];
        return values[Math.floorMod(idx, n)];
    }

    private boolean isSharp(int idx) {
        int n = sharp.length;
        if (!loop) {
            if (idx <= 0 || idx >= n - 1) return true; // végpontokon megáll
            return sharp[idx];
        }
        return sharp[Math.floorMod(idx, n)];
    }

    private float tangent(int idx, int c) {
        if (isSharp(idx)) return 0f;
        float dt = time(idx + 1) - time(idx - 1);
        if (dt <= 0.0001f) return 0f;
        return (val(idx + 1)[c] - val(idx - 1)[c]) / dt;
    }
}
