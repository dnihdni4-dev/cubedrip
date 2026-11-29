package com.cubedrip.client.gui;

import com.cubedrip.Cosmetics;
import com.cubedrip.client.ClientCosmetics;
import com.cubedrip.client.CubeDripClient;
import com.cubedrip.client.anim.EmoteManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.List;

/**
 * Tánckerék (B): 8 kedvenc tánc körben, inventory slot stílusban.
 * Húzd az egeret a kívánt irányba és engedd el a B-t (vagy kattints).
 */
public class EmoteWheelScreen extends Screen {

    private static final int RADIUS = 52;
    private int hovered = -1;
    private int opened = 0;

    public EmoteWheelScreen() {
        super(Text.literal("Tánckerék"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void tick() {
        opened++;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        List<String> favs = ClientCosmetics.favorites();
        int cx = width / 2, cy = height / 2;
        float grow = MathHelper.clamp((opened + delta) / 3f, 0f, 1f);
        float ease = 1f - (1f - grow) * (1f - grow);
        int r = (int) (RADIUS * ease);

        Gui.panel(ctx, cx - 26, cy - 26, 52, 52);
        hovered = -1;
        double dx = mouseX - cx, dy = mouseY - cy;
        int n = ClientCosmetics.WHEEL_SLOTS;
        if (dx * dx + dy * dy > 18 * 18) {
            double ang = Math.atan2(dy, dx) + Math.PI / 2;
            if (ang < 0) ang += Math.PI * 2;
            hovered = (int) Math.round(ang / (Math.PI * 2 / n)) % n;
        }

        float time = Gui.time(delta);
        for (int i = 0; i < n; i++) {
            double a = -Math.PI / 2 + i * (Math.PI * 2 / n);
            int sx = cx + (int) (Math.cos(a) * r) - 11, sy = cy + (int) (Math.sin(a) * r) - 11;
            Gui.panel(ctx, sx - 2, sy - 2, 26, 26);
            Gui.slot(ctx, sx + 2, sy + 2);
            Cosmetics.Def d = i < favs.size() ? Cosmetics.get(favs.get(i)) : null;
            if (d != null) {
                Gui.rarityTint(ctx, sx + 2, sy + 2, d.rarity());
                Gui.icon(ctx, d, sx + 2, sy + 2, time);
            }
            if (i == hovered) {
                Gui.hoverHighlight(ctx, sx + 2, sy + 2);
                Gui.frame(ctx, sx + 2, sy + 2, d != null ? d.rarity().color : 0xFFFFFFFF);
            }
        }

        String label = "Engedd el a B-t";
        int color = 0xFF808080;
        if (hovered >= 0 && hovered < favs.size()) {
            Cosmetics.Def d = Cosmetics.get(favs.get(hovered));
            if (d != null) {
                label = d.name();
                color = d.rarity().color;
            }
        } else if (hovered >= 0) {
            label = "Üres hely";
        } else if (client != null && client.player != null && EmoteManager.isDancing(client.player)) {
            label = "Megállítás";
            color = 0xFFE04040;
        }
        List<net.minecraft.text.OrderedText> lines = textRenderer.wrapLines(Text.literal(label), 46);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            int w = textRenderer.getWidth(lines.get(i));
            ctx.drawText(textRenderer, lines.get(i), cx - w / 2, cy - (lines.size() > 1 ? 9 : 4) + i * 10, color, false);
        }
        Text hint = Text.literal("Jobb klikk a Táncok fülön = ★ kerékre tesz (K menü)");
        ctx.drawText(textRenderer, hint, cx - textRenderer.getWidth(hint) / 2, cy + RADIUS + 26, 0xFFAAAAAA, true);
    }

    private void choose() {
        List<String> favs = ClientCosmetics.favorites();
        if (hovered >= 0 && hovered < favs.size()) {
            close();
            EmoteManager.playLocal(favs.get(hovered));
        } else if (hovered < 0) {
            close();
            EmoteManager.stopLocal();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        choose();
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (CubeDripClient.WHEEL_KEY.matchesKey(keyCode, scanCode)) {
            if (hovered >= 0) choose();
            else close();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }
}
