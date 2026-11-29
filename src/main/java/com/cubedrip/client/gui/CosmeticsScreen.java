package com.cubedrip.client.gui;

import com.cubedrip.Cosmetics;
import com.cubedrip.Cosmetics.Category;
import com.cubedrip.Cosmetics.Def;
import com.cubedrip.CubeDrip;
import com.cubedrip.Loadout;
import com.cubedrip.client.ClientCosmetics;
import com.cubedrip.client.anim.EmoteManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * A fő Cosmetics menü - vanilla inventory kinézet: fülek felül (mint a kreatív menüben),
 * bal oldalt a karaktered (élőben mutatja a sapkát / táncot), mellette a felszerelt slotok,
 * jobbra a gyűjtemény rácsa, alul a leírás.
 */
public class CosmeticsScreen extends Screen {

    private enum Tab {
        HATS(Category.HAT, "Fejfedők", "hats"),
        SWORDS(Category.SWORD, "Kardkinézetek", "swords"),
        BACK(Category.BACK, "Hát-kiegészítők", "back"),
        AURAS(Category.AURA, "Aurák", "auras"),
        EMOTES(Category.EMOTE, "Táncok", "emotes"),
        OUTFITS(null, "Kinézeteim", "outfits");

        final Category cat;
        final String title;
        final Identifier icon;

        Tab(Category cat, String title, String icon) {
            this.cat = cat;
            this.title = title;
            this.icon = CubeDrip.id("textures/gui/icon/tab/" + icon + ".png");
        }
    }

    private static final int W = 250, H = 178, COLS = 8;
    private static final int TAB_W = 28, TAB_H = 28;
    private static final Category[] EQUIP = {Category.HAT, Category.SWORD, Category.BACK, Category.AURA};
    private static final String[] EQUIP_NAMES = {"Fejfedő", "Kard", "Hát", "Aura"};

    private static Tab tab = Tab.HATS;
    private static int selectedOutfit = 0;

    private int left, top;
    private TextFieldWidget nameField;
    private String toast = null;
    private int toastTicks = 0;

    public CosmeticsScreen() {
        super(Text.literal("CubeDrip Cosmetics"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2 + TAB_H / 2;
        nameField = null;
        if (tab == Tab.OUTFITS) {
            int gx = left + 98;
            nameField = new TextFieldWidget(textRenderer, gx, top + 56, 144, 14, Text.literal("Név"));
            nameField.setMaxLength(20);
            nameField.setText(ClientCosmetics.outfit(selectedOutfit).name());
            nameField.setChangedListener(s -> ClientCosmetics.renameOutfit(selectedOutfit, s));
            addDrawableChild(nameField);

            addDrawableChild(ButtonWidget.builder(Text.literal("Mentés ide"), b -> {
                ClientCosmetics.saveOutfit(selectedOutfit, nameField.getText(), ClientCosmetics.mine());
                showToast("Elmentve: " + ClientCosmetics.outfit(selectedOutfit).name());
            }).dimensions(gx, top + 94, 70, 16).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("Felvesz"), b -> {
                ClientCosmetics.setMine(ClientCosmetics.outfit(selectedOutfit).loadout());
                showToast("Felvetted: " + ClientCosmetics.outfit(selectedOutfit).name());
            }).dimensions(gx + 74, top + 94, 70, 16).build());
        }
    }

    @Override
    public boolean shouldPause() {
        return false; // hogy a karakter élőben táncoljon az előnézetben
    }

    @Override
    public void removed() {
        ClientCosmetics.save();
    }

    @Override
    public void tick() {
        if (toastTicks > 0) toastTicks--;
    }

    private void showToast(String s) {
        toast = s;
        toastTicks = 50;
    }

    // ================================================================ rajzolás

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        // inaktív fülek a panel mögött
        for (Tab t : Tab.values()) if (t != tab) drawTab(ctx, t, false, mouseX, mouseY);
        Gui.panel(ctx, left, top, W, H);
        drawTab(ctx, tab, true, mouseX, mouseY);
    }

    private int tabX(Tab t) {
        return left + 3 + t.ordinal() * (TAB_W + 1);
    }

    private void drawTab(DrawContext ctx, Tab t, boolean selected, int mx, int my) {
        int x = tabX(t), y = top - TAB_H + 3;
        int h = selected ? TAB_H + 1 : TAB_H - 2;
        int yy = selected ? y : y + 3;
        int fill = selected ? Gui.PANEL : 0xFFA9A9A9;
        ctx.fill(x + 1, yy + 1, x + TAB_W - 1, yy + h, fill);
        ctx.fill(x + 2, yy, x + TAB_W - 2, yy + 1, 0xFF000000);
        ctx.fill(x, yy + 2, x + 1, yy + h, 0xFF000000);
        ctx.fill(x + TAB_W - 1, yy + 2, x + TAB_W, yy + h, 0xFF000000);
        ctx.fill(x + 1, yy + 1, x + 2, yy + 2, 0xFF000000);
        ctx.fill(x + TAB_W - 2, yy + 1, x + TAB_W - 1, yy + 2, 0xFF000000);
        ctx.fill(x + 2, yy + 1, x + TAB_W - 2, yy + 3, selected ? 0xFFFFFFFF : 0xFFC8C8C8);
        ctx.fill(x + 1, yy + 2, x + 3, yy + h, selected ? 0xFFFFFFFF : 0xFFC8C8C8);
        ctx.fill(x + TAB_W - 3, yy + 3, x + TAB_W - 1, yy + h, selected ? 0xFF555555 : 0xFF6E6E6E);
        if (selected) ctx.fill(x + 3, top, x + TAB_W - 3, top + 4, Gui.PANEL); // összenő a panellel
        Gui.tex(ctx, t.icon, x + 6, yy + (selected ? 7 : 6));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        float time = Gui.time(delta);
        List<Text> tooltip = null;

        ctx.drawText(textRenderer, Text.literal(tab.title), left + 8, top + 6, Gui.TEXT, false);
        Text brand = Text.literal("CubeDrip").formatted(Formatting.DARK_GRAY);
        ctx.drawText(textRenderer, brand, left + W - 8 - textRenderer.getWidth(brand), top + 6, 0xFF606060, false);

        // ---- karakter előnézet (mint az inventoryban, csak sötét "színpad" háttérrel)
        int px = left + 8, py = top + 18, pw = 64, ph = 90;
        Gui.inset(ctx, px, py, pw, ph, 0xFF000000);
        ctx.fillGradient(px + 1, py + 1, px + pw - 1, py + ph - 1, 0xFF2B2B3A, 0xFF0E0E14);
        if (client != null && client.player != null) {
            InventoryScreen.drawEntity(ctx, px + 1, py + 1, px + pw - 1, py + ph - 1, 34, 0.0625f,
                    mouseX, mouseY, client.player);
        }
        String dancing = client != null && client.player != null ? EmoteManager.current(client.player) : null;
        if (dancing != null) {
            Def d = Cosmetics.get(dancing);
            if (d != null) {
                Text t = Text.literal("♪ " + d.name());
                ctx.drawText(textRenderer, t, px + (pw - textRenderer.getWidth(t)) / 2, py + ph - 10, 0xFFFFE680, true);
            }
        }

        // ---- felszerelt slotok (mint a páncél slotok)
        Loadout mine = ClientCosmetics.mine();
        for (int i = 0; i < EQUIP.length; i++) {
            int sx = left + 76, sy = top + 18 + i * 18;
            Gui.slot(ctx, sx, sy);
            Def d = Cosmetics.get(mine.get(EQUIP[i]));
            if (d != null) {
                Gui.rarityTint(ctx, sx, sy, d.rarity());
                Gui.icon(ctx, d, sx, sy, time);
            } else {
                ctx.drawText(textRenderer, Text.literal(EQUIP_NAMES[i].substring(0, 1)), sx + 6, sy + 5, 0xFF5A5A5A, false);
            }
            if (tab.cat == EQUIP[i]) Gui.frame(ctx, sx, sy, 0xFFFFFFFF);
            if (in(mouseX, mouseY, sx, sy, 18, 18)) {
                Gui.hoverHighlight(ctx, sx, sy);
                tooltip = new ArrayList<>();
                tooltip.add(Text.literal(EQUIP_NAMES[i]).formatted(Formatting.GRAY));
                tooltip.add(d == null ? Text.literal("Üres").formatted(Formatting.DARK_GRAY)
                        : Text.literal(d.name()).withColor(d.rarity().color));
                tooltip.add(Text.literal("Kattints a fülhöz ugráshoz").formatted(Formatting.DARK_GRAY));
            }
        }
        // tánc gomb ikon az equip oszlop alatt: megállítás
        if (dancing != null) {
            int sx = left + 76, sy = top + 18 + 4 * 18 + 2;
            Gui.slot(ctx, sx, sy);
            ctx.drawText(textRenderer, Text.literal("■"), sx + 6, sy + 5, 0xFFE04040, false);
            if (in(mouseX, mouseY, sx, sy, 18, 18)) {
                Gui.hoverHighlight(ctx, sx, sy);
                tooltip = List.of(Text.literal("Tánc leállítása").formatted(Formatting.RED));
            }
        }

        Def hovered = null;
        if (tab == Tab.OUTFITS) {
            List<Text> t = renderOutfits(ctx, mouseX, mouseY, time);
            if (t != null) tooltip = t;
        } else {
            // ---- gyűjtemény rács
            List<Def> items = entries();
            int gx = left + 98, gy = top + 18;
            int rows = 5;
            for (int i = 0; i < COLS * rows; i++) {
                int sx = gx + (i % COLS) * 18, sy = gy + (i / COLS) * 18;
                Gui.slot(ctx, sx, sy);
                if (i >= items.size()) continue;
                Def d = items.get(i);
                if (d != null) Gui.rarityTint(ctx, sx, sy, d.rarity());
                Gui.icon(ctx, d, sx, sy, time);
                boolean equipped = tab.cat != Category.EMOTE
                        && (d == null ? mine.get(tab.cat).isEmpty() : d.id().equals(mine.get(tab.cat)));
                if (tab.cat == Category.EMOTE && d != null && d.id().equals(dancing)) equipped = true;
                if (equipped) Gui.frame(ctx, sx, sy, d == null ? 0xFFFFFFFF : d.rarity().color);
                if (tab.cat == Category.EMOTE && d != null && ClientCosmetics.isFavorite(d.id())) {
                    ctx.drawText(textRenderer, Text.literal("★"), sx + 11, sy + 1, 0xFFFFD84A, true);
                }
                if (in(mouseX, mouseY, sx, sy, 18, 18)) {
                    Gui.hoverHighlight(ctx, sx, sy);
                    hovered = d;
                    tooltip = tooltipFor(d);
                }
            }
            int count = items.size() - (tab.cat == Category.EMOTE ? 0 : 1);
            Text c = Text.literal(count + " db");
            ctx.drawText(textRenderer, c, gx + COLS * 18 - textRenderer.getWidth(c), top + 6, 0xFF707070, false);
        }

        // ---- leírás doboz alul
        renderInfo(ctx, hovered);

        if (toastTicks > 0 && toast != null) {
            int tw = textRenderer.getWidth(toast) + 10;
            int tx = left + (W - tw) / 2, ty = top + H + 4;
            ctx.fill(tx, ty, tx + tw, ty + 14, 0xC0000000);
            ctx.drawText(textRenderer, Text.literal(toast), tx + 5, ty + 3, 0xFF7CFC7C, false);
        }

        // ---- fül tooltip
        for (Tab t : Tab.values()) {
            if (in(mouseX, mouseY, tabX(t), top - TAB_H + 3, TAB_W, TAB_H - 3)) {
                tooltip = List.of(Text.literal(t.title));
            }
        }

        if (tooltip != null) ctx.drawTooltip(textRenderer, tooltip, mouseX, mouseY);
    }

    private void renderInfo(DrawContext ctx, Def hovered) {
        int ix = left + 8, iy = top + 114, iw = W - 16;
        Def show = hovered;
        if (show == null && tab.cat != null && tab.cat != Category.EMOTE) {
            show = Cosmetics.get(ClientCosmetics.mine().get(tab.cat));
        }
        Gui.inset(ctx, ix, iy, iw, H - 114 - 8, 0xFFB4B4B4);
        int ty = iy + 5;
        if (tab == Tab.OUTFITS) {
            line(ctx, "Állítsd össze a kinézeted a többi fülön,", ix + 5, ty);
            line(ctx, "majd mentsd el ide egy slotba. Később", ix + 5, ty + 10);
            line(ctx, "egy kattintással újra felveheted!", ix + 5, ty + 20);
            line(ctx, "5 mentési hely • a név átírható", ix + 5, ty + 36, 0xFF606060);
            return;
        }
        if (show != null) {
            ctx.drawText(textRenderer, Text.literal(show.name()), ix + 5, ty, show.rarity().color, true);
            Text rar = Text.literal(show.rarity().label);
            ctx.drawText(textRenderer, rar, ix + iw - 5 - textRenderer.getWidth(rar), ty, show.rarity().color, false);
            List<OrderedText> lines = textRenderer.wrapLines(Text.literal(show.desc()), iw - 10);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                ctx.drawText(textRenderer, lines.get(i), ix + 5, ty + 12 + i * 10, Gui.TEXT, false);
            }
        } else {
            line(ctx, tab.cat == Category.EMOTE ? "Válassz egy táncot!" : "Nincs semmi felszerelve.", ix + 5, ty);
        }
        String hint = tab.cat == Category.EMOTE
                ? "Bal klikk: tánc • Jobb klikk: ★ kerékre (B)"
                : "Kattints rá a felvételhez • ✕ = leveszed";
        line(ctx, hint, ix + 5, ty + 36, 0xFF606060);
    }

    private void line(DrawContext ctx, String s, int x, int y) {
        line(ctx, s, x, y, Gui.TEXT);
    }

    private void line(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawText(textRenderer, Text.literal(s), x, y, color, false);
    }

    private List<Text> renderOutfits(DrawContext ctx, int mx, int my, float time) {
        List<Text> tip = null;
        int gx = left + 98, gy = top + 18;
        ctx.drawText(textRenderer, Text.literal("Mentési helyek"), gx, gy, Gui.TEXT, false);
        for (int i = 0; i < ClientCosmetics.OUTFIT_SLOTS; i++) {
            int sx = gx + i * 22, sy = gy + 11;
            Gui.slot(ctx, sx, sy);
            ClientCosmetics.Outfit o = ClientCosmetics.outfit(i);
            Def hat = Cosmetics.get(o.loadout().hat());
            if (hat != null) Gui.icon(ctx, hat, sx, sy, time);
            Text num = Text.literal(String.valueOf(i + 1));
            ctx.drawText(textRenderer, num, sx + 17 - textRenderer.getWidth(num), sy + 9, 0xFFFFFFFF, true);
            if (i == selectedOutfit) Gui.frame(ctx, sx, sy, 0xFFFFD84A);
            if (in(mx, my, sx, sy, 18, 18)) {
                Gui.hoverHighlight(ctx, sx, sy);
                tip = outfitTooltip(o);
            }
        }
        ctx.drawText(textRenderer, Text.literal("Név:"), gx, top + 48, Gui.TEXT, false);

        // a kiválasztott outfit tartalma
        ClientCosmetics.Outfit sel = ClientCosmetics.outfit(selectedOutfit);
        ctx.drawText(textRenderer, Text.literal("Tartalma:"), gx, top + 77, Gui.TEXT, false);
        for (int i = 0; i < EQUIP.length; i++) {
            int sx = gx + 50 + i * 20, sy = top + 72;
            Gui.slot(ctx, sx, sy);
            Def d = Cosmetics.get(sel.loadout().get(EQUIP[i]));
            if (d != null) {
                Gui.rarityTint(ctx, sx, sy, d.rarity());
                Gui.icon(ctx, d, sx, sy, time);
                if (in(mx, my, sx, sy, 18, 18)) tip = tooltipFor(d);
            }
        }
        return tip;
    }

    private List<Text> outfitTooltip(ClientCosmetics.Outfit o) {
        List<Text> t = new ArrayList<>();
        t.add(Text.literal(o.name()).formatted(Formatting.YELLOW));
        for (int i = 0; i < EQUIP.length; i++) {
            Def d = Cosmetics.get(o.loadout().get(EQUIP[i]));
            t.add(Text.literal(EQUIP_NAMES[i] + ": ").formatted(Formatting.GRAY)
                    .append(d == null ? Text.literal("-").formatted(Formatting.DARK_GRAY)
                            : Text.literal(d.name()).withColor(d.rarity().color)));
        }
        return t;
    }

    private List<Text> tooltipFor(Def d) {
        List<Text> t = new ArrayList<>();
        if (d == null) {
            t.add(Text.literal("Nincs").formatted(Formatting.WHITE));
            t.add(Text.literal("Leveszed, ami ebben a slotban van").formatted(Formatting.GRAY));
            return t;
        }
        t.add(Text.literal(d.name()).withColor(d.rarity().color));
        t.add(Text.literal(d.rarity().label).withColor(d.rarity().color).formatted(Formatting.ITALIC));
        t.add(Text.literal(d.desc()).formatted(Formatting.GRAY));
        return t;
    }

    /** A rács elemei: az első a "Nincs" (null), kivéve a táncoknál. */
    private List<Def> entries() {
        List<Def> list = new ArrayList<>();
        if (tab.cat != Category.EMOTE) list.add(null);
        list.addAll(Cosmetics.byCategory(tab.cat));
        return list;
    }

    // ================================================================ input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        int mx = (int) mouseX, my = (int) mouseY;

        for (Tab t : Tab.values()) {
            if (in(mx, my, tabX(t), top - TAB_H + 3, TAB_W, TAB_H - 3)) {
                if (tab != t) {
                    tab = t;
                    click();
                    clearAndInit();
                }
                return true;
            }
        }

        for (int i = 0; i < EQUIP.length; i++) {
            if (in(mx, my, left + 76, top + 18 + i * 18, 18, 18)) {
                for (Tab t : Tab.values()) if (t.cat == EQUIP[i]) tab = t;
                click();
                clearAndInit();
                return true;
            }
        }
        if (client != null && client.player != null && EmoteManager.current(client.player) != null
                && in(mx, my, left + 76, top + 18 + 4 * 18 + 2, 18, 18)) {
            EmoteManager.stopLocal();
            click();
            return true;
        }

        if (tab == Tab.OUTFITS) {
            for (int i = 0; i < ClientCosmetics.OUTFIT_SLOTS; i++) {
                if (in(mx, my, left + 98 + i * 22, top + 29, 18, 18)) {
                    selectedOutfit = i;
                    click();
                    clearAndInit();
                    return true;
                }
            }
            return false;
        }

        List<Def> items = entries();
        int gx = left + 98, gy = top + 18;
        for (int i = 0; i < items.size(); i++) {
            int sx = gx + (i % COLS) * 18, sy = gy + (i / COLS) * 18;
            if (!in(mx, my, sx, sy, 18, 18)) continue;
            Def d = items.get(i);
            if (tab.cat == Category.EMOTE) {
                if (d == null) return true;
                if (button == 1) {
                    if (!ClientCosmetics.toggleFavorite(d.id())) showToast("A kerék tele van (max 8 ★)");
                } else {
                    EmoteManager.playLocal(d.id());
                }
            } else {
                ClientCosmetics.setMine(ClientCosmetics.mine().with(tab.cat, d == null ? "" : d.id()));
            }
            click();
            return true;
        }
        return false;
    }

    private void click() {
        if (client != null) {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
