package com.cubedrip.client.gui;

import com.cubedrip.Cosmetics;
import com.cubedrip.CubeDrip;
import com.cubedrip.client.render.CosmeticModels;
import com.cubedrip.client.render.SwordSkins;
import com.cubedrip.client.render.VoxelModel;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Vanilla inventory kinézetű rajzoló segédek + ikonok (3D forgó modellek a slotokban). */
public final class Gui {

    public static final int PANEL = 0xFFC6C6C6, TEXT = 0xFF404040;
    public static final Identifier NONE_ICON = CubeDrip.id("textures/gui/icon/none.png");

    /** Vanilla inventory-szerű panel: fekete keret lekerekített sarkokkal, fehér/szürke 3D perem. */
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

    /** 18x18-as vanilla slot. */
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

    public static void hoverHighlight(DrawContext c, int x, int y) {
        c.fill(x + 1, y + 1, x + 17, y + 17, 0x80FFFFFF);
    }

    /** Felszerelt / kiválasztott keret a ritkaság színével. */
    public static void frame(DrawContext c, int x, int y, int color) {
        c.fill(x, y, x + 18, y + 1, color);
        c.fill(x, y + 17, x + 18, y + 18, color);
        c.fill(x, y, x + 1, y + 18, color);
        c.fill(x + 17, y, x + 18, y + 18, color);
    }

    /** Ritkaság színű halvány háttér a slotban (mint egy Fortnite kártya, csak kockás). */
    public static void rarityTint(DrawContext c, int x, int y, Cosmetics.Rarity r) {
        int col = (r.color & 0x00FFFFFF) | 0x50000000;
        c.fillGradient(x + 1, y + 1, x + 17, y + 17, 0x00000000, col);
    }

    public static void tex(DrawContext c, Identifier id, int x, int y) {
        c.drawTexture(id, x, y, 0, 0, 16, 16, 16, 16);
    }

    public static Identifier iconFor(Cosmetics.Def d) {
        return switch (d.category()) {
            case SWORD -> SwordSkins.texture(d.id());
            case AURA -> CubeDrip.id("textures/gui/icon/aura/" + d.id() + ".png");
            case EMOTE -> CubeDrip.id("textures/gui/icon/emote/" + d.id() + ".png");
            default -> null;
        };
    }

    /** Ikon egy slotba (x,y = slot bal felső sarka). Sapka / hát: forgó 3D modell. */
    public static void icon(DrawContext c, Cosmetics.Def d, int x, int y, float time) {
        if (d == null) {
            tex(c, NONE_ICON, x + 1, y + 1);
            return;
        }
        VoxelModel m = CosmeticModels.get(d.id());
        if (m != null) {
            model(c, m, x + 9, y + 9, 15f, time);
            return;
        }
        Identifier icon = iconFor(d);
        if (icon != null) tex(c, icon, x + 1, y + 1);
    }

    public static void model(DrawContext c, VoxelModel m, float cx, float cy, float sizePx, float time) {
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(cx, cy, 150f);
        float s = sizePx * 16f / Math.max(4f, m.maxSize());
        ms.scale(s, s, s);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-22f));
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(155f + time * 2.2f));
        ms.translate(-m.centerX() / 16f, -m.centerY() / 16f, -m.centerZ() / 16f);
        m.render(ms, c.getVertexConsumers().getBuffer(VoxelModel.LAYER), 0xF000F0, time, 0f);
        c.draw();
        ms.pop();
    }

    public static float time(float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.player != null ? mc.player.age + delta : 0f;
    }

    private Gui() {}
}
