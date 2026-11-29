package com.cubedrip.client.gui;

import com.cubedrip.Cosmetics;
import com.cubedrip.CubeDrip;
import com.cubedrip.client.render.AnimCtx;
import com.cubedrip.client.render.CosmeticModels;
import com.cubedrip.client.render.VoxelModel;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

import java.util.UUID;
import java.util.function.IntUnaryOperator;

/** Rajzoló segédek: vanilla inventory stílus, lekerekített dobozok, kör-maszk, 3D ikonok. */
public final class Gui {

    public static final int PANEL = 0xFFC6C6C6, TEXT = 0xFF404040;
    public static final Identifier NONE_ICON = CubeDrip.id("textures/gui/icon/none.png");

    // ============================================================ vanilla stílus

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        int black = 0xFF000000, light = 0xFFFFFFFF, dark = 0xFF555555;
        c.fill(x + 1, y + 1, x + w - 1, y + h - 1, PANEL);
        c.fill(x + 2, y, x + w - 3, y + 1, black);
        c.fill(x, y + 2, x + 1, y + h - 3, black);
        c.fill(x + w - 1, y + 3, x + w, y + h - 2, black);
        c.fill(x + 3, y + h - 1, x + w - 2, y + h, black);
        c.fill(x + 1, y + 1, x + 2, y + 2, black);
        c.fill(x + w - 3, y + 1, x + w - 2, y + 2, black);
        c.fill(x + w - 2, y + 2, x + w - 1, y + 3, black);
        c.fill(x + 1, y + h - 3, x + 2, y + h - 2, black);
        c.fill(x + 2, y + h - 2, x + 3, y + h - 1, black);
        c.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, black);
        c.fill(x + 2, y + 1, x + w - 3, y + 3, light);
        c.fill(x + 1, y + 2, x + 3, y + h - 3, light);
        c.fill(x + 3, y + h - 3, x + w - 2, y + h - 1, dark);
        c.fill(x + w - 3, y + 3, x + w - 1, y + h - 2, dark);
        c.fill(x + 3, y + 3, x + w - 3, y + h - 3, PANEL);
    }

    public static void slot(DrawContext c, int x, int y) {
        inset(c, x, y, 18, 18, 0xFF8B8B8B);
    }

    public static void inset(DrawContext c, int x, int y, int w, int h, int fill) {
        c.fill(x, y, x + w, y + h, fill);
        c.fill(x, y, x + w - 1, y + 1, 0xFF373737);
        c.fill(x, y, x + 1, y + h - 1, 0xFF373737);
        c.fill(x + 1, y + h - 1, x + w, y + h, 0xFFFFFFFF);
        c.fill(x + w - 1, y + 1, x + w, y + h, 0xFFFFFFFF);
    }

    /** kiemelt (domború) gomb-szerű doboz */
    public static void raised(DrawContext c, int x, int y, int w, int h, int fill) {
        c.fill(x, y, x + w, y + h, fill);
        c.fill(x, y, x + w - 1, y + 1, 0xFFFFFFFF);
        c.fill(x, y, x + 1, y + h - 1, 0xFFFFFFFF);
        c.fill(x + 1, y + h - 1, x + w, y + h, 0xFF555555);
        c.fill(x + w - 1, y + 1, x + w, y + h, 0xFF555555);
    }

    public static void hoverHighlight(DrawContext c, int x, int y) {
        c.fill(x + 1, y + 1, x + 17, y + 17, 0x80FFFFFF);
    }

    public static void frame(DrawContext c, int x, int y, int color) {
        frame(c, x, y, 18, 18, color);
    }

    public static void frame(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y, x + 1, y + h, color);
        c.fill(x + w - 1, y, x + w, y + h, color);
    }

    public static void rarityTint(DrawContext c, int x, int y, Cosmetics.Rarity r) {
        c.fillGradient(x + 1, y + 1, x + 17, y + 17, 0x00000000, (r.color & 0x00FFFFFF) | 0x50000000);
    }

    // ============================================================ modern elemek

    /** Lekerekített téglalap (pixeles lekerekítés). */
    public static void round(DrawContext c, int x1, int y1, int x2, int y2, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
        if (r == 0) {
            c.fill(x1, y1, x2, y2, color);
            return;
        }
        c.fill(x1, y1 + r, x2, y2 - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            c.fill(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, color);
            c.fill(x1 + inset, y2 - i - 1, x2 - inset, y2 - i, color);
        }
    }

    /** Teli kör. */
    public static void circle(DrawContext c, int cx, int cy, int r, int color) {
        for (int i = -r; i < r; i++) {
            double dy = i + 0.5;
            int hw = (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
            c.fill(cx - hw, cy + i, cx + hw, cy + i + 1, color);
        }
    }

    /** A (x,y,d) négyzetből a körön kívüli részt lefesti a háttérszínnel (soronként megadható). */
    public static void circleMask(DrawContext c, int x, int y, int d, IntUnaryOperator bgForY) {
        double r = d / 2.0;
        for (int i = 0; i < d; i++) {
            double dy = i + 0.5 - r;
            int hw = (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
            int bg = bgForY.applyAsInt(y + i);
            int l = (int) Math.round(r - hw);
            if (l > 0) {
                c.fill(x, y + i, x + l, y + i + 1, bg);
                c.fill(x + d - l, y + i, x + d, y + i + 1, bg);
            }
        }
    }

    /** Méretezett szöveg. */
    public static void text(DrawContext c, TextRenderer tr, Text t, float x, float y, float scale, int color, boolean shadow) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(scale, scale, 1f);
        c.drawText(tr, t, 0, 0, color, shadow);
        m.pop();
    }

    public static void text(DrawContext c, TextRenderer tr, OrderedText t, float x, float y, float scale, int color, boolean shadow) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(scale, scale, 1f);
        c.drawText(tr, t, 0, 0, color, shadow);
        m.pop();
    }

    /** Kis 1-színű pixel ikon szövegből ('#' = pixel). */
    public static void pixels(DrawContext c, int x, int y, int color, String... rows) {
        for (int j = 0; j < rows.length; j++) {
            String row = rows[j];
            for (int i = 0; i < row.length(); i++) {
                if (row.charAt(i) == '#') c.fill(x + i, y + j, x + i + 1, y + j + 1, color);
            }
        }
    }

    public static int mix(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255, aa = (a >>> 24);
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255, ba = (b >>> 24);
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    public static int alpha(int color, float a) {
        return ((int) (((color >>> 24) & 255) * a) << 24) | (color & 0x00FFFFFF);
    }

    // ============================================================ skin

    public static SkinTextures skin(UUID id) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null) {
            PlayerEntity p = mc.world.getPlayerByUuid(id);
            if (p instanceof AbstractClientPlayerEntity ap) return ap.getSkinTextures();
        }
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(id);
            if (e != null) return e.getSkinTextures();
        }
        return DefaultSkinHelper.getSkinTextures(id);
    }

    // ============================================================ ikonok

    public static void tex(DrawContext c, Identifier id, int x, int y) {
        c.drawTexture(id, x, y, 0, 0, 16, 16, 16, 16);
    }

    public static void texScaled(DrawContext c, Identifier id, int x, int y, int size) {
        c.drawTexture(id, x, y, size, size, 0, 0, 16, 16, 16, 16);
    }

    public static Identifier iconFor(Cosmetics.Def d) {
        return switch (d.category()) {
            case AURA -> CubeDrip.id("textures/gui/icon/aura/" + d.id() + ".png");
            case EMOTE -> CubeDrip.id("textures/gui/icon/emote/" + d.id() + ".png");
            default -> null;
        };
    }

    /** Régi API (tánckerék): ikon egy 18-as slotba. */
    public static void icon(DrawContext c, Cosmetics.Def d, int x, int y, float time) {
        icon(c, d, x + 9, y + 9, 16, time);
    }

    /** Ikon (cx, cy középponttal, size méretben). Sapka / hát / ruha: forgó 3D modell. */
    public static void icon(DrawContext c, Cosmetics.Def d, int cx, int cy, int size, float time) {
        if (d == null) {
            texScaled(c, NONE_ICON, cx - size / 2, cy - size / 2, size);
            return;
        }
        if (d.category() == Cosmetics.Category.CLOTHING) {
            VoxelModel[] parts = CosmeticModels.clothes(d.id());
            if (parts != null) {
                composite(c, parts, cx, cy, size, time);
                return;
            }
        }
        VoxelModel m = CosmeticModels.get(d.id());
        if (m != null) {
            model(c, m, cx, cy, size, time);
            return;
        }
        Identifier icon = iconFor(d);
        if (icon != null) texScaled(c, icon, cx - size / 2, cy - size / 2, size);
    }

    private static final AnimCtx GUI_CTX = new AnimCtx();

    public static void model(DrawContext c, VoxelModel m, float cx, float cy, float sizePx, float time) {
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(cx, cy, 150f);
        float s = sizePx * 16f / Math.max(4f, m.maxSize());
        ms.scale(s, s, s);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-22f));
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(155f + time * 2.2f));
        ms.translate(-m.centerX() / 16f, -m.centerY() / 16f, -m.centerZ() / 16f);
        m.render(ms, c.getVertexConsumers().getBuffer(VoxelModel.LAYER), 0xF000F0,
                GUI_CTX.set(time, 0, 0, 0, 0, 0, 0, false));
        c.draw();
        ms.pop();
    }

    /** Csontok eltolása (pixel) egy álló karakteren: fej, test, jobb kar, bal kar, jobb láb, bal láb. */
    private static final float[][] BONE_OFFSETS = {{0, 0, 0}, {0, 0, 0}, {-5, 2, 0}, {5, 2, 0}, {-1.9f, 12, 0}, {1.9f, 12, 0}};

    public static void composite(DrawContext c, VoxelModel[] parts, float cx, float cy, float sizePx, float time) {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
        for (int i = 0; i < parts.length; i++) {
            VoxelModel m = parts[i];
            if (m == null || m.isEmpty()) continue;
            float[] o = BONE_OFFSETS[i];
            minX = Math.min(minX, m.minX() + o[0]); maxX = Math.max(maxX, m.maxX() + o[0]);
            minY = Math.min(minY, m.minY() + o[1]); maxY = Math.max(maxY, m.maxY() + o[1]);
            minZ = Math.min(minZ, m.minZ() + o[2]); maxZ = Math.max(maxZ, m.maxZ() + o[2]);
        }
        if (minX == Float.MAX_VALUE) return;
        float size = Math.max(4f, Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ)));
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(cx, cy, 150f);
        float s = sizePx * 16f / size;
        ms.scale(s, s, s);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-15f));
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(160f + time * 2.2f));
        ms.translate(-(minX + maxX) / 32f, -(minY + maxY) / 32f, -(minZ + maxZ) / 32f);
        var vc = c.getVertexConsumers().getBuffer(VoxelModel.LAYER);
        AnimCtx ctx = GUI_CTX.set(time, 0, 0, 0, 0, 0, 0, false);
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] == null) continue;
            float[] o = BONE_OFFSETS[i];
            ms.push();
            ms.translate(o[0] / 16f, o[1] / 16f, o[2] / 16f);
            parts[i].render(ms, vc, 0xF000F0, ctx);
            ms.pop();
        }
        c.draw();
        ms.pop();
    }

    public static float time(float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.player != null ? mc.player.age + delta : 0f;
    }

    private Gui() {}
}
