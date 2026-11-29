package com.cubedrip.client.render;

import com.cubedrip.Cosmetics;
import com.cubedrip.CubeDrip;
import com.cubedrip.client.ClientCosmetics;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Identifier;

/**
 * Kardkinézetek: assets/cubedrip/models/item/sword/&lt;id&gt;.json item modellek,
 * amik a játékos kezében (1. és 3. személyben + az inventoryban) lecserélik az összes kardot.
 */
public final class SwordSkins {

    public static Identifier modelId(String skin) {
        return CubeDrip.id("item/sword/" + skin);
    }

    public static Identifier texture(String skin) {
        return CubeDrip.id("textures/item/sword/" + skin + ".png");
    }

    public static void register() {
        ModelLoadingPlugin.register(ctx -> {
            for (Cosmetics.Def d : Cosmetics.byCategory(Cosmetics.Category.SWORD)) {
                ctx.addModels(modelId(d.id()));
            }
        });
    }

    public static BakedModel modelFor(ItemStack stack, LivingEntity entity) {
        if (!(entity instanceof PlayerEntity player) || stack.isEmpty() || !(stack.getItem() instanceof SwordItem)) {
            return null;
        }
        String skin = ClientCosmetics.of(player).sword();
        if (skin.isEmpty()) return null;
        var manager = MinecraftClient.getInstance().getBakedModelManager();
        BakedModel model = manager.getModel(modelId(skin));
        if (model == null || model == manager.getMissingModel()) return null;
        return model;
    }

    private SwordSkins() {}
}
