package com.cubedrip.client.gui;

import com.cubedrip.Cosmetics;
import com.cubedrip.Cosmetics.Category;
import com.cubedrip.Cosmetics.Def;
import com.cubedrip.CubeDrip;
import com.cubedrip.Loadout;
import com.cubedrip.SocialProfile;
import com.cubedrip.client.ClientCosmetics;
import com.cubedrip.client.anim.EmoteManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Fő menü (K). Vanilla inventory hangulat, de modern felépítés:
 * oldalsáv fülekkel, forgatható "színpad" a karaktereddel (próbafülke: rámutatva rajtad látod),
 * ritkaság-színű kártyák forgó 3D ikonokkal, részletek panel, outfitek, Discord/Telegram profil, játékoslista.
 */
public class CosmeticsScreen extends Screen {

    private enum Tab {
        HATS(Category.HAT, "Fejfedők", "hats", 0xFFE53935),
        CLOTHES(Category.CLOTHING, "Ruházat", "clothes", 0xFFFF7EC8),
        BACK(Category.BACK, "Hát", "back", 0xFF8B5A2B),
        AURAS(Category.AURA, "Aurák", "auras", 0xFFFFD84A),
        EMOTES(Category.EMOTE, "Táncok", "emotes", 0xFF4FC3F7),
        OUTFITS(null, "Kinézetek", "outfits", 0xFF7CFC7C),
        PROFILE(null, "Profil", "profile", 0xFF5865F2),
        PLAYERS(null, "Játékosok", "players", 0xFFB0BEC5);

        final Category cat;
        final String title;
        final Identifier icon;
        final int accent;

        Tab(Category cat, String title, String icon, int accent) {
            this.cat = cat;
            this.title = title;
            this.icon = CubeDrip.id("textures/gui/icon/tab/" + icon + ".png");
            this.accent = accent;
        }
    }

    private static final int W = 360, H = 230;
    private static final int SIDE_X = 6, SIDE_W = 78, TAB_Y = 22, TAB_H = 21;
    private static final int STAGE_X = 88, STAGE_W = 98, STAGE_Y = 20, STAGE_H = 180;
    private static final int CONTENT_X = 190, CONTENT_W = 164, COLS = 6, CARD = 26, STEP = 27;
    private static final Category[] EQUIP = {Category.HAT, Category.CLOTHING, Category.BACK, Category.AURA};
    private static final String[] EQUIP_NAMES = {"Fejfedő", "Ruházat", "Hát", "Aura"};
    private static final int[] BANNERS = {0xFF5865F2, 0xFFEB459E, 0xFFFF7EC8, 0xFFED4245, 0xFFFAA61A, 0xFF57F287,
            0xFF1ABC9C, 0xFF3498DB, 0xFF9B59B6, 0xFF2B2D31};
    private static final int[][] TAG_COLORS = {{0xFF9B59B6, 0xFFE91E63}, {0xFF3498DB, 0xFF1ABC9C}, {0xFFF1C40F, 0xFFE67E22},
            {0xFFFF7EC8, 0xFFFFFFFF}, {0xFF57F287, 0xFF5865F2}};

    private static Tab tab = Tab.HATS;
    private static int selectedOutfit = 0;
    private static float stageYaw = 0f, stageZoom = 1f;
    private static SocialProfile draft = null;

    private int left, top, opened;
    private float selY = -1;
    private boolean dragging;
    private int playerScroll;
    private Def hovered;
    private String toast;
    private int toastTicks;
    private final List<int[]> buttons = new ArrayList<>();   // x1,y1,x2,y2,id
    private final List<Runnable> actions = new ArrayList<>();

    private TextFieldWidget nameField, f1, f2, f3, f4;
    private EditBoxWidget bioBox;

    public CosmeticsScreen() {
        super(Text.literal("CubeDrip Cosmetics"));
    }

    // ================================================================ init

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        nameField = f1 = f2 = f3 = f4 = null;
        bioBox = null;
        if (draft == null) draft = ClientCosmetics.myProfile();

        if (tab == Tab.OUTFITS) {
            nameField = new TextFieldWidget(textRenderer, left + CONTENT_X + 4, top + 168, CONTENT_W - 8, 14, Text.literal("Név"));
            nameField.setMaxLength(20);
            nameField.setText(ClientCosmetics.outfit(selectedOutfit).name());
            nameField.setChangedListener(s -> ClientCosmetics.renameOutfit(selectedOutfit, s));
            addDrawableChild(nameField);
        } else if (tab == Tab.PROFILE) {
            int ex = left + 222, ew = W - 222 - 8;
            boolean tg = draft.platform() == SocialProfile.Platform.TELEGRAM;
            f1 = field(ex, top + 38, ew, SocialProfile.MAX_NAME, draft.displayName(), "Megjelenített név",
                    s -> draft = draft.withDisplayName(s));
            f2 = field(ex, top + 55, ew, SocialProfile.MAX_USER, draft.username(),
                    tg ? "@felhasználónév" : "Discord felhasználónév", s -> draft = draft.withUsername(s));
            bioBox = new EditBoxWidget(textRenderer, ex, top + 72, ew, 38, Text.literal(tg ? "Bio" : "About Me"), Text.literal("Bio"));
            bioBox.setMaxLength(SocialProfile.MAX_BIO);
            bioBox.setText(draft.bio());
            bioBox.setChangeListener(s -> draft = draft.withBio(s));
            addDrawableChild(bioBox);
            if (tg) {
                f3 = field(ex, top + 113, ew, SocialProfile.MAX_LINK, draft.link(), "Link (pl. t.me/csatornam)",
                        s -> draft = draft.withLink(s));
            } else {
                int hw = (ew - 3) / 2;
                f3 = field(ex, top + 113, hw, SocialProfile.MAX_TAG, draft.tag1(), "Címke 1", s -> draft = draft.withTag1(s));
                f4 = field(ex + hw + 3, top + 113, ew - hw - 3, SocialProfile.MAX_TAG, draft.tag2(), "Címke 2",
                        s -> draft = draft.withTag2(s));
            }
        }
    }

    private TextFieldWidget field(int x, int y, int w, int max, String value, String placeholder,
                                  java.util.function.Consumer<String> onChange) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, x, y, w, 14, Text.literal(placeholder));
        f.setMaxLength(max);
        f.setText(value);
        f.setPlaceholder(Text.literal(placeholder).formatted(Formatting.DARK_GRAY));
        f.setChangedListener(onChange);
        addDrawableChild(f);
        return f;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        ClientCosmetics.setPreview(null);
        ClientCosmetics.save();
    }

    @Override
    public void tick() {
        opened++;
        if (toastTicks > 0) toastTicks--;
    }

    private void toast(String s) {
        toast = s;
        toastTicks = 60;
    }

    private void switchTab(Tab t) {
        if (tab == t) return;
        tab = t;
        playerScroll = 0;
        sound(false);
        clearAndInit();
    }

    // ================================================================ rajzolás

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        Gui.panel(ctx, left, top, W, H);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float t = MathHelper.clamp((opened + delta) / 6f, 0f, 1f);
        float ease = 1f - (1f - t) * (1f - t) * (1f - t);
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(0, (1f - ease) * 16f, 0);

        buttons.clear();
        actions.clear();
        hovered = null;
        float time = Gui.time(delta);
        List<Text> tooltip = null;

        super.render(ctx, mouseX, mouseY, delta);

        // ---- fejléc
        Gui.text(ctx, textRenderer, Text.literal("CubeDrip").formatted(Formatting.BOLD), left + 8, top + 6, 1.15f, Gui.TEXT, false);
        Gui.text(ctx, textRenderer, Text.literal("COSMETICS"), left + 68, top + 8, 0.7f, 0xFF7A7A7A, false);
        Text keys = Text.literal("K menü • B tánckerék • N névjegy");
        Gui.text(ctx, textRenderer, keys, left + W - 8 - textRenderer.getWidth(keys) * 0.7f, top + 8, 0.7f, 0xFF707070, false);

        // ---- oldalsáv
        Gui.inset(ctx, left + SIDE_X - 1, top + 19, SIDE_W + 2, H - 25, 0xFFA8A8A8);
        float targetY = TAB_Y + tab.ordinal() * (TAB_H + 1);
        selY = selY < 0 ? targetY : MathHelper.lerp(Math.min(1f, delta * 0.5f + 0.25f), selY, targetY);
        for (Tab tb : Tab.values()) {
            int tx = left + SIDE_X + 1, ty = top + TAB_Y + tb.ordinal() * (TAB_H + 1);
            boolean hov = in(mouseX, mouseY, tx, ty, SIDE_W - 2, TAB_H);
            if (tb != tab) Gui.raised(ctx, tx, ty, SIDE_W - 2, TAB_H, hov ? 0xFFC9C9C9 : 0xFFB9B9B9);
        }
        int sy = top + (int) selY;
        Gui.raised(ctx, left + SIDE_X + 1, sy, SIDE_W - 2, TAB_H, 0xFFE2E2E2);
        ctx.fill(left + SIDE_X + 1, sy, left + SIDE_X + 4, sy + TAB_H, tab.accent);
        for (Tab tb : Tab.values()) {
            int tx = left + SIDE_X + 1, ty = top + TAB_Y + tb.ordinal() * (TAB_H + 1);
            Gui.tex(ctx, tb.icon, tx + 5, ty + 2);
            ctx.drawText(textRenderer, Text.literal(tb.title), tx + 24, ty + 7, tb == tab ? 0xFF202020 : Gui.TEXT, false);
        }

        if (tab == Tab.PROFILE) {
            tooltip = renderProfile(ctx, mouseX, mouseY, time);
        } else if (tab == Tab.PLAYERS) {
            renderPlayers(ctx, mouseX, mouseY);
        } else {
            tooltip = renderStage(ctx, mouseX, mouseY, delta, time);
            List<Text> t2 = tab == Tab.OUTFITS ? renderOutfits(ctx, mouseX, mouseY, time) : renderGrid(ctx, mouseX, mouseY, time);
            if (t2 != null) tooltip = t2;
        }

        // próbafülke
        if (hovered != null && hovered.category() != Category.EMOTE && tab != Tab.OUTFITS) {
            ClientCosmetics.setPreview(ClientCosmetics.mine().with(hovered.category(), hovered.id()));
        } else if (tab != Tab.OUTFITS || hoveredOutfit < 0) {
            ClientCosmetics.setPreview(null);
        }

        if (toastTicks > 0 && toast != null) {
            float a = Math.min(1f, toastTicks / 10f);
            int tw = textRenderer.getWidth(toast) + 16;
            int tx = left + (W - tw) / 2, ty = top + H + 6;
            Gui.round(ctx, tx, ty, tx + tw, ty + 16, 4, Gui.alpha(0xE0101014, a));
            ctx.fill(tx + 4, ty + 15, tx + tw - 4, ty + 16, Gui.alpha(tab.accent, a));
            ctx.drawText(textRenderer, Text.literal(toast), tx + 8, ty + 4, Gui.alpha(0xFFFFFFFF, Math.max(0.1f, a)), false);
        }

        // gombok rajzolása
        ms.pop();
        if (tooltip != null) ctx.drawTooltip(textRenderer, tooltip, mouseX, mouseY);
    }

    private int hoveredOutfit = -1;

    // ---------------------------------------------------------------- színpad

    private List<Text> renderStage(DrawContext ctx, int mx, int my, float delta, float time) {
        List<Text> tip = null;
        int x1 = left + STAGE_X, y1 = top + STAGE_Y, x2 = x1 + STAGE_W, y2 = y1 + STAGE_H - 22;
        Gui.inset(ctx, x1 - 1, y1 - 1, STAGE_W + 2, STAGE_H - 20, 0xFF000000);
        ctx.fillGradient(x1, y1, x2, y2, 0xFF3A2F5A, 0xFF120E1E);
        // reflektor fény + talapzat
        Gui.circle(ctx, (x1 + x2) / 2, y1 + 40, 46, 0x10FFFFFF);
        Gui.circle(ctx, (x1 + x2) / 2, y1 + 40, 30, 0x10FFFFFF);
        int fy = y2 - 16;
        for (int i = 0; i < 9; i++) {
            double k = (i - 4) / 4.6;
            int hw = (int) (38 * Math.sqrt(Math.max(0, 1 - k * k)));
            int col = i < 4 ? 0xFF2D2650 : 0xFF1C1733;
            ctx.fill((x1 + x2) / 2 - hw, fy + i, (x1 + x2) / 2 + hw, fy + i + 1, col);
        }
        ctx.fill((x1 + x2) / 2 - 30, fy + 3, (x1 + x2) / 2 + 30, fy + 4, Gui.alpha(tab.accent, 0.6f));

        ClientPlayerEntity player = client != null ? client.player : null;
        if (player != null) {
            ctx.enableScissor(x1, y1, x2, y2);
            drawPlayer(ctx, player, (x1 + x2) / 2f, fy + 3, 44f * stageZoom);
            ctx.disableScissor();
        }
        Text hint = Text.literal("⟲ húzd • görgő: zoom");
        Gui.text(ctx, textRenderer, hint, x1 + 3, y1 + 3, 0.6f, 0x99FFFFFF, false);

        String dancing = player != null ? EmoteManager.current(player) : null;
        if (dancing != null) {
            Def d = Cosmetics.get(dancing);
            if (d != null) {
                Text tt = Text.literal("♪ " + d.name());
                ctx.drawText(textRenderer, tt, (x1 + x2 - textRenderer.getWidth(tt)) / 2, y1 + 12, 0xFFFFE680, true);
            }
        }

        // felszerelt slotok a színpad alatt
        Loadout mine = ClientCosmetics.mine();
        for (int i = 0; i < EQUIP.length; i++) {
            int sx = x1 + i * 20, sy = top + STAGE_Y + STAGE_H - 18;
            Gui.slot(ctx, sx, sy);
            Def d = Cosmetics.get(mine.get(EQUIP[i]));
            if (d != null) {
                Gui.rarityTint(ctx, sx, sy, d.rarity());
                Gui.icon(ctx, d, sx, sy, time);
            } else {
                Gui.text(ctx, textRenderer, Text.literal(EQUIP_NAMES[i].substring(0, 1)), sx + 7, sy + 6, 0.8f, 0xFF5A5A5A, false);
            }
            if (tab.cat == EQUIP[i]) Gui.frame(ctx, sx, sy, tab.accent);
            if (in(mx, my, sx, sy, 18, 18)) {
                Gui.hoverHighlight(ctx, sx, sy);
                tip = new ArrayList<>();
                tip.add(Text.literal(EQUIP_NAMES[i]).formatted(Formatting.GRAY));
                tip.add(d == null ? Text.literal("Üres").formatted(Formatting.DARK_GRAY) : Text.literal(d.name()).withColor(d.rarity().color));
                tip.add(Text.literal(d == null ? "Kattints: ugrás a fülre" : "Jobb klikk: leveszed").formatted(Formatting.DARK_GRAY));
            }
        }
        int sx = x1 + 80, syy = top + STAGE_Y + STAGE_H - 18;
        Gui.slot(ctx, sx, syy);
        if (dancing != null) {
            ctx.drawText(textRenderer, Text.literal("■"), sx + 6, syy + 5, 0xFFE04040, false);
            if (in(mx, my, sx, syy, 18, 18)) {
                Gui.hoverHighlight(ctx, sx, syy);
                tip = List.of(Text.literal("Tánc leállítása").formatted(Formatting.RED));
            }
        } else {
            ctx.drawText(textRenderer, Text.literal("♪"), sx + 6, syy + 5, 0xFF6A6A6A, false);
            if (in(mx, my, sx, syy, 18, 18)) tip = List.of(Text.literal("Táncok →").formatted(Formatting.GRAY));
        }
        return tip;
    }

    /** A játékos kirajzolása forgatható szögből (saját renderelés, hogy 360°-ban foroghasson). */
    private void drawPlayer(DrawContext ctx, ClientPlayerEntity p, float cx, float feetY, float size) {
        float bodyYaw = p.bodyYaw, prevBodyYaw = p.prevBodyYaw, yaw = p.getYaw(), prevYaw = p.prevYaw,
                pitch = p.getPitch(), prevPitch = p.prevPitch, headYaw = p.headYaw, prevHeadYaw = p.prevHeadYaw;
        p.bodyYaw = p.prevBodyYaw = 180f;
        p.setYaw(180f);
        p.prevYaw = 180f;
        p.setPitch(0f);
        p.prevPitch = 0f;
        p.headYaw = p.prevHeadYaw = 180f;

        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(cx, feetY, 150f);
        m.scale(size, size, -size);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180f));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-8f));
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(stageYaw));
        EntityRenderDispatcher dispatcher = MinecraftClient.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadows(false);
        try {
            dispatcher.render(p, 0.0, 0.0, 0.0, 0f, 1f, m, ctx.getVertexConsumers(), 0xF000F0);
            ctx.draw();
        } finally {
            dispatcher.setRenderShadows(true);
            m.pop();
            p.bodyYaw = bodyYaw;
            p.prevBodyYaw = prevBodyYaw;
            p.setYaw(yaw);
            p.prevYaw = prevYaw;
            p.setPitch(pitch);
            p.prevPitch = prevPitch;
            p.headYaw = headYaw;
            p.prevHeadYaw = prevHeadYaw;
        }
    }

    // ---------------------------------------------------------------- kártya rács

    private List<Def> entries() {
        List<Def> list = new ArrayList<>();
        if (tab.cat != Category.EMOTE) list.add(null);
        list.addAll(Cosmetics.byCategory(tab.cat));
        return list;
    }

    private List<Text> renderGrid(DrawContext ctx, int mx, int my, float time) {
        List<Text> tip = null;
        int gx = left + CONTENT_X, gy = top + 32;
        List<Def> items = entries();
        Loadout mine = ClientCosmetics.mine();
        String dancing = client != null && client.player != null ? EmoteManager.current(client.player) : null;
        int count = items.size() - (tab.cat == Category.EMOTE ? 0 : 1);
        Gui.text(ctx, textRenderer, Text.literal(tab.title).formatted(Formatting.BOLD), gx, top + 20, 1f, Gui.TEXT, false);
        Text cnt = Text.literal(count + " db");
        ctx.drawText(textRenderer, cnt, gx + CONTENT_W - textRenderer.getWidth(cnt) - 2, top + 20, 0xFF707070, false);

        Def showDetail = null;
        for (int i = 0; i < Math.max(items.size(), COLS * 4); i++) {
            int cx = gx + (i % COLS) * STEP, cy = gy + (i / COLS) * STEP;
            if (i >= items.size()) {
                if (i < COLS * 4) Gui.inset(ctx, cx, cy, CARD, CARD, 0xFF9E9E9E);
                continue;
            }
            Def d = items.get(i);
            boolean hov = in(mx, my, cx, cy, CARD, CARD);
            boolean equipped = tab.cat != Category.EMOTE
                    ? (d == null ? mine.get(tab.cat).isEmpty() : d.id().equals(mine.get(tab.cat)))
                    : d != null && d.id().equals(dancing);
            int lift = hov ? 1 : 0;
            int base = d == null ? 0xFF8B8B8B : Gui.mix(0xFF2A2A30, d.rarity().color, 0.28f);
            Gui.inset(ctx, cx, cy - lift, CARD, CARD, base);
            if (d != null) {
                ctx.fillGradient(cx + 1, cy + 1 - lift, cx + CARD - 1, cy + CARD - 1 - lift, 0x00000000, Gui.alpha(d.rarity().color, 0.55f));
                ctx.fill(cx + 1, cy + CARD - 3 - lift, cx + CARD - 1, cy + CARD - 1 - lift, d.rarity().color);
            }
            Gui.icon(ctx, d, cx + CARD / 2, cy + CARD / 2 - 1 - lift, hov ? 22 : 20, time * (hov ? 2.5f : 1f));
            if (equipped) {
                Gui.frame(ctx, cx, cy - lift, CARD, CARD, 0xFFFFFFFF);
                Gui.circle(ctx, cx + CARD - 4, cy + 4 - lift, 4, 0xFF2ECC71);
                Gui.pixels(ctx, cx + CARD - 7, cy + 2 - lift, 0xFFFFFFFF, ".....#", "....#.", "#..#..", ".##...");
            }
            if (tab.cat == Category.EMOTE && d != null && ClientCosmetics.isFavorite(d.id())) {
                ctx.drawText(textRenderer, Text.literal("★"), cx + 2, cy + 1 - lift, 0xFFFFD84A, true);
            }
            if (hov) {
                Gui.frame(ctx, cx - 1, cy - 1 - lift, CARD + 2, CARD + 2, d == null ? 0xFFFFFFFF : d.rarity().color);
                hovered = d;
                showDetail = d;
                tip = d == null ? List.of(Text.literal("Leveszed").formatted(Formatting.GRAY)) : null;
            }
        }
        if (showDetail == null && tab.cat != Category.EMOTE) showDetail = Cosmetics.get(mine.get(tab.cat));
        if (showDetail == null && tab.cat == Category.EMOTE && dancing != null) showDetail = Cosmetics.get(dancing);
        renderDetail(ctx, mx, my, showDetail, time);
        return tip;
    }

    private void renderDetail(DrawContext ctx, int mx, int my, Def d, float time) {
        int x = left + CONTENT_X, y = top + 144, w = CONTENT_W, h = H - 144 - 6;
        Gui.inset(ctx, x, y, w, h, 0xFFB4B4B4);
        if (d == null) {
            List<OrderedText> lines = textRenderer.wrapLines(Text.literal(tab.cat == Category.EMOTE
                    ? "Válassz egy táncot! Jobb klikkel a tánckerékre (B) teheted."
                    : "Vidd az egeret egy kártyára: a karaktereden azonnal kipróbálhatod. Kattints a felvételhez."), w - 12);
            for (int i = 0; i < lines.size(); i++) ctx.drawText(textRenderer, lines.get(i), x + 6, y + 8 + i * 10, 0xFF505050, false);
            return;
        }
        ctx.fill(x + 1, y + 1, x + 3, y + h - 1, d.rarity().color);
        Gui.text(ctx, textRenderer, Text.literal(d.name()).formatted(Formatting.BOLD), x + 7, y + 5, 1.05f, Gui.mix(d.rarity().color, 0xFF000000, 0.25f), false);
        String rl = d.rarity().label.toUpperCase();
        int rw = (int) (textRenderer.getWidth(rl) * 0.7f) + 8;
        Gui.round(ctx, x + 7, y + 17, x + 7 + rw, y + 25, 3, d.rarity().color);
        Gui.text(ctx, textRenderer, Text.literal(rl), x + 11, y + 18.5f, 0.7f, 0xFF1A1A1A, false);
        List<OrderedText> lines = textRenderer.wrapLines(Text.literal(d.desc()), w - 14);
        for (int i = 0; i < Math.min(2, lines.size()); i++) ctx.drawText(textRenderer, lines.get(i), x + 7, y + 29 + i * 10, Gui.TEXT, false);

        Loadout mine = ClientCosmetics.mine();
        int by = y + h - 20;
        if (d.category() == Category.EMOTE) {
            boolean fav = ClientCosmetics.isFavorite(d.id());
            button(ctx, mx, my, x + 6, by, 78, 16, "♪ Táncolj!", true, () -> {
                EmoteManager.playLocal(d.id());
                sound(true);
            });
            button(ctx, mx, my, x + 88, by, w - 94, 16, fav ? "★ Levesz" : "☆ Kerékre", false, () -> {
                if (!ClientCosmetics.toggleFavorite(d.id())) toast("A kerék tele van (max 8 ★)");
                sound(false);
            });
        } else {
            boolean on = d.id().equals(mine.get(d.category()));
            button(ctx, mx, my, x + 6, by, w - 12, 16, on ? "Leveszed" : "Felvesz", !on, () -> {
                ClientCosmetics.setMine(mine.with(d.category(), on ? "" : d.id()));
                sound(!on);
            });
        }
    }

    // ---------------------------------------------------------------- outfitek

    private List<Text> renderOutfits(DrawContext ctx, int mx, int my, float time) {
        List<Text> tip = null;
        int gx = left + CONTENT_X, gy = top + 32;
        Gui.text(ctx, textRenderer, Text.literal("Kinézeteim").formatted(Formatting.BOLD), gx, top + 20, 1f, Gui.TEXT, false);
        hoveredOutfit = -1;
        int cw = 52, ch = 52;
        for (int i = 0; i < ClientCosmetics.OUTFIT_SLOTS; i++) {
            int cx = gx + (i % 3) * (cw + 4), cy = gy + (i / 3) * (ch + 4);
            boolean hov = in(mx, my, cx, cy, cw, ch);
            boolean empty = ClientCosmetics.outfitEmpty(i);
            ClientCosmetics.Outfit o = ClientCosmetics.outfit(i);
            Gui.inset(ctx, cx, cy, cw, ch, empty ? 0xFF9E9E9E : 0xFF3A3346);
            if (!empty) {
                ctx.fillGradient(cx + 1, cy + 1, cx + cw - 1, cy + ch - 1, 0x00000000, 0x55FF7EC8);
                Def hat = Cosmetics.get(o.loadout().hat());
                Def cl = Cosmetics.get(o.loadout().clothes());
                if (cl != null) Gui.icon(ctx, cl, cx + cw / 2, cy + 22, 26, time);
                if (hat != null) Gui.icon(ctx, hat, cx + cw / 2, cy + (cl != null ? 10 : 18), cl != null ? 14 : 24, time);
                if (hat == null && cl == null) {
                    Def b = Cosmetics.get(o.loadout().back());
                    if (b != null) Gui.icon(ctx, b, cx + cw / 2, cy + 18, 22, time);
                }
                String nm = textRenderer.trimToWidth(o.name(), (int) ((cw - 4) / 0.75f));
                Gui.text(ctx, textRenderer, Text.literal(nm), cx + 3, cy + ch - 9, 0.75f, 0xFFFFFFFF, true);
            } else {
                Text plus = Text.literal("+");
                Gui.text(ctx, textRenderer, plus, cx + cw / 2f - 4, cy + 16, 2f, 0xFF707070, false);
                Gui.text(ctx, textRenderer, Text.literal("Üres hely"), cx + 8, cy + ch - 10, 0.75f, 0xFF606060, false);
            }
            Text num = Text.literal(String.valueOf(i + 1));
            ctx.drawText(textRenderer, num, cx + 3, cy + 3, 0xFFFFFFFF, true);
            if (i == selectedOutfit) Gui.frame(ctx, cx, cy, cw, ch, 0xFFFFD84A);
            if (hov) {
                Gui.frame(ctx, cx - 1, cy - 1, cw + 2, ch + 2, 0xFFFFFFFF);
                if (!empty) {
                    hoveredOutfit = i;
                    ClientCosmetics.setPreview(o.loadout());
                    tip = outfitTooltip(o);
                }
            }
        }
        // részletek: név + gombok
        int x = left + CONTENT_X, y = top + 144, w = CONTENT_W, h = H - 144 - 6;
        Gui.inset(ctx, x, y, w, h, 0xFFB4B4B4);
        ctx.drawText(textRenderer, Text.literal("Kinézet " + (selectedOutfit + 1) + " neve:"), x + 5, y + 5, Gui.TEXT, false);
        int by = y + h - 20;
        int bw = (w - 16) / 3;
        button(ctx, mx, my, x + 4, by, bw, 16, "Mentés", true, () -> {
            ClientCosmetics.saveOutfit(selectedOutfit, nameField != null ? nameField.getText() : "", ClientCosmetics.mine());
            toast("Elmentve: " + ClientCosmetics.outfit(selectedOutfit).name());
            sound(true);
        });
        button(ctx, mx, my, x + 8 + bw, by, bw, 16, "Felvesz", false, () -> {
            if (ClientCosmetics.outfitEmpty(selectedOutfit)) {
                toast("Ez a hely még üres");
                return;
            }
            ClientCosmetics.setMine(ClientCosmetics.outfit(selectedOutfit).loadout());
            toast("Felvetted: " + ClientCosmetics.outfit(selectedOutfit).name());
            sound(true);
        });
        button(ctx, mx, my, x + 12 + bw * 2, by, w - 16 - bw * 2, 16, "Törlés", false, () -> {
            ClientCosmetics.deleteOutfit(selectedOutfit);
            clearAndInit();
            sound(false);
        });
        return tip;
    }

    private List<Text> outfitTooltip(ClientCosmetics.Outfit o) {
        List<Text> t = new ArrayList<>();
        t.add(Text.literal(o.name()).formatted(Formatting.YELLOW));
        for (int i = 0; i < EQUIP.length; i++) {
            Def d = Cosmetics.get(o.loadout().get(EQUIP[i]));
            t.add(Text.literal(EQUIP_NAMES[i] + ": ").formatted(Formatting.GRAY)
                    .append(d == null ? Text.literal("-").formatted(Formatting.DARK_GRAY) : Text.literal(d.name()).withColor(d.rarity().color)));
        }
        t.add(Text.literal("Kattints a kiválasztáshoz").formatted(Formatting.DARK_GRAY));
        return t;
    }

    // ---------------------------------------------------------------- profil

    private List<Text> renderProfile(DrawContext ctx, int mx, int my, float time) {
        int px = left + STAGE_X, py = top + 20;
        Gui.inset(ctx, px - 1, py - 1, 130, H - 25, 0xFF1E1F22);
        // kártya előnézet kicsinyítve
        float s = 0.62f;
        int ch = ProfileCards.height(textRenderer, draft);
        float scale = Math.min(s, (H - 32) / (float) ch);
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(px + 64 - ProfileCards.WIDTH * scale / 2f, py + 3, 0);
        m.scale(scale, scale, 1f);
        UUID me = client != null && client.player != null ? client.player.getUuid() : UUID.randomUUID();
        String myName = client != null && client.player != null ? client.player.getGameProfile().getName() : "Player";
        ProfileCards.draw(ctx, textRenderer, 0, 0, me, myName, draft, time);
        m.pop();

        int ex = left + 222, ew = W - 222 - 8;
        // platform választó
        int bw = (ew - 6) / 3;
        SocialProfile.Platform cur = draft.platform();
        platformButton(ctx, mx, my, ex, top + 20, bw, "Discord", SocialProfile.Platform.DISCORD, cur, 0xFF5865F2);
        platformButton(ctx, mx, my, ex + bw + 3, top + 20, bw, "Telegram", SocialProfile.Platform.TELEGRAM, cur, 0xFF2AABEE);
        platformButton(ctx, mx, my, ex + bw * 2 + 6, top + 20, ew - bw * 2 - 6, "Ki", SocialProfile.Platform.NONE, cur, 0xFF777777);

        boolean tg = cur == SocialProfile.Platform.TELEGRAM;
        String[] names = tg ? ProfileCards.TG_STATUS_NAMES : ProfileCards.DC_STATUS_NAMES;
        button(ctx, mx, my, ex, top + 131, ew, 14, "Státusz: " + names[Math.floorMod(draft.status(), 4)], false, () -> {
            draft = draft.withStatus(draft.status() + 1);
            sound(false);
        });
        if (tg) {
            button(ctx, mx, my, ex, top + 148, ew, 14, "Premium ★: " + (draft.premium() ? "Be" : "Ki"), false, () -> {
                draft = draft.withPremium(!draft.premium());
                sound(false);
            });
        } else {
            button(ctx, mx, my, ex, top + 148, ew, 14, "Címke színek ↻", false, () -> {
                int idx = 0;
                for (int i = 0; i < TAG_COLORS.length; i++) if (TAG_COLORS[i][0] == draft.tag1Color()) idx = i + 1;
                int[] pair = TAG_COLORS[idx % TAG_COLORS.length];
                draft = draft.withTagColors(pair[0], pair[1]);
                sound(false);
            });
        }
        // banner színek
        Gui.text(ctx, textRenderer, Text.literal(tg ? "Fejléc színe" : "Banner színe"), ex, top + 166, 0.7f, Gui.TEXT, false);
        int sw = (ew - (BANNERS.length - 1)) / BANNERS.length;
        for (int i = 0; i < BANNERS.length; i++) {
            int sx = ex + i * (sw + 1), sy = top + 173;
            ctx.fill(sx, sy, sx + sw, sy + 10, BANNERS[i]);
            if ((draft.banner() | 0xFF000000) == BANNERS[i]) Gui.frame(ctx, sx - 1, sy - 1, sw + 2, 12, 0xFFFFFFFF);
            int col = BANNERS[i];
            if (in(mx, my, sx, sy, sw, 10)) {
                Gui.frame(ctx, sx - 1, sy - 1, sw + 2, 12, 0xFF000000);
                buttons.add(new int[]{sx, sy, sx + sw, sy + 10});
                actions.add(() -> draft = draft.withBanner(col));
            }
        }
        button(ctx, mx, my, ex, top + 188, ew, 18, "✔ Mentés és összekapcsolás", true, () -> {
            ClientCosmetics.setMyProfile(draft);
            draft = ClientCosmetics.myProfile();
            toast(draft.linked() ? "Névjegy elmentve - mások N gombbal látják" : "Névjegy kikapcsolva");
            sound(true);
        });
        List<OrderedText> note = textRenderer.wrapLines(Text.literal("Kézzel megadott adatok, nincs hivatalos Discord/Telegram belépés."), (int) (ew / 0.6f));
        for (int i = 0; i < Math.min(2, note.size()); i++) Gui.text(ctx, textRenderer, note.get(i), ex, top + 209 + i * 6, 0.6f, 0xFF606060, false);
        return null;
    }

    private void platformButton(DrawContext ctx, int mx, int my, int x, int y, int w, String label,
                                SocialProfile.Platform p, SocialProfile.Platform cur, int color) {
        boolean sel = p == cur;
        boolean hov = in(mx, my, x, y, w, 15);
        if (sel) {
            Gui.round(ctx, x, y, x + w, y + 15, 3, color);
        } else {
            Gui.raised(ctx, x, y, w, 15, hov ? 0xFFD0D0D0 : 0xFFB9B9B9);
        }
        int tw = textRenderer.getWidth(label);
        float sc = tw > w - 4 ? (w - 4) / (float) tw : 1f;
        Gui.text(ctx, textRenderer, Text.literal(label), x + (w - tw * sc) / 2f, y + 4, sc, sel ? 0xFFFFFFFF : Gui.TEXT, false);
        if (hov) {
            buttons.add(new int[]{x, y, x + w, y + 15});
            actions.add(() -> {
                if (draft.platform() != p) {
                    draft = draft.withPlatform(p);
                    if (p == SocialProfile.Platform.TELEGRAM && draft.banner() == SocialProfile.EMPTY.banner()) {
                        draft = draft.withBanner(0xFF3498DB);
                    }
                    sound(false);
                    clearAndInit();
                }
            });
        }
    }

    // ---------------------------------------------------------------- játékosok

    private void renderPlayers(DrawContext ctx, int mx, int my) {
        int x = left + STAGE_X, y = top + 20, w = W - STAGE_X - 6, h = H - 26;
        Gui.inset(ctx, x - 1, y - 1, w + 2, h + 2, 0xFF9E9E9E);
        List<PlayerListEntry> list = new ArrayList<>();
        if (client != null && client.getNetworkHandler() != null) list.addAll(client.getNetworkHandler().getPlayerList());
        list.sort(Comparator.comparing(e -> e.getProfile().getName().toLowerCase()));
        Text title = Text.literal("Játékosok a szerveren: " + list.size()).formatted(Formatting.BOLD);
        ctx.drawText(textRenderer, title, x + 4, y + 4, Gui.TEXT, false);
        int rowH = 22, maxRows = (h - 18) / rowH;
        playerScroll = MathHelper.clamp(playerScroll, 0, Math.max(0, list.size() - maxRows));
        ctx.enableScissor(x, y + 15, x + w, y + h);
        for (int i = 0; i < Math.min(maxRows + 1, list.size() - playerScroll); i++) {
            PlayerListEntry e = list.get(i + playerScroll);
            int ry = y + 16 + i * rowH;
            boolean hov = in(mx, my, x + 2, ry, w - 4, rowH - 2);
            Gui.raised(ctx, x + 2, ry, w - 4, rowH - 2, hov ? 0xFFDADADA : 0xFFC6C6C6);
            PlayerSkinDrawer.draw(ctx, e.getSkinTextures(), x + 6, ry + 2, 16);
            String name = e.getProfile().getName();
            ctx.drawText(textRenderer, Text.literal(name), x + 27, ry + 2, Gui.TEXT, false);
            SocialProfile p = ClientCosmetics.profileOf(e.getProfile().getId());
            if (p.linked()) {
                boolean tg = p.platform() == SocialProfile.Platform.TELEGRAM;
                String lab = tg ? "Telegram" : "Discord";
                int cw = textRenderer.getWidth(lab) + 8;
                int cx = x + w - cw - 8;
                Gui.round(ctx, cx, ry + 4, cx + cw, ry + 15, 3, tg ? 0xFF2AABEE : 0xFF5865F2);
                ctx.drawText(textRenderer, Text.literal(lab), cx + 4, ry + 6, 0xFFFFFFFF, false);
                String sub = (tg ? "@" : "") + p.username();
                Gui.text(ctx, textRenderer, Text.literal(textRenderer.trimToWidth(sub, 160)), x + 27, ry + 12, 0.75f, 0xFF606060, false);
            } else {
                Gui.text(ctx, textRenderer, Text.literal("nincs összekapcsolt profil"), x + 27, ry + 12, 0.75f, 0xFF808080, false);
            }
            if (hov) {
                final UUID id = e.getProfile().getId();
                buttons.add(new int[]{x + 2, ry, x + w - 2, ry + rowH - 2});
                actions.add(() -> {
                    sound(false);
                    client.setScreen(new ProfileCardScreen(id, name, this));
                });
            }
        }
        ctx.disableScissor();
        if (list.size() > maxRows) {
            int barH = Math.max(10, (h - 18) * maxRows / list.size());
            int barY = y + 16 + (h - 18 - barH) * playerScroll / Math.max(1, list.size() - maxRows);
            ctx.fill(x + w - 3, barY, x + w - 1, barY + barH, 0xFF555555);
        }
    }

    // ---------------------------------------------------------------- gomb segéd

    private void button(DrawContext ctx, int mx, int my, int x, int y, int w, int h, String label, boolean primary, Runnable action) {
        boolean hov = in(mx, my, x, y, w, h);
        int fill = primary ? (hov ? 0xFF4CD964 : 0xFF34B04A) : (hov ? 0xFFD6D6D6 : 0xFFBDBDBD);
        Gui.raised(ctx, x, y, w, h, fill);
        int tw = textRenderer.getWidth(label);
        float sc = tw > w - 6 ? (w - 6) / (float) tw : 1f;
        Gui.text(ctx, textRenderer, Text.literal(label), x + (w - tw * sc) / 2f, y + (h - 8 * sc) / 2f + 0.5f, sc,
                primary ? 0xFFFFFFFF : Gui.TEXT, primary);
        if (hov) {
            buttons.add(new int[]{x, y, x + w, y + h});
            actions.add(action);
        }
    }

    // ================================================================ input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        int mx = (int) mouseX, my = (int) mouseY;

        for (Tab tb : Tab.values()) {
            if (in(mx, my, left + SIDE_X + 1, top + TAB_Y + tb.ordinal() * (TAB_H + 1), SIDE_W - 2, TAB_H)) {
                switchTab(tb);
                return true;
            }
        }
        for (int i = buttons.size() - 1; i >= 0; i--) {
            int[] b = buttons.get(i);
            if (mx >= b[0] && mx < b[2] && my >= b[1] && my < b[3] && button == 0) {
                actions.get(i).run();
                return true;
            }
        }
        if (tab != Tab.PROFILE && tab != Tab.PLAYERS) {
            // felszerelt slotok
            for (int i = 0; i < EQUIP.length; i++) {
                if (in(mx, my, left + STAGE_X + i * 20, top + STAGE_Y + STAGE_H - 18, 18, 18)) {
                    if (button == 1) {
                        ClientCosmetics.setMine(ClientCosmetics.mine().with(EQUIP[i], ""));
                        sound(false);
                    } else {
                        for (Tab t : Tab.values()) if (t.cat == EQUIP[i]) switchTab(t);
                    }
                    return true;
                }
            }
            if (in(mx, my, left + STAGE_X + 80, top + STAGE_Y + STAGE_H - 18, 18, 18)) {
                if (client != null && client.player != null && EmoteManager.current(client.player) != null) EmoteManager.stopLocal();
                else switchTab(Tab.EMOTES);
                sound(false);
                return true;
            }
            if (in(mx, my, left + STAGE_X, top + STAGE_Y, STAGE_W, STAGE_H - 22)) {
                if (button == 1) stageYaw = 0f;
                dragging = button == 0;
                return true;
            }
        }
        if (tab == Tab.OUTFITS) {
            for (int i = 0; i < ClientCosmetics.OUTFIT_SLOTS; i++) {
                int cx = left + CONTENT_X + (i % 3) * 56, cy = top + 32 + (i / 3) * 56;
                if (in(mx, my, cx, cy, 52, 52)) {
                    selectedOutfit = i;
                    if (button == 1 && !ClientCosmetics.outfitEmpty(i)) {
                        ClientCosmetics.setMine(ClientCosmetics.outfit(i).loadout());
                        toast("Felvetted: " + ClientCosmetics.outfit(i).name());
                    }
                    sound(false);
                    clearAndInit();
                    return true;
                }
            }
        } else if (tab.cat != null) {
            List<Def> items = entries();
            for (int i = 0; i < items.size(); i++) {
                int cx = left + CONTENT_X + (i % COLS) * STEP, cy = top + 32 + (i / COLS) * STEP;
                if (!in(mx, my, cx, cy, CARD, CARD)) continue;
                Def d = items.get(i);
                if (tab.cat == Category.EMOTE) {
                    if (d == null) return true;
                    if (button == 1) {
                        if (!ClientCosmetics.toggleFavorite(d.id())) toast("A kerék tele van (max 8 ★)");
                        sound(false);
                    } else {
                        EmoteManager.playLocal(d.id());
                        sound(true);
                    }
                } else {
                    Loadout mine = ClientCosmetics.mine();
                    boolean on = d != null && d.id().equals(mine.get(tab.cat));
                    ClientCosmetics.setMine(mine.with(tab.cat, d == null || on ? "" : d.id()));
                    sound(d != null && !on);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {
            stageYaw = (stageYaw + (float) deltaX * 2.2f) % 360f;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int mx = (int) mouseX, my = (int) mouseY;
        if (tab == Tab.PLAYERS) {
            playerScroll -= (int) Math.signum(verticalAmount);
            return true;
        }
        if (tab != Tab.PROFILE && in(mx, my, left + STAGE_X, top + STAGE_Y, STAGE_W, STAGE_H - 22)) {
            stageZoom = MathHelper.clamp(stageZoom + (float) verticalAmount * 0.1f, 0.7f, 1.8f);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private void sound(boolean equip) {
        if (client == null) return;
        if (equip) {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, 1.2f));
        } else {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
