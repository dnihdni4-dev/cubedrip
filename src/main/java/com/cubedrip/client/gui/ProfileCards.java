package com.cubedrip.client.gui;

import com.cubedrip.Cosmetics;
import com.cubedrip.SocialProfile;
import com.cubedrip.client.ClientCosmetics;
import com.cubedrip.client.render.CosmeticModels;
import com.cubedrip.client.render.VoxelModel;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.UUID;

/**
 * Discord és Telegram kinézetű névjegykártyák rajzolása. A kártyák 200 GUI-pixel szélesek,
 * a magasságot a draw függvény adja vissza. "Gombok" helyei a HIT tömbben (Message gomb).
 */
public final class ProfileCards {

    public static final int WIDTH = 200;

    /** Utolsó rajzolás "Message" területe: x1, y1, x2, y2 (képernyő koordináta). */
    public static final int[] MESSAGE_HIT = new int[4];

    // ---- Discord színek
    private static final int DC_BG = 0xFF232428, DC_INNER = 0xFF111214, DC_TEXT = 0xFFF2F3F5, DC_SUB = 0xFFB5BAC1,
            DC_INPUT = 0xFF383A40, DC_CHIP = 0xFF2B2D31;
    private static final int[] DC_STATUS = {0xFF23A55A, 0xFFF0B232, 0xFFF23F43, 0xFF80848E};

    // ---- Telegram színek
    private static final int TG_BG = 0xFF17212B, TG_SEP = 0xFF0E1621, TG_TEXT = 0xFFFFFFFF, TG_SUB = 0xFF6D7F8F,
            TG_BLUE = 0xFF5EB5F7, TG_RED = 0xFFEC3942;

    public static final String[] DC_STATUS_NAMES = {"Online", "Idle", "Do Not Disturb", "Invisible"};
    public static final String[] TG_STATUS_NAMES = {"online", "last seen recently", "last seen within a week", "last seen a long time ago"};

    public static int height(TextRenderer tr, SocialProfile p) {
        return switch (p.platform()) {
            case TELEGRAM -> telegramHeight(tr, p);
            case DISCORD -> discordHeight(tr, p);
            default -> 96;
        };
    }

    public static int draw(DrawContext c, TextRenderer tr, int x, int y, UUID id, String mcName, SocialProfile p, float time) {
        return switch (p.platform()) {
            case TELEGRAM -> telegram(c, tr, x, y, id, mcName, p);
            case DISCORD -> discord(c, tr, x, y, id, mcName, p, time);
            default -> empty(c, tr, x, y, id, mcName);
        };
    }

    private static String nameOf(SocialProfile p, String mcName) {
        return p.displayName().isBlank() ? (p.username().isBlank() ? mcName : p.username()) : p.displayName();
    }

    // ================================================================ DISCORD

    private static int discordHeight(TextRenderer tr, SocialProfile p) {
        int h = 60 + 26 + 12 + 12 + 18;
        if (!p.bio().isBlank()) h += 14 + Math.min(4, tr.wrapLines(Text.literal(p.bio()), WIDTH - 32).size()) * 10;
        if (!p.tag1().isBlank() || !p.tag2().isBlank()) h += 18;
        return h + 34;
    }

    private static int discord(DrawContext c, TextRenderer tr, int x, int y, UUID id, String mcName, SocialProfile p, float time) {
        int w = WIDTH, h = discordHeight(tr, p);
        Gui.round(c, x - 1, y - 1, x + w + 1, y + h + 1, 8, 0xFF0A0A0B);   // árnyék-keret
        Gui.round(c, x, y, x + w, y + h, 8, DC_BG);
        // banner
        int bannerH = 60;
        Gui.round(c, x, y, x + w, y + bannerH, 8, p.banner());
        c.fill(x, y + bannerH - 8, x + w, y + bannerH, p.banner());
        c.fillGradient(x, y + bannerH / 2, x + w, y + bannerH, 0x00000000, 0x30000000);
        // jobb felső ikonok (barát hozzáadás + ...)
        Gui.circle(c, x + w - 34, y + 14, 8, 0x99000000);
        Gui.circle(c, x + w - 14, y + 14, 8, 0x99000000);
        Gui.pixels(c, x + w - 38, y + 10, 0xFFFFFFFF, "..#.....", ".###....", "..#..#..", ".###.###", "#####.#.", "#####...", "........");
        Gui.pixels(c, x + w - 18, y + 13, 0xFFFFFFFF, "#.#.#", "#.#.#");

        // avatar (a skin arca) kör alakban, kerettel
        int d = 44, ax = x + 12, ay = y + bannerH - 24;
        Gui.circle(c, ax + d / 2, ay + d / 2, d / 2 + 4, DC_BG);
        SkinTextures skin = Gui.skin(id);
        PlayerSkinDrawer.draw(c, skin, ax, ay, d);
        int bannerBottom = y + bannerH;
        Gui.circleMask(c, ax, ay, d, yy -> yy < bannerBottom ? p.banner() : DC_BG);
        // avatar dekoráció = a viselt sapka
        String hat = ClientCosmetics.loadoutOf(id).hat();
        VoxelModel hm = CosmeticModels.get(hat);
        if (hm != null) Gui.model(c, hm, ax + d / 2f + 12, ay + 4, 20, time);
        // státusz pötty
        int sx = ax + d - 6, sy = ay + d - 6;
        Gui.circle(c, sx, sy, 8, DC_BG);
        Gui.circle(c, sx, sy, 5, DC_STATUS[Math.floorMod(p.status(), 4)]);
        if (p.status() == 1) Gui.circle(c, sx - 2, sy - 2, 3, DC_BG);
        if (p.status() == 2) c.fill(sx - 3, sy - 1, sx + 3, sy + 1, DC_BG);
        if (p.status() == 3) Gui.circle(c, sx, sy, 2, DC_BG);

        int ty = ay + d + 8;
        Gui.text(c, tr, Text.literal(nameOf(p, mcName)).formatted(Formatting.BOLD), x + 14, ty, 1.35f, DC_TEXT, false);
        ty += 16;
        c.drawText(tr, Text.literal(p.username().isBlank() ? mcName.toLowerCase() : p.username()), x + 14, ty, DC_SUB, false);
        ty += 12;
        // közös szerverek
        Gui.round(c, x + 14, ty, x + 20, ty + 6, 2, 0xFF5865F2);
        Gui.round(c, x + 18, ty, x + 24, ty + 6, 2, 0xFF3BA55C);
        c.drawText(tr, Text.literal("1 Mutual Server"), x + 28, ty - 1, DC_SUB, false);
        ty += 12;
        // címkék (szerepek)
        if (!p.tag1().isBlank() || !p.tag2().isBlank()) {
            int cx = x + 14;
            for (int i = 0; i < 2; i++) {
                String tag = i == 0 ? p.tag1() : p.tag2();
                if (tag.isBlank()) continue;
                int col = i == 0 ? p.tag1Color() : p.tag2Color();
                int tw = tr.getWidth(tag) + 18;
                Gui.round(c, cx, ty, cx + tw, ty + 13, 4, DC_CHIP);
                Gui.circle(c, cx + 7, ty + 6, 3, col);
                c.drawText(tr, Text.literal(tag), cx + 13, ty + 3, 0xFFDBDEE1, false);
                cx += tw + 4;
            }
            ty += 18;
        }
        // About Me
        if (!p.bio().isBlank()) {
            Gui.round(c, x + 10, ty, x + w - 10, ty + 12 + Math.min(4, tr.wrapLines(Text.literal(p.bio()), w - 32).size()) * 10, 6, DC_INNER);
            c.drawText(tr, Text.literal("About Me").formatted(Formatting.BOLD), x + 16, ty + 4, DC_SUB, false);
            ty += 14;
            List<OrderedText> lines = tr.wrapLines(Text.literal(p.bio()), w - 32);
            for (int i = 0; i < Math.min(4, lines.size()); i++) {
                c.drawText(tr, lines.get(i), x + 16, ty + i * 10, DC_TEXT, false);
            }
            ty += Math.min(4, lines.size()) * 10 + 4;
        }
        // üzenet mező
        int iy = y + h - 26;
        Gui.round(c, x + 10, iy, x + w - 10, iy + 18, 6, DC_INPUT);
        String ph = "Message @" + tr.trimToWidth(nameOf(p, mcName), w - 70);
        c.drawText(tr, Text.literal(ph), x + 18, iy + 5, 0xFF949BA4, false);
        Gui.circle(c, x + w - 22, iy + 9, 5, 0xFFB5BAC1);
        Gui.pixels(c, x + w - 25, iy + 7, 0xFF383A40, "#.#..", ".....", "#...#", ".###.");
        hit(x + 10, iy, x + w - 10, iy + 18);
        return h;
    }

    // ================================================================ TELEGRAM

    private static int telegramHeight(TextRenderer tr, SocialProfile p) {
        int h = 116 + 34;
        h += 18 + (p.bio().isBlank() ? 0 : Math.min(4, tr.wrapLines(Text.literal(p.bio()), WIDTH - 24).size()) * 10 + 12);
        if (!p.link().isBlank()) h += 10;
        h += 26 + 18 + 8 + 20;
        return h;
    }

    private static int telegram(DrawContext c, TextRenderer tr, int x, int y, UUID id, String mcName, SocialProfile p) {
        int w = WIDTH, h = telegramHeight(tr, p);
        c.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF0A0F14);
        c.fill(x, y, x + w, y + h, TG_BG);
        // fejléc színátmenettel
        int headH = 116;
        c.fillGradient(x, y, x + w, y + headH, p.banner(), Gui.mix(p.banner(), 0xFF000000, 0.45f));
        for (int i = 0; i < 6; i++) {   // halvány minta a fejlécben
            for (int j = 0; j < 3; j++) {
                Gui.circle(c, x + 16 + i * 34 + (j % 2) * 17, y + 14 + j * 22, 4, 0x18FFFFFF);
            }
        }
        // bezárás X
        Gui.pixels(c, x + w - 14, y + 7, 0xFFFFFFFF, "#.....#", ".#...#.", "..#.#..", "...#...", "..#.#..", ".#...#.", "#.....#");

        int d = 46, ax = x + (w - d) / 2, ay = y + 12;
        PlayerSkinDrawer.draw(c, Gui.skin(id), ax, ay, d);
        int base = p.banner(), dark = Gui.mix(p.banner(), 0xFF000000, 0.45f);
        int top = y, height = headH;
        Gui.circleMask(c, ax, ay, d, yy -> Gui.mix(base, dark, Math.max(0f, Math.min(1f, (yy - top) / (float) height))));

        String name = nameOf(p, mcName);
        String uname = p.username().isBlank() ? "" : " | @" + p.username().replace("@", "");
        Text title = Text.literal(name + uname).formatted(Formatting.BOLD);
        int tw = tr.getWidth(title) + (p.premium() ? 10 : 0);
        int tx = x + (w - tw) / 2;
        c.drawText(tr, title, tx, ay + d + 6, TG_TEXT, true);
        if (p.premium()) {
            Gui.pixels(c, tx + tw - 8, ay + d + 6, 0xFFFFFFFF, "...#...", "..###..", "#######", ".#####.", "..###..", ".##.##.", ".#...#.");
        }
        String status = TG_STATUS_NAMES[Math.floorMod(p.status(), 4)];
        int stw = tr.getWidth(status) + 10;
        int sx = x + (w - stw) / 2;
        Gui.round(c, sx, ay + d + 17, sx + 7, ay + d + 25, 2, 0x55FFFFFF);
        c.drawText(tr, Text.literal(status), sx + 10, ay + d + 18, p.status() == 0 ? 0xFFB8E1FF : 0xFFD0D8E0, false);

        // 4 gomb
        String[] labels = {"Message", "Mute", "Call", "More"};
        int bw = (w - 20 - 12) / 4, by = y + headH - 4 + 10;
        for (int i = 0; i < 4; i++) {
            int bx = x + 10 + i * (bw + 4);
            Gui.round(c, bx, by, bx + bw, by + 26, 4, 0x33FFFFFF);
            int ix = bx + bw / 2 - 4;
            switch (i) {
                case 0 -> Gui.pixels(c, ix, by + 4, 0xFFFFFFFF, ".#######.", "#########", "#########", "#########", ".#######.", "..##.....", ".#.......");
                case 1 -> Gui.pixels(c, ix, by + 4, 0xFFFFFFFF, "....#....", "..#####..", ".#######.", ".#######.", "#########", "....#....", ".........");
                case 2 -> Gui.pixels(c, ix, by + 4, 0xFFFFFFFF, "##.......", "###......", ".##......", "..##.....", "...####..", "....#####", "......##.");
                default -> Gui.pixels(c, ix, by + 7, 0xFFFFFFFF, "##.##.##", "##.##.##");
            }
            int lw = tr.getWidth(labels[i]);
            Gui.text(c, tr, Text.literal(labels[i]), bx + (bw - lw * 0.75f) / 2f, by + 16, 0.75f, 0xFFFFFFFF, false);
            if (i == 0) hit(bx, by, bx + bw, by + 26);
        }

        int ty = y + headH + 34;
        c.fill(x, ty, x + w, ty + 6, TG_SEP);
        ty += 12;
        if (!p.bio().isBlank()) {
            List<OrderedText> lines = tr.wrapLines(Text.literal(p.bio()), w - 24);
            for (int i = 0; i < Math.min(4, lines.size()); i++) c.drawText(tr, lines.get(i), x + 12, ty + i * 10, TG_TEXT, false);
            ty += Math.min(4, lines.size()) * 10;
            if (!p.link().isBlank()) {
                c.drawText(tr, Text.literal(tr.trimToWidth(p.link(), w - 24)), x + 12, ty, TG_BLUE, false);
                ty += 10;
            }
            Gui.text(c, tr, Text.literal("Bio"), x + 12, ty + 1, 0.85f, TG_SUB, false);
            ty += 12;
        } else if (!p.link().isBlank()) {
            c.drawText(tr, Text.literal(tr.trimToWidth(p.link(), w - 24)), x + 12, ty, TG_BLUE, false);
            ty += 10;
        }
        ty += 6;
        c.drawText(tr, Text.literal("@" + (p.username().isBlank() ? mcName : p.username().replace("@", ""))), x + 12, ty, TG_TEXT, false);
        Gui.text(c, tr, Text.literal("Username"), x + 12, ty + 11, 0.85f, TG_SUB, false);
        Gui.pixels(c, x + w - 22, ty + 2, TG_BLUE, "###.#.###", "#.#...#.#", "###.#.###", ".........", "#.#.###.#", "...#...#.", "###.#.#.#", "#.#.#....", "###..##.#");
        ty += 26;
        c.drawText(tr, Text.literal("ADD TO CONTACTS").formatted(Formatting.BOLD), x + 12, ty, TG_BLUE, false);
        ty += 18;
        c.fill(x, ty - 4, x + w, ty + 2, TG_SEP);
        ty += 8;
        Gui.pixels(c, x + 12, ty, TG_RED, ".#.#.#.", ".#.#.#.", "##.#.#.", "#######", "#######", ".#####.", "..###..");
        c.drawText(tr, Text.literal("Block user"), x + 28, ty, TG_RED, false);
        return h;
    }

    // ================================================================ nincs összekapcsolva

    private static int empty(DrawContext c, TextRenderer tr, int x, int y, UUID id, String mcName) {
        int w = WIDTH, h = 96;
        Gui.panel(c, x, y, w, h);
        PlayerSkinDrawer.draw(c, Gui.skin(id), x + 10, y + 10, 32);
        c.drawText(tr, Text.literal(mcName).formatted(Formatting.BOLD), x + 50, y + 14, Gui.TEXT, false);
        c.drawText(tr, Text.literal("Nincs összekapcsolt profil"), x + 50, y + 26, 0xFF606060, false);
        List<OrderedText> lines = tr.wrapLines(Text.literal("A K menü \"Profil\" fülén kapcsolhatod össze a Discordod vagy Telegramod."), w - 20);
        for (int i = 0; i < Math.min(3, lines.size()); i++) c.drawText(tr, lines.get(i), x + 10, y + 50 + i * 10, Gui.TEXT, false);
        hit(0, 0, 0, 0);
        return h;
    }

    private static void hit(int x1, int y1, int x2, int y2) {
        MESSAGE_HIT[0] = x1;
        MESSAGE_HIT[1] = y1;
        MESSAGE_HIT[2] = x2;
        MESSAGE_HIT[3] = y2;
    }

    @SuppressWarnings("unused")
    private static Cosmetics.Def def(String id) {
        return Cosmetics.get(id);
    }

    private ProfileCards() {}
}
