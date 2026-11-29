package com.cubedrip.client;

import com.cubedrip.client.anim.EmoteManager;
import com.cubedrip.client.gui.CosmeticsScreen;
import com.cubedrip.client.gui.EmoteWheelScreen;
import com.cubedrip.client.gui.ProfileCardScreen;
import com.cubedrip.client.render.Auras;
import com.cubedrip.client.render.CosmeticFeatureRenderer;
import com.cubedrip.client.render.CosmeticPhysics;
import com.cubedrip.net.CosmeticNetworking.EmoteS2C;
import com.cubedrip.net.CosmeticNetworking.LoadoutS2C;
import com.cubedrip.net.CosmeticNetworking.ProfileS2C;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class CubeDripClient implements ClientModInitializer {

    public static KeyBinding MENU_KEY;
    public static KeyBinding WHEEL_KEY;
    public static KeyBinding CARD_KEY;

    @Override
    public void onInitializeClient() {
        ClientCosmetics.load();

        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cubedrip.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.cubedrip"));
        WHEEL_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cubedrip.wheel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.cubedrip"));
        CARD_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cubedrip.card", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.categories.cubedrip"));

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new CosmeticFeatureRenderer(playerRenderer));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (MENU_KEY.wasPressed()) {
                if (client.player != null && client.currentScreen == null) client.setScreen(new CosmeticsScreen());
            }
            while (WHEEL_KEY.wasPressed()) {
                if (client.player != null && client.currentScreen == null) client.setScreen(new EmoteWheelScreen());
            }
            while (CARD_KEY.wasPressed()) {
                if (client.player != null && client.currentScreen == null) openCardOfLookedAt(client);
            }
            EmoteManager.tick(client);
            CosmeticPhysics.tick(client);
            Auras.tick(client);
        });

        // ---- hálózat
        ClientPlayNetworking.registerGlobalReceiver(LoadoutS2C.ID, (payload, context) ->
                ClientCosmetics.setOther(payload.player(), payload.loadout()));

        ClientPlayNetworking.registerGlobalReceiver(ProfileS2C.ID, (payload, context) ->
                ClientCosmetics.setOtherProfile(payload.player(), payload.profile()));

        ClientPlayNetworking.registerGlobalReceiver(EmoteS2C.ID, (payload, context) -> {
            if (context.client().world == null) return;
            PlayerEntity p = context.client().world.getPlayerByUuid(payload.player());
            if (p == null || p == context.client().player) return;
            if (payload.emote().isEmpty()) EmoteManager.stop(p);
            else EmoteManager.play(p, payload.emote());
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ClientCosmetics.sendMine());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientCosmetics.clearOthers();
            client.execute(() -> {
                EmoteManager.clear();
                CosmeticPhysics.clear();
            });
        });
    }

    /** Akire nézel (max 24 blokk, kis szögtűréssel) annak a névjegyét nyitja meg; ha senki, a sajátodat. */
    private static void openCardOfLookedAt(MinecraftClient mc) {
        Vec3d eye = mc.player.getCameraPosVec(1f);
        Vec3d look = mc.player.getRotationVec(1f);
        AbstractClientPlayerEntity best = null;
        double bestDot = Math.cos(Math.toRadians(7));
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || p.isInvisible()) continue;
            Vec3d to = p.getPos().add(0, p.getHeight() * 0.6, 0).subtract(eye);
            double dist = to.length();
            if (dist > 24 || dist < 0.01) continue;
            double dot = to.normalize().dotProduct(look);
            if (dot > bestDot && mc.player.canSee(p)) {
                bestDot = dot;
                best = p;
            }
        }
        if (best != null) {
            mc.setScreen(new ProfileCardScreen(best.getUuid(), best.getGameProfile().getName(), null));
        } else {
            mc.player.sendMessage(Text.literal("§dCubeDrip §7» Nézz egy játékosra és nyomd meg újra a névjegyéhez."), true);
        }
    }
}
