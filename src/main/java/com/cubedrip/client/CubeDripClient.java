package com.cubedrip.client;

import com.cubedrip.client.anim.EmoteManager;
import com.cubedrip.client.gui.CosmeticsScreen;
import com.cubedrip.client.gui.EmoteWheelScreen;
import com.cubedrip.client.render.Auras;
import com.cubedrip.client.render.CosmeticFeatureRenderer;
import com.cubedrip.client.render.SwordSkins;
import com.cubedrip.net.CosmeticNetworking.EmoteS2C;
import com.cubedrip.net.CosmeticNetworking.LoadoutS2C;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

public class CubeDripClient implements ClientModInitializer {

    public static KeyBinding MENU_KEY;
    public static KeyBinding WHEEL_KEY;

    @Override
    public void onInitializeClient() {
        ClientCosmetics.load();
        SwordSkins.register();

        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cubedrip.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.cubedrip"));
        WHEEL_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cubedrip.wheel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.cubedrip"));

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
            EmoteManager.tick(client);
            Auras.tick(client);
        });

        // ---- hálózat
        ClientPlayNetworking.registerGlobalReceiver(LoadoutS2C.ID, (payload, context) ->
                ClientCosmetics.setOther(payload.player(), payload.loadout()));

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
            client.execute(EmoteManager::clear);
        });
    }
}
