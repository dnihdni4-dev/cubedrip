package com.cubedrip.client.gui;

import com.cubedrip.SocialProfile;
import com.cubedrip.client.ClientCosmetics;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.UUID;

/** Egy játékos Discord / Telegram névjegye felugró kártyaként (N gomb vagy a Játékosok lista). */
public class ProfileCardScreen extends Screen {

    private final UUID target;
    private final String mcName;
    private final Screen parent;
    private int opened;
    private int cardX, cardY, cardH;

    public ProfileCardScreen(UUID target, String mcName, Screen parent) {
        super(Text.literal("Névjegy"));
        this.target = target;
        this.mcName = mcName;
        this.parent = parent;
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
        SocialProfile p = ClientCosmetics.profileOf(target);
        cardH = ProfileCards.height(textRenderer, p);
        float t = MathHelper.clamp((opened + delta) / 5f, 0f, 1f);
        float ease = 1f - (1f - t) * (1f - t) * (1f - t);
        cardX = (width - ProfileCards.WIDTH) / 2;
        cardY = (height - cardH) / 2;
        var m = ctx.getMatrices();
        m.push();
        m.translate(0, (1f - ease) * 20f, 0);
        ProfileCards.draw(ctx, textRenderer, cardX, cardY, target, mcName, p, Gui.time(delta));
        m.pop();

        Text hint = Text.literal(p.linked() ? "Kattints a Message-re a privát üzenethez • ESC = bezár" : "ESC = bezár");
        ctx.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, cardY + cardH + 8, 0xFFAAAAAA, true);
        if (p.linked()) {
            Text warn = Text.literal("A névjegyet a játékos maga adta meg - nincs hivatalosan ellenőrizve.");
            ctx.drawText(textRenderer, warn, (width - textRenderer.getWidth(warn)) / 2, cardY + cardH + 20, 0xFF777777, false);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int[] h = ProfileCards.MESSAGE_HIT;
        if (h[2] > h[0] && mx >= h[0] && mx < h[2] && my >= h[1] && my < h[3] && client != null) {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            client.setScreen(new ChatScreen("/msg " + mcName + " "));
            return true;
        }
        boolean inside = mx >= cardX && mx < cardX + ProfileCards.WIDTH && my >= cardY && my < cardY + cardH;
        if (!inside) {
            close();
            return true;
        }
        // Telegram X gomb
        if (mx >= cardX + ProfileCards.WIDTH - 18 && my < cardY + 18
                && ClientCosmetics.profileOf(target).platform() == SocialProfile.Platform.TELEGRAM) {
            close();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
