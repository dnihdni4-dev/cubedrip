package com.cubedrip.client.render;

import com.cubedrip.CubeDrip;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Minecraft-szerű kockás modell egymásba ágyazható, animált részekkel.
 * Koordináták modell-pixelben (1/16 blokk), MC konvenció: Y lefelé nő, előre = -Z.
 * Egy rész dobozai abszolút koordinátában vannak megadva; a forgatás a rész pivotja körül történik,
 * és a gyerek részek öröklik a szülő mozgását (pl. a sapka csúcsa 3 lengő szegmensből áll).
 */
public final class VoxelModel {

    public static final Identifier TEXTURE = CubeDrip.id("textures/entity/voxel.png");
    public static final RenderLayer LAYER = RenderLayer.getEntityCutoutNoCull(TEXTURE);
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float TEX = 64f;

    public record Box(float x1, float y1, float z1, float x2, float y2, float z2, int color, boolean glow) {}

    /** ctx -> out = [pitch, yaw, roll (fok), dx, dy, dz (pixel), scale-1] */
    @FunctionalInterface
    public interface Anim {
        void apply(AnimCtx c, float[] out);
    }

    public static final class Part {
        final float px, py, pz;
        final Anim anim;
        final Part parent;
        final List<Box> boxes = new ArrayList<>();
        final List<Part> children = new ArrayList<>();

        Part(Part parent, float px, float py, float pz, Anim anim) {
            this.parent = parent;
            this.px = px;
            this.py = py;
            this.pz = pz;
            this.anim = anim;
        }
    }

    private final Part root = new Part(null, 0, 0, 0, null);
    private Part current = root;
    private float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
    private float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;

    // ------------------------------------------------------------------ építő API

    /** Új gyerek rész a jelenlegi részen belül (öröklik a szülő mozgását). Lezárás: end(). */
    public VoxelModel child(float px, float py, float pz, Anim anim) {
        Part p = new Part(current, px, py, pz, anim);
        current.children.add(p);
        current = p;
        return this;
    }

    /** Vissza a szülő részhez. */
    public VoxelModel end() {
        if (current.parent != null) current = current.parent;
        return this;
    }

    /** Vissza a gyökérhez. */
    public VoxelModel top() {
        current = root;
        return this;
    }

    public VoxelModel box(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        return add(x1, y1, z1, x2, y2, z2, color, false);
    }

    public VoxelModel glow(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        return add(x1, y1, z1, x2, y2, z2, color, true);
    }

    public VoxelModel mirror(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        box(x1, y1, z1, x2, y2, z2, color);
        return box(-x2, y1, z1, -x1, y2, z2, color);
    }

    public VoxelModel mirrorGlow(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        glow(x1, y1, z1, x2, y2, z2, color);
        return glow(-x2, y1, z1, -x1, y2, z2, color);
    }

    /** Kocka a megadott középponttal és mérettel. */
    public VoxelModel cube(float cx, float cy, float cz, float size, int color) {
        float h = size / 2f;
        return box(cx - h, cy - h, cz - h, cx + h, cy + h, cz + h, color);
    }

    /** Bolyhos gömbszerű "pompon": egymásba tolt dobozok. */
    public VoxelModel puff(float cx, float cy, float cz, float r, int color, int shade) {
        box(cx - r, cy - r * 0.7f, cz - r * 0.7f, cx + r, cy + r * 0.7f, cz + r * 0.7f, color);
        box(cx - r * 0.7f, cy - r, cz - r * 0.7f, cx + r * 0.7f, cy + r, cz + r * 0.7f, shade);
        return box(cx - r * 0.7f, cy - r * 0.7f, cz - r, cx + r * 0.7f, cy + r * 0.7f, cz + r, color);
    }

    private VoxelModel add(float x1, float y1, float z1, float x2, float y2, float z2, int color, boolean glow) {
        current.boxes.add(new Box(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2),
                Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2), color, glow));
        minX = Math.min(minX, Math.min(x1, x2)); maxX = Math.max(maxX, Math.max(x1, x2));
        minY = Math.min(minY, Math.min(y1, y2)); maxY = Math.max(maxY, Math.max(y1, y2));
        minZ = Math.min(minZ, Math.min(z1, z2)); maxZ = Math.max(maxZ, Math.max(z1, z2));
        return this;
    }

    public float centerX() { return (minX + maxX) / 2f; }
    public float centerY() { return (minY + maxY) / 2f; }
    public float centerZ() { return (minZ + maxZ) / 2f; }
    public float minX() { return minX; }
    public float minY() { return minY; }
    public float minZ() { return minZ; }
    public float maxX() { return maxX; }
    public float maxY() { return maxY; }
    public float maxZ() { return maxZ; }
    public boolean isEmpty() { return minX == Float.MAX_VALUE; }

    public float maxSize() { return Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ)); }

    // ------------------------------------------------------------------ rajzolás

    public void render(MatrixStack matrices, VertexConsumer vc, int light, AnimCtx ctx) {
        renderPart(root, 0, 0, 0, matrices, vc, light, ctx);
    }

    private void renderPart(Part part, float parentPx, float parentPy, float parentPz,
                            MatrixStack matrices, VertexConsumer vc, int light, AnimCtx ctx) {
        matrices.push();
        float[] o = new float[7];
        if (part.anim != null) part.anim.apply(ctx, o);
        // a szülő pivotjához képest mozgunk
        matrices.translate((part.px - parentPx + o[3]) / 16f, (part.py - parentPy + o[4]) / 16f,
                (part.pz - parentPz + o[5]) / 16f);
        if (o[0] != 0 || o[1] != 0 || o[2] != 0) {
            matrices.multiply(new Quaternionf().rotationZYX(
                    (float) Math.toRadians(o[2]), (float) Math.toRadians(o[1]), (float) Math.toRadians(o[0])));
        }
        if (o[6] != 0) {
            float s = Math.max(0.01f, 1f + o[6]);
            matrices.scale(s, s, s);
        }
        if (!part.boxes.isEmpty()) {
            MatrixStack.Entry entry = matrices.peek();
            for (Box b : part.boxes) emitBox(entry, vc, b, part, b.glow ? FULL_BRIGHT : light);
        }
        for (Part c : part.children) renderPart(c, part.px, part.py, part.pz, matrices, vc, light, ctx);
        matrices.pop();
    }

    private static void emitBox(MatrixStack.Entry e, VertexConsumer vc, Box b, Part p, int light) {
        float x1 = (b.x1 - p.px) / 16f, x2 = (b.x2 - p.px) / 16f;
        float y1 = (b.y1 - p.py) / 16f, y2 = (b.y2 - p.py) / 16f;
        float z1 = (b.z1 - p.pz) / 16f, z2 = (b.z2 - p.pz) / 16f;
        float w = b.x2 - b.x1, h = b.y2 - b.y1, d = b.z2 - b.z1;
        int seed = Float.floatToIntBits(b.x1 * 31 + b.y1 * 17 + b.z1 * 7) ^ b.color;
        int c = b.color;
        int top = c, side1 = shade(c, 0.93f), side2 = shade(c, 0.85f), bottom = shade(c, 0.74f);
        if (b.glow) side1 = side2 = bottom = c;
        Matrix4f m = e.getPositionMatrix();

        face(vc, e, m, light, top, 0, -1, 0, uv(seed, 1, w, d), x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, w, d);
        face(vc, e, m, light, bottom, 0, 1, 0, uv(seed, 2, w, d), x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, w, d);
        face(vc, e, m, light, side1, 0, 0, -1, uv(seed, 3, w, h), x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, w, h);
        face(vc, e, m, light, side1, 0, 0, 1, uv(seed, 4, w, h), x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, w, h);
        face(vc, e, m, light, side2, -1, 0, 0, uv(seed, 5, d, h), x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, d, h);
        face(vc, e, m, light, side2, 1, 0, 0, uv(seed, 6, d, h), x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, d, h);
    }

    private static float[] uv(int seed, int face, float fw, float fh) {
        int hsh = seed * 73856093 ^ face * 19349663;
        hsh ^= (hsh >>> 13);
        int maxU = Math.max(1, (int) (TEX - Math.ceil(Math.min(fw, 32f)) - 1));
        int maxV = Math.max(1, (int) (TEX - Math.ceil(Math.min(fh, 32f)) - 1));
        return new float[]{Math.floorMod(hsh, maxU), Math.floorMod(hsh >>> 7, maxV)};
    }

    private static void face(VertexConsumer vc, MatrixStack.Entry e, Matrix4f m, int light, int color,
                             float nx, float ny, float nz, float[] uv,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float fw, float fh) {
        float u0 = uv[0] / TEX, v0 = uv[1] / TEX;
        float u1 = (uv[0] + Math.min(fw, 32f)) / TEX, v1 = (uv[1] + Math.min(fh, 32f)) / TEX;
        vertex(vc, e, m, ax, ay, az, color, u0, v0, light, nx, ny, nz);
        vertex(vc, e, m, bx, by, bz, color, u1, v0, light, nx, ny, nz);
        vertex(vc, e, m, cx, cy, cz, color, u1, v1, light, nx, ny, nz);
        vertex(vc, e, m, dx, dy, dz, color, u0, v1, light, nx, ny, nz);
    }

    private static void vertex(VertexConsumer vc, MatrixStack.Entry e, Matrix4f m, float x, float y, float z,
                               int color, float u, float v, int light, float nx, float ny, float nz) {
        vc.vertex(m, x, y, z).color(color).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light)
                .normal(e, nx, ny, nz);
    }

    public static int shade(int argb, float f) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, (int) (((argb >> 16) & 0xFF) * f));
        int g = Math.min(255, (int) (((argb >> 8) & 0xFF) * f));
        int b = Math.min(255, (int) ((argb & 0xFF) * f));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    @SuppressWarnings("unused")
    private static void clear(float[] a) {
        Arrays.fill(a, 0f);
    }
}
