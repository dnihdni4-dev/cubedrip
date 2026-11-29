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
import java.util.List;

/**
 * Minecraft-szerű kockás modell: színes dobozok egy enyhén zajos (pixeles) textúrával,
 * így pont úgy néz ki, mint egy igazi MC modell. Koordináták modell-pixelben (1/16 blokk),
 * az MC modell konvenció szerint: Y lefelé nő, a fej teteje y = -8, előre = -Z.
 */
public final class VoxelModel {

    public static final Identifier TEXTURE = CubeDrip.id("textures/entity/voxel.png");
    public static final RenderLayer LAYER = RenderLayer.getEntityCutoutNoCull(TEXTURE);
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float TEX = 64f;

    public record Box(float x1, float y1, float z1, float x2, float y2, float z2, int color, boolean glow) {}

    /** Animáció: idő (tick) + mozgás erőssége -> [pitch, yaw, roll (fok), dx, dy, dz (pixel)] */
    @FunctionalInterface
    public interface Anim {
        void apply(float time, float limbDistance, float[] out);
    }

    public static final class Part {
        final float px, py, pz;
        final List<Box> boxes = new ArrayList<>();
        Anim anim;

        Part(float px, float py, float pz) {
            this.px = px;
            this.py = py;
            this.pz = pz;
        }
    }

    private final List<Part> parts = new ArrayList<>();
    private float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
    private float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
    private Part current;

    public VoxelModel() {
        current = new Part(0, 0, 0);
        parts.add(current);
    }

    // ------------------------------------------------------------------ építő API

    /** Új, külön animálható rész a megadott forgáspont körül. */
    public VoxelModel part(float px, float py, float pz, Anim anim) {
        current = new Part(px, py, pz);
        current.anim = anim;
        parts.add(current);
        return this;
    }

    public VoxelModel box(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        return add(x1, y1, z1, x2, y2, z2, color, false);
    }

    public VoxelModel glow(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        return add(x1, y1, z1, x2, y2, z2, color, true);
    }

    /** Doboz + tükörképe az X tengelyre (bal/jobb oldal egyszerre). */
    public VoxelModel mirror(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        box(x1, y1, z1, x2, y2, z2, color);
        return box(-x2, y1, z1, -x1, y2, z2, color);
    }

    public VoxelModel mirrorGlow(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        glow(x1, y1, z1, x2, y2, z2, color);
        return glow(-x2, y1, z1, -x1, y2, z2, color);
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
    public float maxSize() { return Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ)); }

    // ------------------------------------------------------------------ rajzolás

    private final float[] animOut = new float[6];

    public void render(MatrixStack matrices, VertexConsumer vc, int light, float time, float limbDistance) {
        for (Part part : parts) {
            if (part.boxes.isEmpty()) continue;
            matrices.push();
            float dx = 0, dy = 0, dz = 0;
            if (part.anim != null) {
                java.util.Arrays.fill(animOut, 0f);
                part.anim.apply(time, limbDistance, animOut);
                dx = animOut[3];
                dy = animOut[4];
                dz = animOut[5];
            }
            matrices.translate((part.px + dx) / 16f, (part.py + dy) / 16f, (part.pz + dz) / 16f);
            if (part.anim != null && (animOut[0] != 0 || animOut[1] != 0 || animOut[2] != 0)) {
                matrices.multiply(new Quaternionf().rotationZYX(
                        (float) Math.toRadians(animOut[2]),
                        (float) Math.toRadians(animOut[1]),
                        (float) Math.toRadians(animOut[0])));
            }
            MatrixStack.Entry entry = matrices.peek();
            for (Box b : part.boxes) {
                emitBox(entry, vc, b, part, b.glow ? FULL_BRIGHT : light);
            }
            matrices.pop();
        }
    }

    private static void emitBox(MatrixStack.Entry e, VertexConsumer vc, Box b, Part p, int light) {
        float x1 = (b.x1 - p.px) / 16f, x2 = (b.x2 - p.px) / 16f;
        float y1 = (b.y1 - p.py) / 16f, y2 = (b.y2 - p.py) / 16f;
        float z1 = (b.z1 - p.pz) / 16f, z2 = (b.z2 - p.pz) / 16f;
        float w = b.x2 - b.x1, h = b.y2 - b.y1, d = b.z2 - b.z1;
        int seed = Float.floatToIntBits(b.x1 * 31 + b.y1 * 17 + b.z1 * 7 + b.color);
        int c = b.color;
        // enyhe árnyalás az oldalakra -> szebb kocka-forma GUI-ban is
        int top = c, side1 = shade(c, 0.92f), side2 = shade(c, 0.84f), bottom = shade(c, 0.72f);
        Matrix4f m = e.getPositionMatrix();

        // teteje (y1, felfelé = -Y)
        face(vc, e, m, light, top, 0, -1, 0, uv(seed, 1, w, d),
                x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, w, d);
        // alja
        face(vc, e, m, light, bottom, 0, 1, 0, uv(seed, 2, w, d),
                x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, w, d);
        // eleje (-Z)
        face(vc, e, m, light, side1, 0, 0, -1, uv(seed, 3, w, h),
                x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, w, h);
        // hátulja (+Z)
        face(vc, e, m, light, side1, 0, 0, 1, uv(seed, 4, w, h),
                x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, w, h);
        // bal (-X)
        face(vc, e, m, light, side2, -1, 0, 0, uv(seed, 5, d, h),
                x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, d, h);
        // jobb (+X)
        face(vc, e, m, light, side2, 1, 0, 0, uv(seed, 6, d, h),
                x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, d, h);
    }

    /** Pseudo-random kezdő UV a zaj-textúrán, hogy minden lap kicsit más mintát kapjon. */
    private static float[] uv(int seed, int face, float fw, float fh) {
        int hsh = seed * 73856093 ^ face * 19349663;
        hsh ^= (hsh >>> 13);
        int maxU = Math.max(1, (int) (TEX - Math.ceil(Math.min(fw, 32f)) - 1));
        int maxV = Math.max(1, (int) (TEX - Math.ceil(Math.min(fh, 32f)) - 1));
        float u = Math.floorMod(hsh, maxU);
        float v = Math.floorMod(hsh >>> 7, maxV);
        return new float[]{u, v};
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
        vc.vertex(m, x, y, z)
                .color(color)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(e, nx, ny, nz);
    }

    private static int shade(int argb, float f) {
        int a = (argb >>> 24) & 0xFF;
        int r = (int) (((argb >> 16) & 0xFF) * f);
        int g = (int) (((argb >> 8) & 0xFF) * f);
        int b = (int) ((argb & 0xFF) * f);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
